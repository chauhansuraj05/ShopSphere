
package com.shopsphere.order.service;

import com.shopsphere.order.client.ProductServiceClient;
import com.shopsphere.order.client.ProductServiceClient.ProductDetails;
import com.shopsphere.order.dto.OrderItemRequest;
import com.shopsphere.order.dto.OrderRequest;
import com.shopsphere.order.dto.OrderResponse;
import com.shopsphere.order.entity.CustomerOrder;
import com.shopsphere.order.enums.OrderStatus;
import com.shopsphere.order.repository.OrderRepository;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OrderServiceIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    // Mock only the external Product Service.
    @MockitoBean
    private ProductServiceClient productServiceClient;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void shouldCreateAndPersistOrderInDatabase() {

        when(productServiceClient.getProduct(1L))
                .thenReturn(activeProduct());

        OrderRequest request = new OrderRequest(
                101L,
                List.of(new OrderItemRequest(1L, 2))
        );

        OrderResponse response = orderService.createOrder(request);

        entityManager.flush();
        entityManager.clear();

        assertNotNull(response.id());
        assertEquals(101L, response.customerId());
        assertEquals(OrderStatus.CONFIRMED, response.status());

        assertEquals(
                new BigDecimal("100000.00"),
                response.totalAmount()
        );

        // Verify that the order actually exists in PostgreSQL.
        CustomerOrder savedOrder = orderRepository
                .findById(response.id())
                .orElseThrow();

        assertEquals(101L, savedOrder.getCustomerId());
        assertEquals(OrderStatus.CONFIRMED, savedOrder.getStatus());
        assertEquals(1, savedOrder.getItems().size());

        assertEquals(
                new BigDecimal("100000.00"),
                savedOrder.getTotalAmount()
        );

        verify(productServiceClient).reduceStock(1L, 2);
    }

    @Test
    void shouldCancelAndPersistOrderStatus() {

        when(productServiceClient.getProduct(1L))
                .thenReturn(activeProduct());

        OrderRequest request = new OrderRequest(
                101L,
                List.of(new OrderItemRequest(1L, 2))
        );

        OrderResponse createdOrder = orderService.createOrder(request);

        OrderResponse cancelledOrder =
                orderService.cancelOrder(createdOrder.id());

        entityManager.flush();
        entityManager.clear();

        assertEquals(
                OrderStatus.CANCELLED,
                cancelledOrder.status()
        );

        // Read the updated order from PostgreSQL.
        CustomerOrder savedOrder = orderRepository
                .findById(createdOrder.id())
                .orElseThrow();

        assertEquals(OrderStatus.CANCELLED, savedOrder.getStatus());

        verify(productServiceClient).addStock(1L, 2);
    }

    @Test
    void shouldRetrievePersistedCustomerOrders() {

        when(productServiceClient.getProduct(1L))
                .thenReturn(activeProduct());

        OrderRequest request = new OrderRequest(
                101L,
                List.of(new OrderItemRequest(1L, 2))
        );

        orderService.createOrder(request);

        List<OrderResponse> orders =
                orderService.getCustomerOrders(101L);

        assertFalse(orders.isEmpty());
        assertEquals(101L, orders.get(0).customerId());
        assertEquals(OrderStatus.CONFIRMED, orders.get(0).status());
    }

    private ProductDetails activeProduct() {

        return new ProductDetails(
                1L,
                "Laptop",
                "Test laptop",
                new BigDecimal("50000.00"),
                10,
                "Electronics",
                null,
                "ACTIVE",
                Instant.now()
        );
    }
}
