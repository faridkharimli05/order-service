package az.delivery.orderservice.service;
import az.delivery.orderservice.client.CourierClient;
import az.delivery.orderservice.client.dto.CourierDTO;
import az.delivery.orderservice.client.dto.PageDTO;
import az.delivery.orderservice.dto.OrderRequest;
import az.delivery.orderservice.dto.OrderResponse;
import az.delivery.orderservice.dto.event.OrderEvent;
import az.delivery.orderservice.entity.Order;
import az.delivery.orderservice.enums.OrderStatus;
import az.delivery.orderservice.exception.OrderNotFoundException;
import az.delivery.orderservice.mapper.OrderMapper;
import az.delivery.orderservice.producer.OrderProducer;
import az.delivery.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;



@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CourierClient courierClient;
    private final OrderProducer orderProducer;
    private final OrderMapper orderMapper;

    @Override
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        log.info("Creating new order process started for request: {}", request);

        BigDecimal deliveryPrice = calculateDeliveryPrice(request);
        Long assignedCourierId = findAvailableCourier();

        Order savedOrder = saveOrderToDatabase(request, deliveryPrice, assignedCourierId);
        publishOrderEvents(savedOrder);

        return orderMapper.toResponse(savedOrder);
    }

    private BigDecimal calculateDeliveryPrice(OrderRequest request) {
        String pickup = request.getPickupAddress() != null ? request.getPickupAddress() : "";
        String delivery = request.getDeliveryAddress() != null ? request.getDeliveryAddress() : "";

        int basePrice = 3;
        int distanceFactor = (pickup.length() + delivery.length()) % 10;
        double surgeMultiplier = 1.0 + (Math.random() * 0.5);
        double finalPrice = (basePrice + distanceFactor) * surgeMultiplier;

        return BigDecimal.valueOf(finalPrice).setScale(2, RoundingMode.HALF_UP);
    }

    private Long findAvailableCourier() {
        log.info("Requesting available couriers...");

        try {
            PageDTO<CourierDTO> pageDTO = courierClient.getAvailableCouriers(0, 5);

            if (pageDTO == null || pageDTO.getContent() == null || pageDTO.getContent().isEmpty()) {
                throw new RuntimeException("Courier not found.");
            }

            Long courierId = pageDTO.getContent().get(0).getId();
            log.info("Assigned courier ID: {}", courierId);

            return courierId;

        } catch (Exception e) {
            log.error("Error: {}", e.getMessage());
            throw new RuntimeException("Connection error with Courier Service.");
        }
    }

    private Order saveOrderToDatabase(OrderRequest request, BigDecimal price, Long courierId) {
        Order order = orderMapper.toEntity(request, price, courierId, OrderStatus.ASSIGNED);
        Order savedOrder = orderRepository.save(order);
        log.info("Order successfully saved to database. ID: {}", savedOrder.getId());
        return savedOrder;
    }

    private void publishOrderEvents(Order order) {
        OrderEvent orderEvent = OrderEvent.builder()
                .orderId(order.getId())
                .courierId(order.getCourierId())
                .price(order.getPrice())
                .build();

        orderProducer.publishOrderCreated(orderEvent);
        orderProducer.publishOrderAssigned(orderEvent);
        log.info("Asynchronous RabbitMQ events published for Order ID: {}", order.getId());
    }
    @Override
    public OrderStatus getOrderStatus(Long id) {
        return orderRepository.findById(id)
                .map(Order::getStatus)
                .orElseThrow(() -> new OrderNotFoundException("Order ID: " + id + " not found!"));
    }

    @Override
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + id));
        return orderMapper.toResponse(order);
    }

    @Override
    public List<OrderResponse> getOrdersByCustomer(Long customerId) {
        return orderRepository.findAllByCustomerId(customerId)
                .stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void cancelOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + id));
        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
    }
}