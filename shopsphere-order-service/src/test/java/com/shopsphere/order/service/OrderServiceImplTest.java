
package com.shopsphere.order.service;

import com.shopsphere.order.client.ProductServiceClient;
import com.shopsphere.order.client.ProductServiceClient.ProductDetails;
import com.shopsphere.order.dto.OrderItemRequest;
import com.shopsphere.order.dto.OrderRequest;
import com.shopsphere.order.dto.OrderResponse;
import com.shopsphere.order.entity.CustomerOrder;
import com.shopsphere.order.entity.OrderItem;
import com.shopsphere.order.enums.OrderStatus;
import com.shopsphere.order.exception.InsufficientStockException;
import com.shopsphere.order.exception.OrderNotFoundException;
import com.shopsphere.order.repository.OrderRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import static org.mockito.BDDMockito.willThrow;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductServiceClient productServiceClient;

    @InjectMocks
    private OrderServiceImpl orderService;

    // ==================================================
    // CREATE ORDER TESTS
    // ==================================================

    @Test
    void shouldCreateOrderSuccessfully() {

        when(productServiceClient.getProduct(1L))
                .thenReturn(product(
                        1L, "Laptop",
                        new BigDecimal("50000.00"),
                        10, "ACTIVE"
                ));

        when(orderRepository.save(any(CustomerOrder.class)))
                .thenAnswer(invocation -> {
                    CustomerOrder order = invocation.getArgument(0);
                    order.setId(100L);
                    return order;
                });

        OrderRequest request = orderRequest(
                new OrderItemRequest(1L, 2)
        );

        OrderResponse response = orderService.createOrder(request);

        assertNotNull(response);
        assertEquals(100L, response.id());
        assertEquals(101L, response.customerId());
        assertEquals(OrderStatus.CONFIRMED, response.status());

        assertEquals(
                new BigDecimal("100000.00"),
                response.totalAmount()
        );

        assertEquals(1, response.items().size());
        assertEquals(2, response.items().get(0).quantity());

        verify(productServiceClient).reduceStock(1L, 2);
        verify(orderRepository).save(any(CustomerOrder.class));
    }

    @Test
    void shouldRejectDuplicateProducts() {

        when(productServiceClient.getProduct(1L))
                .thenReturn(product(
                        1L, "Laptop",
                        new BigDecimal("50000.00"),
                        10, "ACTIVE"
                ));

        OrderRequest request = orderRequest(
                new OrderItemRequest(1L, 1),
                new OrderItemRequest(1L, 2)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.createOrder(request)
        );

        verify(productServiceClient, times(1)).getProduct(1L);
        verify(productServiceClient, never()).reduceStock(any(), any());
        verifyNoInteractions(orderRepository);
    }

    @Test
    void shouldRejectInactiveProduct() {

        when(productServiceClient.getProduct(1L))
                .thenReturn(product(
                        1L, "Laptop",
                        new BigDecimal("50000.00"),
                        10, "INACTIVE"
                ));

        OrderRequest request = orderRequest(
                new OrderItemRequest(1L, 1)
        );

        assertThrows(
                IllegalStateException.class,
                () -> orderService.createOrder(request)
        );

        verify(productServiceClient, never()).reduceStock(any(), any());
        verifyNoInteractions(orderRepository);
    }

    @Test
    void shouldRejectOrderWhenStockIsInsufficient() {

        when(productServiceClient.getProduct(1L))
                .thenReturn(product(
                        1L, "Laptop",
                        new BigDecimal("50000.00"),
                        1, "ACTIVE"
                ));

        OrderRequest request = orderRequest(
                new OrderItemRequest(1L, 3)
        );

        assertThrows(
                InsufficientStockException.class,
                () -> orderService.createOrder(request)
        );

        verify(productServiceClient, never()).reduceStock(any(), any());
        verifyNoInteractions(orderRepository);
    }

    @Test
    void shouldRestorePreviouslyReservedStockWhenOrderCreationFails() {

        when(productServiceClient.getProduct(1L))
                .thenReturn(product(
                        1L, "Laptop",
                        new BigDecimal("50000.00"),
                        10, "ACTIVE"
                ));

        when(productServiceClient.getProduct(2L))
                .thenReturn(product(
                        2L, "Mouse",
                        new BigDecimal("1000.00"),
                        10, "ACTIVE"
                ));

        doAnswer(invocation -> {

            Long productId = invocation.getArgument(0);

            if (productId.equals(2L)) {
                throw new RuntimeException("Stock update failed");
            }

            return null;

        }).when(productServiceClient)
                .reduceStock(any(Long.class), any(Integer.class));

        OrderRequest request = orderRequest(
                new OrderItemRequest(1L, 2),
                new OrderItemRequest(2L, 1)
        );

        // Verify that the request contains two different products.
        assertEquals(2, request.items().size());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> orderService.createOrder(request)
        );

        // Verify the exact exception from the mocked stock operation.
        assertEquals("Stock update failed", exception.getMessage());

        verify(productServiceClient).getProduct(1L);
        verify(productServiceClient).getProduct(2L);

        verify(productServiceClient).reduceStock(1L, 2);
        verify(productServiceClient).reduceStock(2L, 1);

        // First product's stock must be restored.
        verify(productServiceClient).addStock(1L, 2);

        // Second product's stock was never successfully reserved.
        verify(productServiceClient, never()).addStock(2L, 1);

        verify(orderRepository, never()).save(any(CustomerOrder.class));
    }

    // ==================================================
    // GET ORDER TESTS
    // ==================================================

    @Test
    void shouldRetrieveOrderById() {

        CustomerOrder order = sampleOrder(OrderStatus.CONFIRMED);

        when(orderRepository.findById(100L))
                .thenReturn(Optional.of(order));

        OrderResponse response = orderService.getOrderById(100L);

        assertNotNull(response);
        assertEquals(100L, response.id());
        assertEquals(101L, response.customerId());
        assertEquals(OrderStatus.CONFIRMED, response.status());
    }

    @Test
    void shouldThrowExceptionWhenOrderDoesNotExist() {

        when(orderRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                OrderNotFoundException.class,
                () -> orderService.getOrderById(999L)
        );
    }

    @Test
    void shouldRetrieveCustomerOrders() {

        CustomerOrder firstOrder =
                sampleOrder(OrderStatus.CONFIRMED);

        CustomerOrder secondOrder =
                sampleOrder(OrderStatus.CANCELLED);

        when(orderRepository.findByCustomerIdOrderByCreatedAtDesc(101L))
                .thenReturn(List.of(firstOrder, secondOrder));

        List<OrderResponse> responses =
                orderService.getCustomerOrders(101L);

        assertEquals(2, responses.size());

        assertEquals(
                OrderStatus.CONFIRMED,
                responses.get(0).status()
        );

        assertEquals(
                OrderStatus.CANCELLED,
                responses.get(1).status()
        );

        verify(orderRepository)
                .findByCustomerIdOrderByCreatedAtDesc(101L);
    }

    // ==================================================
    // CANCEL ORDER TESTS
    // ==================================================

    @Test
    void shouldCancelConfirmedOrderAndRestoreStock() {

        CustomerOrder order =
                sampleOrder(OrderStatus.CONFIRMED);

        when(orderRepository.findById(100L))
                .thenReturn(Optional.of(order));

        when(orderRepository.save(any(CustomerOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.cancelOrder(100L);

        assertEquals(OrderStatus.CANCELLED, response.status());

        verify(productServiceClient).addStock(1L, 2);
        verify(orderRepository).save(order);
    }

    @Test
    void shouldNotRestoreStockForAlreadyCancelledOrder() {

        CustomerOrder order =
                sampleOrder(OrderStatus.CANCELLED);

        when(orderRepository.findById(100L))
                .thenReturn(Optional.of(order));

        OrderResponse response = orderService.cancelOrder(100L);

        assertEquals(OrderStatus.CANCELLED, response.status());

        verifyNoInteractions(productServiceClient);
        verify(orderRepository, never()).save(any(CustomerOrder.class));
    }

    @Test
    void shouldReversePreviousStockRestorationWhenCancellationFails() {

        CustomerOrder order =
                sampleOrderWithTwoItems(OrderStatus.CONFIRMED);

        // Verify that our test order actually contains two items.
        assertEquals(2, order.getItems().size());
        assertEquals(2L, order.getItems().get(1).getProductId());
        assertEquals(1, order.getItems().get(1).getQuantity());

        when(orderRepository.findById(100L))
                .thenReturn(Optional.of(order));

        doAnswer(invocation -> {

            Long productId = invocation.getArgument(0);

            if (productId.equals(2L)) {
                throw new RuntimeException("Stock restoration failed");
            }

            return null;

        }).when(productServiceClient)
                .addStock(any(Long.class), any(Integer.class));;

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> orderService.cancelOrder(100L)
        );

        // Verify the exact exception from the mocked operation.
        assertEquals("Stock restoration failed", exception.getMessage());

        // First product's stock was restored, so reverse that operation.
        verify(productServiceClient).addStock(1L, 2);

        // Second product's restoration was attempted and failed.
        verify(productServiceClient).addStock(2L, 1);

        // First product's previous restoration must be reversed.
        verify(productServiceClient).reduceStock(1L, 2);

        // Cancellation must not be saved.
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());

        verify(orderRepository, never()).save(any(CustomerOrder.class));
    }

    // ==================================================
    // TEST DATA HELPERS
    // ==================================================

    private ProductDetails product(
            Long id,
            String name,
            BigDecimal price,
            Integer stock,
            String status) {

        return new ProductDetails(
                id,
                name,
                "Test product",
                price,
                stock,
                "Electronics",
                null,
                status,
                Instant.now()
        );
    }

    private OrderRequest orderRequest(OrderItemRequest... items) {

        return new OrderRequest(
                101L,
                Arrays.asList(items)
        );
    }

    private CustomerOrder sampleOrder(OrderStatus status) {

        CustomerOrder order = new CustomerOrder();

        order.setId(100L);
        order.setCustomerId(101L);
        order.setStatus(status);
        order.setTotalAmount(new BigDecimal("100000.00"));

        OrderItem item = new OrderItem();

        item.setProductId(1L);
        item.setProductName("Laptop");
        item.setQuantity(2);
        item.setUnitPrice(new BigDecimal("50000.00"));
        item.setSubtotal(new BigDecimal("100000.00"));

        order.addItem(item);

        return order;
    }

    private CustomerOrder sampleOrderWithTwoItems(OrderStatus status) {

        CustomerOrder order = sampleOrder(status);

        OrderItem secondItem = new OrderItem();

        secondItem.setProductId(2L);
        secondItem.setProductName("Mouse");
        secondItem.setQuantity(1);
        secondItem.setUnitPrice(new BigDecimal("1000.00"));
        secondItem.setSubtotal(new BigDecimal("1000.00"));

        order.addItem(secondItem);

        return order;
    }
}
