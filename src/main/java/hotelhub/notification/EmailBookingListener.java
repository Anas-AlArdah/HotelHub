package hotelhub.notification;

import hotelhub.event.BookingEvent;
import hotelhub.event.BookingListener;
import java.util.function.Consumer;

public final class EmailBookingListener implements BookingListener {
    private final Consumer<String> send;

    public EmailBookingListener(Consumer<String> send) {
        this.send = send;
    }

    @Override
    public void onBookingEvent(BookingEvent event) {
        try {
            send.accept("[Email] To " + event.guest().email().value() + " | Booking " + event.bookingId()
                    + " | Room " + event.roomNumber() + " | " + event.from().orElse("NEW")
                    + " -> " + event.to().orElse("REMOVED"));
        } catch (RuntimeException exception) {
            System.getLogger(EmailBookingListener.class.getName()).log(System.Logger.Level.WARNING,
                    "Could not send booking email for " + event.bookingId(), exception);
        }
    }
}
