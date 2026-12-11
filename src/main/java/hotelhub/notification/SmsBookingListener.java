package hotelhub.notification;

import hotelhub.event.BookingEvent;
import hotelhub.event.BookingListener;
import java.util.function.Consumer;

public final class SmsBookingListener implements BookingListener {
    private final Consumer<String> send;

    public SmsBookingListener(Consumer<String> send) {
        this.send = send;
    }

    @Override
    public void onBookingEvent(BookingEvent event) {
        try {
            event.guest().phone().ifPresent(phone ->
                    send.accept("[SMS] To " + phone + " | Booking " + event.bookingId()
                    + " | Room " + event.roomNumber() + " | " + event.from().orElse("NEW")
                    + " -> " + event.to().orElse("REMOVED")));
        } catch (RuntimeException exception) {
            System.getLogger(SmsBookingListener.class.getName()).log(System.Logger.Level.WARNING,
                    "Could not send booking SMS for " + event.bookingId(), exception);
        }
    }
}
