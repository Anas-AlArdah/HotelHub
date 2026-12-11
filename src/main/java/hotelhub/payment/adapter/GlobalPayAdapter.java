package hotelhub.payment.adapter;

import com.thirdparty.GlobalPayGateway;
import com.thirdparty.GlobalPayGateway.GlobalPayException;
import hotelhub.error.PaymentDeclinedException;
import hotelhub.payment.PaymentGateway;
import hotelhub.payment.PaymentProvider;
import hotelhub.shared.Money;
import java.util.UUID;

public final class GlobalPayAdapter implements PaymentGateway {
    private final GlobalPayGateway sdk;
    private final String apiToken;

    public GlobalPayAdapter(GlobalPayGateway sdk, String apiToken) {
        this.sdk = sdk;
        this.apiToken = apiToken;
    }

    @Override
    public PaymentProvider provider() {
        return PaymentProvider.GLOBALPAY;
    }

    @Override
    public String charge(Money amount, UUID reference) {
        try {
            return sdk.charge(apiToken, amount.amount(), amount.currency().getCurrencyCode(), reference.toString());
        } catch (GlobalPayException exception) {
            if ("DECLINED: over limit".equals(exception.getMessage())) {
                throw new PaymentDeclinedException(
                        "GlobalPay declined the payment because it is over the GlobalPay limit of 3000.00.");
            }
            throw new PaymentDeclinedException("GlobalPay declined the payment. Check that the amount is positive.");
        }
    }

    @Override
    public void refund(String transactionId, Money amount) {
        try {
            sdk.refund(apiToken, transactionId, amount.amount());
        } catch (GlobalPayException exception) {
            throw new PaymentDeclinedException("GlobalPay declined the refund.");
        }
    }
}
