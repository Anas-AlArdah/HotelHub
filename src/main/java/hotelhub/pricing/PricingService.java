package hotelhub.pricing;

import hotelhub.booking.BookingExtras;
import hotelhub.guest.Membership;
import hotelhub.room.Room;
import hotelhub.shared.DateRange;
import hotelhub.shared.Money;
import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

public final class PricingService {
    private static final BigDecimal VAT_FACTOR = new BigDecimal("1.16");
    private final PriceCalculator base;
    private final Currency currency;
    private PricingPolicy activePolicy;

    public PricingService(PriceCalculator base, PricingPolicy policy, Currency currency) {
        this.base = base;
        this.currency = currency;
        usePolicy(policy);
    }

    public void usePolicy(PricingPolicy policy) {
        activePolicy = Objects.requireNonNull(policy);
    }

    public Money quote(Room room, DateRange stay, Membership membership, BookingExtras extras) {
        PriceCalculator calculator = base;
        if (extras.extraBed()) {
            calculator = new ExtraBedDecorator(calculator);
        }
        if (extras.airportPickup()) {
            calculator = new AirportPickupDecorator(calculator);
        }
        if (extras.lateCheckout()) {
            calculator = new LateCheckoutDecorator(calculator);
        }
        BigDecimal subtotal = calculator.subtotal(room, stay.nights());
        BigDecimal adjusted = activePolicy.adjust(subtotal, stay, membership);
        return Money.of(adjusted.multiply(VAT_FACTOR), currency);
    }
}
