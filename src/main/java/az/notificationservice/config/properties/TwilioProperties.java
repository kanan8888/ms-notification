package az.notificationservice.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.twilio")
public class TwilioProperties {
    private String accountSid;
    private String authToken;
    private String fromNumber;
}
