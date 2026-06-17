package az.notificationservice.service;

public interface SmsService {
    void send(String to, String message);
}
