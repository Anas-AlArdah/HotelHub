package hotelhub.payment;

import hotelhub.shared.Money;
import java.util.UUID;

public interface PaymentGateway {
    PaymentProvider provider();
    String charge(Money amount, UUID reference);
    void refund(String transactionId, Money amount);
}
