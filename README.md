# OrionTek – Gestión de clientes

Gestiona los clientes de OrionTek, donde cada cliente puede tener N direcciones.

| Parte | Stack |
|-------|-------|
| `backend/` | Java 25, Spring Boot 4.2, Spring Data JPA, Flyway, PostgreSQL 17 |
| `frontend/` | React 19, TypeScript, Vite, Tailwind CSS 4 |
| `docker-compose.yml` | Levanta PostgreSQL, la API y la interfaz juntos |

## Ejecutar con Docker (un comando)

Requisito: Docker.

```bash
docker compose up --build
```

Abra http://localhost:8080. Compose levanta tres contenedores:

| Contenedor | Qué ejecuta |
|------------|-------------|
| `oriontek-postgres` | PostgreSQL 17, publicado también en localhost:5432 |
| `oriontek-backend` | La API Spring Boot (`backend/Dockerfile`), accesible solo dentro de la red de Docker |
| `oriontek-frontend` | nginx, que sirve el build de React y redirige `/api` al backend (`frontend/Dockerfile`) |

El frontend espera a que el backend acepte conexiones, y el backend espera a que PostgreSQL esté listo.
`docker compose down` lo detiene todo.

## Ejecutar para desarrollo

Requisitos: JDK 25, Node.js 24+ y Docker (no hace falta Maven; el wrapper está incluido).

```bash
# Solo la base de datos: PostgreSQL 17 en localhost:5432
docker compose up -d postgres

# Terminal 1: API en http://localhost:8080
cd backend
./mvnw spring-boot:run

# Terminal 2: interfaz en http://localhost:5173 (redirige /api al backend)
cd frontend
npm install
npm run dev
```

Ambos modos usan el puerto 8080: detenga uno antes de iniciar el otro.

En el primer arranque Flyway crea la base de datos y se cargan 100 clientes de ejemplo
(`oriontek.sample-data.enabled`). Los datos viven en el volumen de Docker `postgres-data` y sobreviven a los reinicios;
`docker compose down -v` los borra. Fuera del entorno local, configure `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`.

La API no tiene autenticación: está pensada para una red de confianza o detrás de un gateway que la provea.

## Pruebas y verificaciones

```bash
cd backend  && ./mvnw test                                   # pruebas unitarias + integración
cd frontend && npm test && npm run lint && npm run build     # pruebas unitarias, lint, tipos + build
```

- **Pruebas unitarias del backend** (JUnit 5, Mockito, AssertJ), sin Spring: el modelo de dominio (`Customer`,
  `AddressDetails`, `TextNormalizer`), cada handler de comandos y consultas con repositorios simulados, el
  `Mediator` (despacho, commit y rollback ante un `Result` fallido), el outbox (`OutboxRelay`, `OutboxWriter`,
  `OutboxCleaner`, `OutboxMessage`), las reglas de validación de las peticiones y la conversión `Result` → HTTP.
  `CustomerControllerTest` es un slice `@WebMvcTest` con el `Mediator` simulado.
- **Pruebas de integración del backend** (`*IntegrationTest`, `UniqueEmailRaceTest`, `SampleDataLoaderTest`) levantan
  la aplicación completa contra un PostgreSQL real iniciado con Testcontainers, por lo que Docker debe estar corriendo.
- **Pruebas del frontend** (Vitest, Testing Library, jsdom): cliente de la API, hooks, componentes y la página de
  clientes con la API simulada; los datos de prueba compartidos están en `src/test/fixtures.ts`.

## Arquitectura

### Patrón Result: una sola forma de respuesta

Todos los endpoints, incluidos errores de validación, 404, conflictos y errores inesperados, responden con el mismo sobre:

```json
{ "success": true,  "data": { "...": "..." }, "error": null }
{ "success": false, "data": null, "error": { "code": "VALIDATION_FAILED", "message": "...", "violations": [
    { "field": "addresses[0].street", "code": "NotBlank", "message": "must not be blank" } ] } }
```

