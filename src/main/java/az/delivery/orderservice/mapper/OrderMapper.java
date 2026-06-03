package az.delivery.orderservice.mapper;


import az.delivery.orderservice.dto.OrderRequest;
import az.delivery.orderservice.dto.OrderResponse;
import az.delivery.orderservice.entity.Order;
import az.delivery.orderservice.enums.OrderStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.math.BigDecimal;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "customerId", source = "request.customerId")
    Order toEntity(OrderRequest request, BigDecimal price, Long courierId, OrderStatus status);

    OrderResponse toResponse(Order order);
}