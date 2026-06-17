package az.notificationservice.event;

import az.notificationservice.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Builder
@AllArgsConstructor
public class PaymentEvent {
    private UUID paymentId;
    private UUID orderId;
    private UUID customerId;
    private String customerEmail;
    private BigDecimal amount;
    private PaymentStatus status;
    private String timestamp;
}
