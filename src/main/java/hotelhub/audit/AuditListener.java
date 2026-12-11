package hotelhub.audit;

import hotelhub.event.BookingEvent;
import hotelhub.event.BookingListener;
import java.util.Optional;

public final class AuditListener implements BookingListener {
    private final AuditLog log;

    public AuditListener(AuditLog log) {
        this.log = log;
    }

    @Override
    public void onBookingEvent(BookingEvent event) {
        String detail = "Room " + event.roomNumber() + " | " + event.from().orElse("NEW")
                + " -> " + event.to().orElse("REMOVED");
        log.append(new AuditEntry(event.at(), event.type().name(), Optional.of(event.bookingId()), detail));
    }
}
