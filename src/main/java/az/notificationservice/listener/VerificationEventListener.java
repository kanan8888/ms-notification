package az.notificationservice.listener;

import az.notificationservice.event.VerificationEvent;
import az.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;


@Slf4j
@Component
@RequiredArgsConstructor
public class VerificationEventListener {

    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    @RabbitListener(queues = "#{rabbitMQProperties.queues.verification}")
    public void handleVerificationEvent(String message) {
        try {
            var event = objectMapper.readValue(message, VerificationEvent.class);
            log.info("ActionLog.VerificationEventListener - received event, " +
                    "userId: {}, type: {}", event.getUserId(), event.getType());

            notificationService.handleVerification(event);
        } catch (Exception ex) {
            log.error("ActionLog.VerificationEventListener - failed to process message: {}", message, ex);
        }
    }
}