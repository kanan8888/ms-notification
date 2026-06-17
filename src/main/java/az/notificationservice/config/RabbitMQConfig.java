package az.notificationservice.config;

import az.notificationservice.config.properties.RabbitMQProperties;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public Queue orderEventsQueue(RabbitMQProperties rabbitMQProperties) {
        return QueueBuilder.durable(rabbitMQProperties.getQueues().getOrderEvents())
//                .withArgument("x-dead-letter-exchange", "notification.dlx")
//                .withArgument("x-dead-letter-routing-key", "notification.failed")
                .build();
    }

    @Bean
    public Queue paymentEventsQueue(RabbitMQProperties rabbitMQProperties) {
        return QueueBuilder.durable(rabbitMQProperties.getQueues().getPaymentEvents())
//                .withArgument("x-dead-letter-exchange", "notification.dlx")
//                .withArgument("x-dead-letter-routing-key", "notification.failed")
                .build();
    }

    @Bean
    public Queue verificationQueue(RabbitMQProperties rabbitMQProperties) {
        return QueueBuilder.durable(rabbitMQProperties.getQueues().getVerification())
//                .withArgument("x-dead-letter-exchange", "notification.dlx")
//                .withArgument("x-dead-letter-routing-key", "notification.failed")
                .build();
    }

    @Bean
    public TopicExchange notificationExchange(RabbitMQProperties rabbitMQProperties) {
        return new TopicExchange(rabbitMQProperties.getExchange());
    }

    @Bean
    public Binding orderEventsBinding(RabbitMQProperties rabbitMQProperties) {
        return BindingBuilder
                .bind(orderEventsQueue(rabbitMQProperties))
                .to(notificationExchange(rabbitMQProperties))
                .with("order.*");
    }

    @Bean
    public Binding paymentEventsBinding(RabbitMQProperties rabbitMQProperties) {
        return BindingBuilder
                .bind(paymentEventsQueue(rabbitMQProperties))
                .to(notificationExchange(rabbitMQProperties))
                .with("payment.*");
    }

    @Bean
    public Binding verificationBinding(RabbitMQProperties rabbitMQProperties) {
        return BindingBuilder
                .bind(verificationQueue(rabbitMQProperties))
                .to(notificationExchange(rabbitMQProperties))
                .with("verification.*");
    }

//    @Bean
//    public Queue deadLetterQueue() {
//        return QueueBuilder.durable("notification.dlq").build();
//    }
//
//    @Bean
//    public DirectExchange deadLetterExchange() {
//        return new DirectExchange("notification.dlx");
//    }
//
//    @Bean
//    public Binding dlqBinding() {
//        return BindingBuilder.bind(deadLetterQueue())
//                .to(deadLetterExchange())
//                .with("notification.failed");
//    }
}
