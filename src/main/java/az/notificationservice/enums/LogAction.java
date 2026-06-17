package az.notificationservice.enums;

public enum LogAction {
    HandleOrderCreated,
    HandleOrderAssigned,
    HandleOrderPickedUp,
    HandleOrderDelivered,
    HandleOrderCancelled,
    HandlePaymentCompleted,
    HandlePaymentFailed,
    HandleVerification,
    HandleOrderEvent,
    HandlePaymentEvent,
    HandleVerificationEvent,
    SendEmail,
    SendSms
}
