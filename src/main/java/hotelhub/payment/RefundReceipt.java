package hotelhub.payment;

import hotelhub.shared.Money;
import java.time.LocalDate;

public record RefundReceipt(Money amount, LocalDate date) {
}
