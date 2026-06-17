package az.notificationservice.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.rabbitmq")
public class RabbitMQProperties {
    private String exchange;
    private Queues queues;

    @Getter
    @Setter
    public static class Queues {
        private String orderEvents;
        private String paymentEvents;
        private String verification;
    }
}