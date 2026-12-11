package hotelhub.payment;

import hotelhub.shared.Money;

public record PaymentReceipt(PaymentProvider provider, String transactionId, Money amount) {
}