Los fallos de negocio esperados (`CUSTOMER_NOT_FOUND`, `EMAIL_ALREADY_EXISTS`, ...) se devuelven como valores, nunca
se lanzan como excepciones. `ResultResponses` asigna a cada `ErrorType` su código HTTP, y `GlobalExceptionHandler`
convierte las excepciones del framework al mismo sobre. En el frontend, `httpClient` también convierte los fallos de
red y las respuestas sin sobre en un `Result` fallido, así la interfaz trata todos los casos igual.

### CQRS

- **Comandos** (`customer/command`): cambian el estado a través del agregado JPA `Customer` (dueño de sus `Address`)
  y devuelven `Result<id>`. El `Mediator` ejecuta cada comando en una transacción y la revierte si el resultado
  es un fallo.
- **Consultas** (`customer/query`): leen proyecciones planas directamente con SQL (`JdbcClient`), sin pasar por las entidades.
- `CustomerController` es un adaptador HTTP delgado: tras un comando exitoso devuelve el estado actualizado pidiéndolo al lado de consultas.

### Outbox transaccional

Cada comando registra sus eventos de dominio (`CustomerCreated`, `AddressAdded`, ...) en `outbox_messages` **en la
misma transacción** que el cambio de negocio, así ningún evento se pierde ni se publica por un cambio revertido.
`OutboxRelay` consulta los mensajes pendientes y los entrega a un `EventPublisher` (hoy `LoggingEventPublisher`;
se reemplaza por una implementación de Kafka/RabbitMQ marcada `@Primary`). La entrega es at-least-once, con
reintentos hasta `oriontek.outbox.max-attempts`; `oriontek.outbox.relay-enabled=false` apaga el relay programado
(las pruebas lo hacen y lo invocan explícitamente). `OutboxCleaner` borra los mensajes entregados con más de
`oriontek.outbox.retention` de antigüedad (7 días por defecto), para que la tabla no crezca sin límite.

### Otras decisiones

- Bloqueo optimista (columna `version`): devuelve `CONCURRENT_MODIFICATION` en lugar de perder actualizaciones.
- Email único: los handlers lo verifican primero y la restricción UNIQUE de la base de datos atrapa las peticiones
  concurrentes; ambos casos devuelven el mismo error `EMAIL_ALREADY_EXISTS`.
- Las entradas se normalizan (espacios recortados, email en minúsculas, campos opcionales vacíos guardados como `null`).
- Rendimiento: la lista se ordena por `lower(name), id`, que sirve un índice por expresión (migración V2), así
  la paginación no ordena la tabla; una página y todas sus direcciones se leen con dos consultas (sin N+1); las
  respuestas JSON van comprimidas con gzip y las peticiones corren en hilos virtuales. El frontend aplica debounce
  a la búsqueda y cancela las peticiones que una más reciente deja obsoletas.
- Frontend: interfaz de una columna con paleta zinc y acento índigo. Los formularios se despliegan en línea
  (`Collapsible`) en lugar de abrir diálogos: el de nuevo cliente bajo el encabezado, y cada fila de cliente se
  expande como acordeón para mostrar y editar sus direcciones en el lugar. Los estilos usan utilidades de Tailwind;
  los repetidos viven en componentes de React (`Button`, `TextField`, `Form`, `FormCard`, `Collapsible`, `ConfirmDialog`)
  en lugar de `@apply`. El estado de la página vive en hooks pequeños (`useCustomerBrowser`, `useConfirmation`, `useToast`).
- Los textos de la interfaz están en español y centralizados en `frontend/src/i18n/messages.ts`; todo el código está en inglés.

## API

Ruta base: `/api/customers`

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/?search=&page=0&size=20` | Lista paginada, buscando por nombre, email o teléfono |
| GET | `/{customerId}` | Cliente con todas sus direcciones |
| POST | `/` | Crea un cliente, opcionalmente con direcciones iniciales |
| PUT | `/{customerId}` | Actualiza nombre, email y teléfono |
| DELETE | `/{customerId}` | Elimina un cliente y sus direcciones |
| POST | `/{customerId}/addresses` | Agrega una dirección |
| PUT | `/{customerId}/addresses/{addressId}` | Actualiza una dirección |
| DELETE | `/{customerId}/addresses/{addressId}` | Elimina una dirección |
