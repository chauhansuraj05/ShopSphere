
package com.shopsphere.order.service;

import com.shopsphere.order.dto.OrderRequest;
import com.shopsphere.order.dto.OrderResponse;

import java.util.List;

public interface OrderService {

    OrderResponse createOrder(OrderRequest request);

    OrderResponse getOrderById(Long orderId);

    List<OrderResponse> getCustomerOrders(Long customerId);

    OrderResponse cancelOrder(Long orderId);

    OrderResponse markOrderPaid(Long orderId);
}
