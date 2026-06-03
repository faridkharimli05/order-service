package az.delivery.orderservice.producer;


import az.delivery.orderservice.config.RabbitMqConfig;
import az.delivery.orderservice.dto.event.OrderEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderProducer {

    private final RabbitTemplate rabbitTemplate;

    public void publishOrderCreated(OrderEvent event) {
        log.info("RabbitMQ: Sending ORDER_CREATED event -> {}", event);

        rabbitTemplate.convertAndSend(
                RabbitMqConfig.ORDER_EXCHANGE,
                "order.created", // Routing key
                event
        );
    }

    public void publishOrderAssigned(OrderEvent event) {
        log.info("RabbitMQ: Sending ORDER_ASSIGNED event -> {}", event);

        rabbitTemplate.convertAndSend(
                RabbitMqConfig.ORDER_EXCHANGE,
                "order.assigned",
                event
        );
    }
    public void publishOrderDelivered(OrderEvent event) {
        log.info("RabbitMQ: Sending ORDER_DELIVERED event -> {}", event);

        rabbitTemplate.convertAndSend(
                RabbitMqConfig.ORDER_EXCHANGE,
                "order.delivered", // Routing key
                event
        );
    }
}