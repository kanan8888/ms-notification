package az.notificationservice.listener;

import az.notificationservice.event.OrderEvent;
import az.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;



@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventListener {

    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    @RabbitListener(queues = "#{rabbitMQProperties.queues.orderEvents}")
    public void handleOrderEvent(String message) {
        try {
            var event = objectMapper.readValue(message, OrderEvent.class);
            log.info("ActionLog.OrderEventListener - received event, " +
                    "orderId: {}, status: {}", event.getOrderId(), event.getStatus());

            switch (event.getStatus()) {
                case CREATED   -> notificationService.handleOrderCreated(event);
                case ASSIGNED  -> notificationService.handleOrderAssigned(event);
                case PICKED_UP -> notificationService.handleOrderPickedUp(event);
                case DELIVERED -> notificationService.handleOrderDelivered(event);
                case CANCELLED -> notificationService.handleOrderCancelled(event);
                default -> log.warn("ActionLog.OrderEventListener - " +
                        "unhandled status: {}", event.getStatus());
            }
        } catch (Exception ex) {
            log.error("ActionLog.OrderEventListener - failed to process message: {}", message, ex);
        }
    }
}
