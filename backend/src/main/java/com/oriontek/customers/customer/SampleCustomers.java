package com.oriontek.customers.customer;

import com.oriontek.customers.customer.command.CreateCustomer;
import com.oriontek.customers.customer.domain.AddressDetails;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

final class SampleCustomers {

    static final int COUNT = 100;

    private static final String COUNTRY = "República Dominicana";
    private static final String SANTO_DOMINGO = "Santo Domingo";
    private static final String DISTRITO_NACIONAL = "Distrito Nacional";
    private static final String LA_ROMANA = "La Romana";

    private static final List<String> FIRST_NAMES = List.of(
            "María", "José", "Carmen", "Juan", "Rosa", "Pedro", "Altagracia", "Ramón", "Yolanda", "Manuel",
            "Francisca", "Rafael", "Mercedes", "Miguel", "Juana", "Carlos", "Teresa", "Héctor", "Luisa", "Félix");
    private static final List<String> LAST_NAMES = List.of(
            "Rodríguez", "Pérez", "García", "Martínez", "Reyes", "Santos", "Ramírez", "Díaz", "Hernández", "Jiménez",
            "Peña", "Castillo", "Rosario", "Vásquez", "Núñez", "Mejía", "Guzmán", "Batista", "Tavárez", "Almonte",
            "Polanco");
    private static final List<String> BUSINESS_TYPES = List.of(
            "Ferretería", "Distribuidora", "Farmacia", "Inversiones", "Constructora", "Agroindustrial", "Importadora",
            "Supermercado");
    private static final List<String> BRANDS = List.of(
            "Quisqueya", "del Cibao", "Ozama", "Yaque", "Bahía", "Las Américas", "Duarte", "Higüey", "Malecón");
    private static final List<String> STREETS = List.of(
            "Av. Winston Churchill", "Av. 27 de Febrero", "Av. Abraham Lincoln", "Calle El Conde", "Av. Independencia",
            "Av. Máximo Gómez", "Calle Restauración", "Av. Juan Pablo Duarte", "Calle del Sol", "Av. España");
    private static final List<String> HOME_LABELS = List.of("Casa", "Trabajo", "Casa de verano");
    private static final List<String> BUSINESS_LABELS = List.of("Principal", "Almacén", "Sucursal");
    private static final List<String> PHONE_PREFIXES = List.of("809", "829", "849");
    private static final List<City> CITIES = List.of(
            new City(SANTO_DOMINGO, DISTRITO_NACIONAL, "10101"),
            new City("Santo Domingo Este", SANTO_DOMINGO, "11501"),
            new City("Santiago de los Caballeros", "Santiago", "51000"),
            new City(LA_ROMANA, LA_ROMANA, "22000"),
            new City("San Pedro de Macorís", "San Pedro de Macorís", "21000"),
            new City("Puerto Plata", "Puerto Plata", "57000"),
            new City("La Vega", "La Vega", "41000"),
            new City("Punta Cana", "La Altagracia", "23000"));

    private SampleCustomers() {}

    static List<CreateCustomer> all() {
        List<CreateCustomer> customers = new ArrayList<>(featured());
        IntStream.range(0, COUNT - customers.size()).mapToObj(SampleCustomers::generated).forEach(customers::add);
        return customers;
    }

    private static List<CreateCustomer> featured() {
        return List.of(
                new CreateCustomer("Ana Martínez", "ana.martinez@example.com", "809-555-0101", List.of(
                        new AddressDetails("Casa", "Av. Winston Churchill 101", SANTO_DOMINGO, DISTRITO_NACIONAL, "10148", COUNTRY),
                        new AddressDetails("Oficina", "Calle El Conde 25", SANTO_DOMINGO, DISTRITO_NACIONAL, "10210", COUNTRY))),
                new CreateCustomer("Luis Fernández", "luis.fernandez@example.com", "829-555-0202", List.of(
                        new AddressDetails("Principal", "Calle del Sol 45", "Santiago", "Santiago", "51000", COUNTRY))),
                new CreateCustomer("Caribe Trading SRL", "contacto@caribetrading.example", "809-555-0303", List.of(
                        new AddressDetails("Almacén", "Autopista Duarte Km 12", "Santo Domingo Oeste", SANTO_DOMINGO, null, COUNTRY),
                        new AddressDetails("Sucursal Este", "Av. España 8", LA_ROMANA, LA_ROMANA, "22000", COUNTRY),
                        new AddressDetails("Facturación", "Av. 27 de Febrero 300", SANTO_DOMINGO, DISTRITO_NACIONAL, "10107", COUNTRY))));
    }

    private static CreateCustomer generated(int index) {
        String phone = "%s-555-%04d".formatted(PHONE_PREFIXES.get(index % PHONE_PREFIXES.size()), 1000 + index);
        boolean business = index % 4 == 3;
        List<String> labels = business ? BUSINESS_LABELS : HOME_LABELS;
        List<AddressDetails> addresses = IntStream.range(0, index % 4)
                .mapToObj(position -> address(index, position, labels.get(position)))
                .toList();
        return business ? business(index / 4, phone, addresses) : person(index, phone, addresses);
    }

    private static CreateCustomer person(int index, String phone, List<AddressDetails> addresses) {
        String first = FIRST_NAMES.get(index % FIRST_NAMES.size());
        String last = LAST_NAMES.get(index * 3 % LAST_NAMES.size());
        String secondLast = LAST_NAMES.get((index * 5 + 2) % LAST_NAMES.size());
        String email = "%s.%s%d@example.com".formatted(slug(first), slug(last), index + 1);
        return new CreateCustomer(first + " " + last + " " + secondLast, email, phone, addresses);
    }

    private static CreateCustomer business(int number, String phone, List<AddressDetails> addresses) {
        String brand = BRANDS.get(number % BRANDS.size());
        String type = BUSINESS_TYPES.get(number % BUSINESS_TYPES.size());
        String suffix = number % 2 == 0 ? "SRL" : "SAS";
        String email = "ventas%d@%s.example".formatted(number + 1, slug(brand).replace('.', '-'));
        return new CreateCustomer(type + " " + brand + " " + suffix, email, phone, addresses);
    }

    private static AddressDetails address(int index, int position, String label) {
        City city = CITIES.get((index + position * 3) % CITIES.size());
        String street = STREETS.get((index + position * 7) % STREETS.size()) + " " + (10 + (index * 13 + position * 29) % 290);
        return new AddressDetails(label, street, city.name(), city.province(), city.postalCode(), COUNTRY);
    }

    private static String slug(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", ".");
    }

    private record City(String name, String province, String postalCode) {}
}
