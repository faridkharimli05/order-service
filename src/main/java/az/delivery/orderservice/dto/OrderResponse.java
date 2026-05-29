package az.delivery.orderservice.dto;


import az.delivery.orderservice.enums.OrderStatus;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderResponse {
    private Long id;
    private String pickupAddress;
    private String deliveryAddress;
    private BigDecimal price;
    private Long courierId;
    private Long customerId;
    private OrderStatus status;
}