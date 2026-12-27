package com.shopsphere.order.service;

import com.shopsphere.order.client.ProductServiceClient;
import com.shopsphere.order.client.ProductServiceClient.ProductDetails;

import com.shopsphere.order.dto.*;

import com.shopsphere.order.entity.CustomerOrder;
import com.shopsphere.order.entity.OrderItem;

import com.shopsphere.order.enums.OrderStatus;

import com.shopsphere.order.exception.*;

import com.shopsphere.order.repository.OrderRepository;
import com.shopsphere.order.service.OrderService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductServiceClient productServiceClient;

    @Override
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {

        Set<Long> productIds = new HashSet<>();

        List<OrderItem> items = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        // Prepare order items using trusted product information.
        for (OrderItemRequest itemRequest : request.items()) {

            if (!productIds.add(itemRequest.productId())) {
                throw new IllegalArgumentException(
                        "Duplicate product ID: " + itemRequest.productId()
                );
            }

            ProductDetails product =
                    productServiceClient.getProduct(
                            itemRequest.productId()
                    );

            if (product == null || product.id() == null) {
                throw new ProductServiceException(
                        "Invalid product response", null
                );
            }

            if (!"ACTIVE".equalsIgnoreCase(product.status())) {
                throw new IllegalStateException(
                        "Product is not active: " + product.id()
                );
            }

            if (product.stockQuantity() < itemRequest.quantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for product: " + product.name()
                );
            }

            BigDecimal subtotal = product.price().multiply(
                    BigDecimal.valueOf(itemRequest.quantity())
            );

            OrderItem item = new OrderItem();

            item.setProductId(product.id());
            item.setProductName(product.name());
            item.setQuantity(itemRequest.quantity());
            item.setUnitPrice(product.price());
            item.setSubtotal(subtotal);

            items.add(item);

            totalAmount = totalAmount.add(subtotal);
        }

        List<OrderItem> reservedItems = new ArrayList<>();

        try {

            // Deduct stock through Product Service.
            for (OrderItem item : items) {

                productServiceClient.reduceStock(
                        item.getProductId(),
                        item.getQuantity()
                );

                reservedItems.add(item);
            }

            CustomerOrder order = new CustomerOrder();

            order.setCustomerId(request.customerId());
            order.setStatus(OrderStatus.CONFIRMED);
            order.setTotalAmount(totalAmount);

            for (OrderItem item : items) {
                order.addItem(item);
            }

            CustomerOrder savedOrder = orderRepository.save(order);

            return toResponse(savedOrder);

        } catch (RuntimeException exception) {

            // Restore previously deducted stock if order creation fails.
            restoreReservedStock(reservedItems, exception);

            throw exception;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId) {

        CustomerOrder order = findOrder(orderId);

        return toResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getCustomerOrders(Long customerId) {

        return orderRepository
                .findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(Long orderId) {

        CustomerOrder order = findOrder(orderId);

        if (order.getStatus() == OrderStatus.CANCELLED) {
            return toResponse(order);
        }

        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw new IllegalStateException(
                    "Only confirmed orders can be cancelled"
            );
        }

        List<OrderItem> restoredItems = new ArrayList<>();

        try {

            // Restore stock for every product in the order.
            for (OrderItem item : order.getItems()) {

                productServiceClient.addStock(
                        item.getProductId(),
                        item.getQuantity()
                );

                restoredItems.add(item);
            }

            order.setStatus(OrderStatus.CANCELLED);

            CustomerOrder cancelledOrder =
                    orderRepository.save(order);

            return toResponse(cancelledOrder);

        } catch (RuntimeException exception) {

            // Reverse stock restoration if cancellation fails.
            reverseRestoredStock(restoredItems, exception);

            throw exception;
        }
    }


    @Override
    @Transactional
    public OrderResponse markOrderPaid(Long orderId) {

        CustomerOrder order = findOrder(orderId);

        // Allow safe retries if payment notification is repeated.
        if (order.getStatus() == OrderStatus.PAID) {
            return toResponse(order);
        }

        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw new IllegalStateException(
                    "Only confirmed orders can be marked as paid"
            );
        }

        order.setStatus(OrderStatus.PAID);

        CustomerOrder savedOrder = orderRepository.save(order);

        return toResponse(savedOrder);
    }

    private CustomerOrder findOrder(Long orderId) {

        return orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(
                        "Order not found with ID: " + orderId
                ));
    }

    private OrderResponse toResponse(CustomerOrder order) {

        List<OrderItemResponse> itemResponses =
                order.getItems()
                        .stream()
                        .map(item -> new OrderItemResponse(
                                item.getProductId(),
                                item.getProductName(),
                                item.getQuantity(),
                                item.getUnitPrice(),
                                item.getSubtotal()
                        ))
                        .toList();

        return new OrderResponse(
                order.getId(),
                order.getCustomerId(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getCreatedAt(),
                itemResponses
        );
    }

    private void restoreReservedStock(
            List<OrderItem> reservedItems,
            RuntimeException originalException) {

        for (int i = reservedItems.size() - 1; i >= 0; i--) {

            OrderItem item = reservedItems.get(i);

            try {
                productServiceClient.addStock(
                        item.getProductId(),
                        item.getQuantity()
                );

            } catch (RuntimeException compensationException) {
                originalException.addSuppressed(compensationException);
            }
        }
    }

    private void reverseRestoredStock(
            List<OrderItem> restoredItems,
            RuntimeException originalException) {

        for (int i = restoredItems.size() - 1; i >= 0; i--) {

            OrderItem item = restoredItems.get(i);

            try {
                productServiceClient.reduceStock(
                        item.getProductId(),
                        item.getQuantity()
                );

            } catch (RuntimeException compensationException) {
                originalException.addSuppressed(compensationException);
            }
        }
    }
}
