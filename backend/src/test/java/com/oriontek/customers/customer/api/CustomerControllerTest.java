package com.oriontek.customers.customer.api;

import com.oriontek.customers.customer.command.CreateCustomer;
import com.oriontek.customers.customer.command.DeleteCustomer;
import com.oriontek.customers.customer.command.UpdateCustomer;
import com.oriontek.customers.customer.domain.AddressDetails;
import com.oriontek.customers.customer.domain.CustomerErrors;
import com.oriontek.customers.customer.query.CustomerView;
import com.oriontek.customers.customer.query.GetCustomer;
import com.oriontek.customers.customer.query.ListCustomers;
import com.oriontek.customers.customer.query.PageView;
import com.oriontek.customers.shared.cqrs.Mediator;
import com.oriontek.customers.shared.result.Result;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {

    private static final CustomerView ANA = new CustomerView(1L, "Ana", "ana@example.com", null,
            Instant.EPOCH, Instant.EPOCH, List.of());

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    Mediator mediator;

    @Test
    void listsCustomersWithTheRequestedPage() throws Exception {
        when(mediator.ask(new ListCustomers("ana", 1, 5)))
                .thenReturn(Result.ok(PageView.of(List.of(ANA), 1, 5, 6)));

        mockMvc.perform(get("/api/customers").param("search", "ana").param("page", "1").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].email").value("ana@example.com"))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.error").doesNotExist());
    }

    @Test
    void createsACustomerAndReturnsItsFreshState() throws Exception {
        var command = new CreateCustomer("Ana", "ana@example.com", null,
                List.of(new AddressDetails(null, "Calle 1", "Santiago", null, null, "DR")));
        when(mediator.send(command)).thenReturn(Result.ok(1L));
        when(mediator.ask(new GetCustomer(1L))).thenReturn(Result.ok(ANA));

        mockMvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content("""
                        {"name": "Ana", "email": "ana@example.com",
                         "addresses": [{"street": "Calle 1", "city": "Santiago", "country": "DR"}]}
                        """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/customers/1"))
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    void rejectsInvalidBodiesBeforeReachingTheMediator() throws Exception {
        mockMvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"\", \"email\": \"nope\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.error.violations.length()").value(2));

        verify(mediator, never()).send(any());
    }

    @Test
    void translatesBusinessFailuresIntoTheirHttpStatus() throws Exception {
        when(mediator.send(new UpdateCustomer(9L, "Ana", "ana@example.com", null)))
                .thenReturn(Result.fail(CustomerErrors.customerNotFound(9L)));

        mockMvc.perform(put("/api/customers/9").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Ana\", \"email\": \"ana@example.com\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.error.code").value("CUSTOMER_NOT_FOUND"));

        verify(mediator, never()).ask(any());
    }

    @Test
    void deletesACustomer() throws Exception {
        when(mediator.send(new DeleteCustomer(1L))).thenReturn(Result.ok());

        mockMvc.perform(delete("/api/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void reportsNonNumericIdsAsValidationErrors() throws Exception {
        mockMvc.perform(get("/api/customers/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.violations[0].field").value("customerId"));
    }
}
