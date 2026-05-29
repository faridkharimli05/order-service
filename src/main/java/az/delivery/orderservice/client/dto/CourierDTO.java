package az.delivery.orderservice.client.dto;

import lombok.Data;

@Data
public class CourierDTO {
    private Long id;
    private String name;
    private String phone;
}