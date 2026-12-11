package hotelhub.app;

import hotelhub.audit.AuditLog;
import hotelhub.booking.BookingService;
import hotelhub.command.CommandHistory;
import hotelhub.guest.GuestService;
import hotelhub.housekeeping.HousekeepingService;
import hotelhub.payment.PaymentService;
import hotelhub.pricing.PricingPolicy;
import hotelhub.pricing.PricingService;
import hotelhub.report.ReportService;
import hotelhub.repository.RoomRepository;
import java.util.Map;

public record HotelServices(RoomRepository rooms, GuestService guests, BookingService bookings, PricingService pricing,
        PaymentService payments, HousekeepingService housekeeping, CommandHistory history, AuditLog audit,
        ReportService reports, Map<String, PricingPolicy> policies) {
    public HotelServices {
        policies = Map.copyOf(policies);
    }
}
