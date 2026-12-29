package com.exo.orderservice;


import com.exo.orderservice.common.AddressDto;
import com.exo.orderservice.common.GlobalExceptionHandler;
import com.exo.orderservice.common.OrderStatus;
import com.exo.orderservice.customer.CustomerSummaryDto;
import com.exo.orderservice.exceptions.OrderNotFoundException;
import com.exo.orderservice.order.CreateOrderRequest;
import com.exo.orderservice.order.OrderController;
import com.exo.orderservice.order.OrderResponse;
import com.exo.orderservice.order.OrderService;
import com.exo.orderservice.orderline.CreateOrderLineRequest;
import com.exo.orderservice.orderline.OrderLineDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.Instant;

import java.util.List;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
@Import(GlobalExceptionHandler.class)
public class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Test
    void ShouldReturnOrderNotFound() throws Exception{
        OrderResponse response = new OrderResponse(
                1L,
                "ORD-2026-0001",
                Instant.parse("2026-12-28T10:15:30Z"),
                Instant.parse("2026-12-29T08:00:00Z"),
                null,
                OrderStatus.SHIPPED,
                new BigDecimal("149.98"),
                new BigDecimal("161.98"),
                "EUR",
                "CREDIT_CARD",
                new AddressDto("DaCosta Rust", "12 Rue de la Paix", "Paris", "75000", "FRANCE"),
                new CustomerSummaryDto(42L, "Marie", "Curie", "marie@example.com"),
                List.of(new OrderLineDto(
                        1L, 501L, "Wireless Headphones", 10,
                        new BigDecimal("5"), new BigDecimal("74.99")))
        );
        when(orderService.getOrder(999L))
                .thenThrow(new OrderNotFoundException(999L));

        mockMvc.perform(get("/api/v1/orders/999"))
                .andExpect(status().is(404))
                .andExpect(jsonPath("$.title").value("Order not found"))
        ;
    }

    @Test
    void shouldReturnEmpty() throws Exception{
       when(orderService.getOrder(1L))
               .thenReturn(null);

       mockMvc.perform(get("/api/v1/orders/1"))
               .andExpect(status().isOk());
    }

    @Test
    void testInvalidBody() throws Exception {

        CreateOrderLineRequest lineRequest = new CreateOrderLineRequest(
                1L,
                "Bonbon",
                null,
                5
        );
        CreateOrderRequest request = new CreateOrderRequest(
                1L,
                new AddressDto("Albert", "12 Rue de la Paix", "Paris", "IDF",  "FRANCE"),
                "CARD",
                "",
                List.of(lineRequest));

        String body = """
                {
                  "currency": "EXL"
                }
                """;

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").isArray())
        ;
    }


}
