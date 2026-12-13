package com.oriontek.customers.customer.api;

import com.jayway.jsonpath.JsonPath;
import com.oriontek.customers.support.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CustomerApiIntegrationTest extends IntegrationTest {

    private static final String CUSTOMERS = "/api/customers";
    private static final String ANA = """
            {
              "name": "  Ana Martínez ",
              "email": "Ana@Example.com",
              "phone": "809-555-0101",
              "addresses": [
                {"label": "Home", "street": "Street 1", "city": "Santo Domingo", "country": "DR"},
                {"label": "Office", "street": "Street 2", "city": "Santiago", "country": "DR"}
              ]
            }
            """;

    @Test
    void createsCustomerWithSeveralAddresses() throws Exception {
        postJson(CUSTOMERS, ANA)
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.error").doesNotExist())
                .andExpect(jsonPath("$.data.name").value("Ana Martínez"))
                .andExpect(jsonPath("$.data.email").value("ana@example.com"))
                .andExpect(jsonPath("$.data.addresses", hasSize(2)))
                .andExpect(jsonPath("$.data.addresses[0].id").isNumber());
    }

    @Test
    void everyResponseHasExactlyTheResultEnvelopeFields() throws Exception {
        String success = postJson(CUSTOMERS, ANA).andReturn().getResponse().getContentAsString();
        String failure = mockMvc.perform(get(CUSTOMERS + "/{id}", 999_999))
                .andExpect(status().isNotFound())
                .andReturn().getResponse().getContentAsString();

        for (String body : List.of(success, failure)) {
            Map<String, Object> envelope = JsonPath.read(body, "$");
            assertThat(envelope).containsOnlyKeys("success", "data", "error");
        }
    }

    @Test
    void reportsEveryInvalidFieldWithItsConstraintCode() throws Exception {
        var response = postJson(CUSTOMERS, """
                {"name": "", "email": "not-an-email",
                 "addresses": [{"street": "", "city": "X", "country": "DR"}]}
                """).andExpect(status().isBadRequest());

        expectFailure(response, "VALIDATION_FAILED")
                .andExpect(jsonPath("$.error.violations", hasSize(3)))
                .andExpect(jsonPath("$.error.violations[?(@.field == 'name')].code").value("NotBlank"))
                .andExpect(jsonPath("$.error.violations[?(@.field == 'email')].code").value("Email"))
                .andExpect(jsonPath("$.error.violations[?(@.field == 'addresses[0].street')].code").value("NotBlank"));
    }

    @Test
    void malformedJsonUsesTheEnvelope() throws Exception {
        expectFailure(postJson(CUSTOMERS, "{ not json").andExpect(status().isBadRequest()), "MALFORMED_REQUEST");
    }

    @Test
    void unknownRouteUsesTheEnvelope() throws Exception {
        expectFailure(mockMvc.perform(get("/api/unknown")).andExpect(status().isNotFound()), "ROUTE_NOT_FOUND");
    }

    @Test
    void invalidPathVariableUsesTheEnvelope() throws Exception {
        expectFailure(mockMvc.perform(get(CUSTOMERS + "/abc")).andExpect(status().isBadRequest()), "VALIDATION_FAILED")
                .andExpect(jsonPath("$.error.violations[0].field").value("customerId"));
    }

    @Test
    void duplicateEmailIsAConflictAndRollsBack() throws Exception {
        createCustomer(ANA);
        long outboxBefore = countOutboxMessages();

        var response = postJson(CUSTOMERS, """
                {"name": "Other", "email": "ANA@example.com"}
                """).andExpect(status().isConflict());

        expectFailure(response, "EMAIL_ALREADY_EXISTS");
        assertThat(countOutboxMessages()).isEqualTo(outboxBefore);
    }

    @Test
    void updatesCustomerDetailsKeepingAddresses() throws Exception {
        long id = createCustomer(ANA);

        putJson(CUSTOMERS + "/{id}", """
                {"name": "Ana M. Gómez", "email": "ana@example.com", "phone": ""}
                """, id)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Ana M. Gómez"))
                .andExpect(jsonPath("$.data.phone").doesNotExist())
                .andExpect(jsonPath("$.data.addresses", hasSize(2)));
    }

    @Test
    void managesTheAddressesOfACustomer() throws Exception {
        long id = createCustomer(ANA);

        String body = postJson(CUSTOMERS + "/{id}/addresses", """
                {"label": "Beach", "street": "Street 3", "city": "Punta Cana", "country": "DR"}
                """, id)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.city").value("Punta Cana"))
                .andReturn().getResponse().getContentAsString();
        long addressId = ((Number) JsonPath.read(body, "$.data.id")).longValue();

        mockMvc.perform(get(CUSTOMERS + "/{id}", id)).andExpect(jsonPath("$.data.addresses", hasSize(3)));

        putJson(CUSTOMERS + "/{id}/addresses/{addressId}", """
                {"street": "Street 3B", "city": "Bávaro", "country": "DR"}
                """, id, addressId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.city").value("Bávaro"))
                .andExpect(jsonPath("$.data.label").doesNotExist());

        mockMvc.perform(delete(CUSTOMERS + "/{id}/addresses/{addressId}", id, addressId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(get(CUSTOMERS + "/{id}", id)).andExpect(jsonPath("$.data.addresses", hasSize(2)));
    }

    @Test
    void cannotTouchAnAddressOfAnotherCustomer() throws Exception {
        long ana = createCustomer(ANA);
        long luis = createCustomer("""
                {"name": "Luis", "email": "luis@example.com"}
                """);
        String body = mockMvc.perform(get(CUSTOMERS + "/{id}", ana)).andReturn().getResponse().getContentAsString();
        long anasAddressId = ((Number) JsonPath.read(body, "$.data.addresses[0].id")).longValue();

        var response = mockMvc.perform(delete(CUSTOMERS + "/{id}/addresses/{addressId}", luis, anasAddressId))
                .andExpect(status().isNotFound());

        expectFailure(response, "ADDRESS_NOT_FOUND");
    }

    @Test
    void deletesCustomerAndItsAddresses() throws Exception {
        long id = createCustomer(ANA);

        mockMvc.perform(delete(CUSTOMERS + "/{id}", id)).andExpect(status().isOk());

        expectFailure(mockMvc.perform(get(CUSTOMERS + "/{id}", id)).andExpect(status().isNotFound()), "CUSTOMER_NOT_FOUND");
        assertThat(jdbc.sql("select count(*) from addresses").query(Long.class).single()).isZero();
    }

    @Test
    void listsCustomersPaginatedAndSorted() throws Exception {
        createCustomer(ANA);
        createCustomer("""
                {"name": "Luis Pérez", "email": "luis@example.com"}
                """);
        createCustomer("""
                {"name": "Zoe 100%", "email": "zoe@example.com"}
                """);

        mockMvc.perform(get(CUSTOMERS).param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalItems").value(3))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.items", hasSize(2)))
                .andExpect(jsonPath("$.data.items[0].name").value("Ana Martínez"))
                .andExpect(jsonPath("$.data.items[0].addresses", hasSize(2)));
    }

    @Test
    void searchesCaseInsensitivelyAndTreatsWildcardsLiterally() throws Exception {
        createCustomer(ANA);
        createCustomer("""
                {"name": "Luis Pérez", "email": "luis@example.com"}
                """);
        createCustomer("""
                {"name": "Zoe 100%", "email": "zoe@example.com"}
                """);

        mockMvc.perform(get(CUSTOMERS).param("search", "LUIS"))
                .andExpect(jsonPath("$.data.totalItems").value(1))
                .andExpect(jsonPath("$.data.items[0].email").value("luis@example.com"));

        mockMvc.perform(get(CUSTOMERS).param("search", "%"))
                .andExpect(jsonPath("$.data.totalItems").value(1))
                .andExpect(jsonPath("$.data.items[0].name").value("Zoe 100%"));
    }

    private ResultActions postJson(String url, String json, Object... uriVariables) throws Exception {
        return mockMvc.perform(post(url, uriVariables).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions putJson(String url, String json, Object... uriVariables) throws Exception {
        return mockMvc.perform(put(url, uriVariables).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private long createCustomer(String json) throws Exception {
        String body = postJson(CUSTOMERS, json)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.data.id")).longValue();
    }

    private long countOutboxMessages() {
        return jdbc.sql("select count(*) from outbox_messages").query(Long.class).single();
    }

    private static ResultActions expectFailure(ResultActions response, String code) throws Exception {
        return response
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.error.code").value(code))
                .andExpect(jsonPath("$.error.message").isString());
    }
}
