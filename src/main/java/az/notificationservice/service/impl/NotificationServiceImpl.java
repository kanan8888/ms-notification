package az.notificationservice.service.impl;

import az.notificationservice.annotation.Log;
import az.notificationservice.dao.entity.Notification;
import az.notificationservice.dao.repository.NotificationRepository;
import az.notificationservice.enums.NotificationChannel;
import az.notificationservice.enums.NotificationStatus;
import az.notificationservice.enums.NotificationType;
import az.notificationservice.event.OrderEvent;
import az.notificationservice.event.PaymentEvent;
import az.notificationservice.event.VerificationEvent;
import az.notificationservice.service.EmailService;
import az.notificationservice.service.NotificationService;
import az.notificationservice.service.SmsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.util.UUID;

import static az.notificationservice.enums.LogAction.*;
import static az.notificationservice.enums.NotificationChannel.EMAIL;
import static az.notificationservice.enums.NotificationChannel.SMS;
import static az.notificationservice.enums.NotificationStatus.FAILED;
import static az.notificationservice.enums.NotificationStatus.SENT;
import static az.notificationservice.enums.NotificationType.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final EmailService emailService;
    private final SmsService smsService;
    private final NotificationRepository notificationRepository;
    private final MessageSource messageSource;

    @Log(HandleOrderCreated)
    public void handleOrderCreated(OrderEvent event) {
        var message = getMessage("notification.order.created", event.getOrderId());
        sendEmail(event.getCustomerId(), event.getCustomerEmail(), message, ORDER_CREATED);
    }

    @Log(HandleOrderAssigned)
    public void handleOrderAssigned(OrderEvent event) {
        var message = getMessage("notification.order.assigned", event.getOrderId());
        sendEmail(event.getCustomerId(), event.getCustomerEmail(), message, ORDER_ASSIGNED);
    }

    @Log(HandleOrderPickedUp)
    public void handleOrderPickedUp(OrderEvent event) {
        var message = getMessage("notification.order.picked.up", event.getOrderId());
        sendEmail(event.getCustomerId(), event.getCustomerEmail(), message, ORDER_PICKED_UP);
    }

    @Log(HandleOrderDelivered)
    public void handleOrderDelivered(OrderEvent event) {
        var message = getMessage("notification.order.delivered", event.getOrderId());
        sendEmail(event.getCustomerId(), event.getCustomerEmail(), message, ORDER_DELIVERED);
    }

    @Log(HandleOrderCancelled)
    public void handleOrderCancelled(OrderEvent event) {
        var message = getMessage("notification.order.cancelled", event.getOrderId());
        sendEmail(event.getCustomerId(), event.getCustomerEmail(), message, ORDER_CANCELLED);
    }

    @Log(HandlePaymentCompleted)
    public void handlePaymentCompleted(PaymentEvent event) {
        var message = getMessage("notification.payment.completed", event.getAmount());
        sendEmail(event.getCustomerId(), event.getCustomerEmail(), message, PAYMENT_COMPLETED);
    }

    @Log(HandlePaymentFailed)
    public void handlePaymentFailed(PaymentEvent event) {
        var message = getMessage("notification.payment.failed", event.getAmount());
        sendEmail(event.getCustomerId(), event.getCustomerEmail(), message, PAYMENT_FAILED);
    }

    @Log(HandleVerification)
    public void handleVerification(VerificationEvent event) {
        var message = getMessage("notification.verification.otp", event.getOtpCode());
        sendSms(event.getUserId(), event.getRecipient(), message, OTP);
    }

    private void sendEmail(UUID recipientId, String email,
                           String message, NotificationType type) {
        var notification = save(recipientId, email, message, type, EMAIL);
        try {
            emailService.send(email, message);
            updateStatus(notification, SENT, null);
        } catch (Exception ex) {
            log.error("ActionLog.NotificationService.sendEmail - failed, " +
                    "recipientId: {}", recipientId, ex);
            updateStatus(notification, FAILED, ex.getMessage());
        }
    }

    private void sendSms(UUID recipientId, String phoneNumber,
                         String message, NotificationType type) {
        var notification = save(recipientId, phoneNumber, message, type, SMS);
        try {
            smsService.send(phoneNumber, message);
            updateStatus(notification, SENT, null);
        } catch (Exception ex) {
            log.error("ActionLog.NotificationService.sendSms - failed, " +
                    "recipientId: {}", recipientId, ex);
            updateStatus(notification, FAILED, ex.getMessage());
        }
    }

    private Notification save(UUID recipientId, String recipient,
                              String message, NotificationType type, NotificationChannel channel) {
        return notificationRepository.save(Notification.builder()
                .recipientId(recipientId)
                .recipient(recipient)
                .message(message)
                .type(type)
                .channel(channel)
                .build());
    }

    private void updateStatus(Notification notification,
                              NotificationStatus status, String errorMessage) {
        notification.setStatus(status);
        notification.setErrorMessage(errorMessage);
        notificationRepository.save(notification);
    }

    private String getMessage(String key, Object... args) {
        return messageSource.getMessage(key, args, LocaleContextHolder.getLocale());
    }
}
