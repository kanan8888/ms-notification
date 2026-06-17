package az.notificationservice.service;

import az.notificationservice.event.OrderEvent;
import az.notificationservice.event.PaymentEvent;
import az.notificationservice.event.VerificationEvent;

public interface NotificationService {
    void handleOrderCreated(OrderEvent event);
    void handleOrderAssigned(OrderEvent event);
    void handleOrderPickedUp(OrderEvent event);
    void handleOrderDelivered(OrderEvent event);
    void handleOrderCancelled(OrderEvent event);
    void handlePaymentCompleted(PaymentEvent event);
    void handlePaymentFailed(PaymentEvent event);
    void handleVerification(VerificationEvent event);
}
