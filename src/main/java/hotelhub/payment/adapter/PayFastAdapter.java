package hotelhub.payment.adapter;

import com.thirdparty.PayFastClient;
import hotelhub.error.PaymentDeclinedException;
import hotelhub.payment.PaymentGateway;
import hotelhub.payment.PaymentProvider;
import hotelhub.shared.Money;
import java.util.UUID;

public final class PayFastAdapter implements PaymentGateway {
    private final PayFastClient sdk;
    private final String merchantKey;

    public PayFastAdapter(PayFastClient sdk, String merchantKey) {
        this.sdk = sdk;
        this.merchantKey = merchantKey;
    }

    @Override
    public PaymentProvider provider() {
        return PaymentProvider.PAYFAST;
    }

    @Override
    public String charge(Money amount, UUID reference) {
        verify(sdk.makeTxn(merchantKey, cents(amount), amount.currency().getCurrencyCode()));
        return reference.toString();
    }

    @Override
    public void refund(String transactionId, Money amount) {
        verify(sdk.reverseTxn(merchantKey, cents(amount)));
    }

    private long cents(Money amount) {
        try {
            return amount.amount().movePointRight(2).longValueExact();
        } catch (ArithmeticException exception) {
            throw new PaymentDeclinedException("PayFast declined the transaction because the amount is too large.");
        }
    }

    private void verify(int code) {
        switch (code) {
            case 0 -> { }
            case 402 -> throw new PaymentDeclinedException("PayFast declined the transaction because the amount is invalid.");
            case 451 -> throw new PaymentDeclinedException("PayFast declined the transaction because it is over the PayFast limit of 5000.00.");
            default -> throw new PaymentDeclinedException("PayFast declined the transaction.");
        }
    }
}
