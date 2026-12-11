package hotelhub.payment;

import hotelhub.guest.Membership;
import hotelhub.shared.Money;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class PaymentService {
    private final Map<PaymentProvider, PaymentGateway> gateways;
    private final Map<Membership, RefundPolicy> refundPolicies;
    private final Clock clock;
    private PaymentProvider active;

    public PaymentService(Map<PaymentProvider, PaymentGateway> gateways, PaymentProvider active,
            Map<Membership, RefundPolicy> refundPolicies, Clock clock) {
        this.gateways = Map.copyOf(gateways);
        this.refundPolicies = Map.copyOf(refundPolicies);
        this.clock = clock;
        useProvider(active);
    }

    public void useProvider(PaymentProvider provider) {
        if (provider == null || !gateways.containsKey(provider)) {
            throw new IllegalArgumentException("Payment provider is not configured: " + provider + ".");
        }
        active = provider;
    }

    public PaymentReceipt charge(Money total, UUID reference) {
        PaymentGateway gateway = gateways.get(active);
        String transactionId = gateway.charge(total, reference);
        return new PaymentReceipt(gateway.provider(), transactionId, total);
    }

    public Optional<RefundReceipt> refund(PaymentReceipt receipt, Membership membership, LocalDate checkIn) {
        LocalDate today = LocalDate.now(clock);
        long days = ChronoUnit.DAYS.between(today, checkIn);
        RefundPolicy policy = refundPolicies.get(membership);
        Money amount = Money.of(receipt.amount().amount().multiply(policy.fraction(days)), receipt.amount().currency());
        if (!amount.isPositive()) {
            return Optional.empty();
        }
        gateways.get(receipt.provider()).refund(receipt.transactionId(), amount);
        return Optional.of(new RefundReceipt(amount, today));
    }
}
