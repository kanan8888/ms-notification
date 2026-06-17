package az.notificationservice.service.impl;

import az.notificationservice.annotation.Log;
import az.notificationservice.config.properties.TwilioProperties;
import az.notificationservice.service.SmsService;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import static az.notificationservice.enums.LogAction.SendSms;

@Slf4j
@Service
@RequiredArgsConstructor
public class SmsServiceImpl implements SmsService {

    private final TwilioProperties twilioProperties;

    @PostConstruct
    public void init() {
        Twilio.init(twilioProperties.getAccountSid(), twilioProperties.getAuthToken());
    }

    @Log(SendSms)
    public void send(String to, String message) {
        Message.creator(
                new PhoneNumber(to),
                new PhoneNumber(twilioProperties.getFromNumber()),
                message
        ).create();
    }
}
