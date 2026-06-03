package az.delivery.orderservice.dto;

import lombok.Data;

@Data
public class OrderRequest {
    private Long customerId;
    private String pickupAddress;
    private String deliveryAddress;
}