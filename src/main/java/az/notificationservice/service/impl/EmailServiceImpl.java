package az.notificationservice.service.impl;

import az.notificationservice.annotation.Log;
import az.notificationservice.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.mail.autoconfigure.MailProperties;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import static az.notificationservice.enums.LogAction.SendEmail;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final MailProperties mailProperties;

    @Log(SendEmail)
    public void send(String to, String message) {
        var email = new SimpleMailMessage();
        email.setFrom(mailProperties.getUsername());
        email.setTo(to);
        email.setSubject("DeliverX Bildiriş");
        email.setText(message);
        mailSender.send(email);
    }
}
