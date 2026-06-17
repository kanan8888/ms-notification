package az.notificationservice.listener;

import az.notificationservice.event.PaymentEvent;
import az.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;


@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventListener {

    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    @RabbitListener(queues = "#{rabbitMQProperties.queues.paymentEvents}")
    public void handlePaymentEvent(String message) {
        try {
            var event = objectMapper.readValue(message, PaymentEvent.class);
            log.info("ActionLog.PaymentEventListener - received event, " +
                    "paymentId: {}, status: {}", event.getPaymentId(), event.getStatus());

            switch (event.getStatus()) {
                case COMPLETED -> notificationService.handlePaymentCompleted(event);
                case FAILED    -> notificationService.handlePaymentFailed(event);
                default -> log.warn("ActionLog.PaymentEventListener - " +
                        "unhandled status: {}", event.getStatus());
            }
        } catch (Exception ex) {
            log.error("ActionLog.PaymentEventListener - failed to process message: {}", message, ex);
        }
    }
}
