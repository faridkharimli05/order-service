package az.delivery.orderservice.service;



import az.delivery.orderservice.dto.OrderRequest;
import az.delivery.orderservice.dto.OrderResponse;
import az.delivery.orderservice.enums.OrderStatus;

import java.util.List;

public interface OrderService {
    OrderResponse createOrder(OrderRequest request);
    OrderStatus getOrderStatus(Long id);
    OrderResponse getOrderById(Long id);
    List<OrderResponse> getOrdersByCustomer(Long customerId);
    void cancelOrder(Long id);
}
