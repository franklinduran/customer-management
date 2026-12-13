import type { FieldViolation, ResultError } from '../api/types'

const ADD_ADDRESS = 'Agregar dirección'

const plural = (total: number, singular: string, pluralWord: string) =>
  total === 1 ? `1 ${singular}` : `${total} ${pluralWord}`

export const messages = {
  app: {
    brand: 'OrionTek',
    subtitle: 'Gestión de clientes',
  },
  customersPage: {
    title: 'Clientes',
    description: 'Registre a sus clientes y administre todas sus direcciones en un solo lugar.',
    newCustomer: 'Nuevo cliente',
    closeForm: 'Cerrar',
    customerCount: (total: number) => plural(total, 'cliente', 'clientes'),
    resultCount: (total: number) => plural(total, 'resultado', 'resultados'),
  },
  list: {
    searchPlaceholder: 'Buscar por nombre, email o teléfono',
    searchLabel: 'Buscar clientes',
    columns: { customer: 'Cliente', phone: 'Teléfono', addresses: 'Direcciones' },
    clearSearch: 'Limpiar búsqueda',
    emptyTitle: 'Aún no hay clientes',
    emptyHint: 'Registre el primero junto con sus direcciones.',
    createFirst: 'Crear cliente',
    noResultsTitle: (search: string) => `Sin resultados para «${search}»`,
    noResultsHint: 'Pruebe con otro nombre, email o teléfono.',
    loadErrorTitle: 'No se pudo cargar la lista',
    retry: 'Reintentar',
    addressCount: (count: number) => (count === 1 ? '1 dirección' : `${count} direcciones`),
    range: (from: number, to: number, total: number) => `${from}–${to} de ${total}`,
    previous: 'Anterior',
    next: 'Siguiente',
    pagination: 'Paginación',
  },
  detail: {
    contact: 'Datos de contacto',
    editAddress: (label: string) => `Editar ${label}`,
    deleteAddress: (label: string) => `Eliminar ${label}`,
    sinceLabel: 'Cliente desde',
    noPhone: 'Sin teléfono',
    email: 'Email',
    phone: 'Teléfono',
    edit: 'Editar',
    delete: 'Eliminar',
    addresses: (count: number) => `Direcciones (${count})`,
    addAddress: ADD_ADDRESS,
    noAddresses: 'Sin direcciones.',
    defaultAddressLabel: 'Dirección',
  },
  customerForm: {
    newTitle: 'Nuevo cliente',
    editTitle: 'Editar cliente',
    detailsLegend: 'Datos del cliente',
    name: 'Nombre o razón social',
    email: 'Email',
    phone: 'Teléfono',
    phonePlaceholder: '809-555-0000',
    addressesLegend: (count: number) => `Direcciones (${count})`,
    addressHeading: (index: number) => `Dirección ${index}`,
    removeAddress: (index: number) => `Quitar dirección ${index}`,
    noAddresses: 'Sin direcciones por ahora; puede agregarlas después.',
    addFirstAddress: ADD_ADDRESS,
    addAnotherAddress: 'Agregar otra dirección',
    create: 'Crear cliente',
  },
  addressForm: {
    newTitle: 'Nueva dirección',
    editTitle: 'Editar dirección',
    label: 'Etiqueta',
    labelPlaceholder: 'Casa, Oficina…',
    street: 'Calle y número',
    city: 'Ciudad',
    state: 'Provincia',
    postalCode: 'Código postal',
    country: 'País',
    defaultCountry: 'República Dominicana',
    add: ADD_ADDRESS,
  },
  common: {
    cancel: 'Cancelar',
    save: 'Guardar cambios',
    saving: 'Guardando…',
    close: 'Cerrar',
    confirmTitle: '¿Eliminar?',
    confirmDelete: 'Eliminar',
    deleting: 'Eliminando…',
  },
  confirm: {
    deleteCustomer: (name: string, addressCount: number) => {
      const addresses = addressCount === 1 ? 'su dirección' : `sus ${addressCount} direcciones`
      return `Se eliminará a ${name} junto con ${addresses}. Esta acción no se puede deshacer.`
    },
    deleteAddress: (description: string) => `Se eliminará la dirección "${description}". Esta acción no se puede deshacer.`,
  },
  toast: {
    customerCreated: 'Cliente creado',
    customerUpdated: 'Cliente actualizado',
    customerDeleted: 'Cliente eliminado',
    addressAdded: 'Dirección agregada',
    addressUpdated: 'Dirección actualizada',
    addressRemoved: 'Dirección eliminada',
  },
} as const

const errorMessages: Record<string, string> = {
  VALIDATION_FAILED: 'Revise los campos marcados.',
  MALFORMED_REQUEST: 'La solicitud no es válida.',
  CUSTOMER_NOT_FOUND: 'El cliente ya no existe.',
  ADDRESS_NOT_FOUND: 'La dirección ya no existe.',
  EMAIL_ALREADY_EXISTS: 'Ya existe un cliente con ese email.',
  CONCURRENT_MODIFICATION: 'Otro usuario modificó este cliente. Recargue e intente de nuevo.',
  DATA_CONFLICT: 'La operación entra en conflicto con datos existentes.',
  NETWORK_ERROR: 'No se pudo conectar con el servidor. ¿Está el backend en ejecución?',
  INVALID_RESPONSE: 'El servidor devolvió una respuesta inesperada.',
  INTERNAL_ERROR: 'Ocurrió un error inesperado. Intente de nuevo.',
}

const violationMessages: Record<string, string> = {
  NotBlank: 'Este campo es obligatorio.',
  Email: 'Ingrese un email válido.',
  Size: 'El valor es demasiado largo.',
  Pattern: 'Solo se permiten dígitos, espacios y + ( ) -',
  TypeMismatch: 'Valor con formato inválido.',
}

export function errorMessage(error: ResultError): string {
  return errorMessages[error.code] ?? error.message
}

export function violationsByField(error: ResultError | null): Record<string, string> {
  const byField: Record<string, string> = {}
  for (const violation of error?.violations ?? []) {
    byField[violation.field] ??= violationMessage(violation)
  }
  return byField
}

function violationMessage(violation: FieldViolation): string {
  return violationMessages[violation.code] ?? violation.message
}
