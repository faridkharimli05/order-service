package az.delivery.orderservice.consumer;
import az.delivery.orderservice.dto.event.PaymentSuccessEvent;
import az.delivery.orderservice.enums.OrderStatus;
import az.delivery.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderPaymentConsumer {

    private final OrderRepository orderRepository;

    @RabbitListener(queues = "payment-success-queue")
    @Transactional
    public void handlePaymentSuccess(PaymentSuccessEvent event) {
        log.info("Message received: Payment successful, Order ID: {}", event.getOrderId());

        orderRepository.findById(event.getOrderId()).ifPresent(order -> {
            order.setStatus(OrderStatus.PAID);
            orderRepository.save(order);
            log.info("Order ID: {} status updated to PAID!", order.getId());
        });
    }
}