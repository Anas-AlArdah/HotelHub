package hotelhub.housekeeping;

import hotelhub.event.BookingEvent;
import hotelhub.event.BookingEventType;
import hotelhub.event.BookingListener;
import java.util.Map;
import java.util.function.Consumer;

public final class HousekeepingListener implements BookingListener {
    private final HousekeepingService housekeeping;
    private final Map<BookingEventType, Consumer<BookingEvent>> handlers;

    public HousekeepingListener(HousekeepingService housekeeping) {
        this.housekeeping = housekeeping;
        handlers = Map.of(BookingEventType.CHECKED_OUT, this::openTask,
                BookingEventType.CHECKOUT_UNDONE, this::withdrawTask);
    }

    @Override
    public void onBookingEvent(BookingEvent event) {
        Consumer<BookingEvent> handler = handlers.get(event.type());
        if (handler != null) {
            handler.accept(event);
        }
    }

    private void openTask(BookingEvent event) {
        housekeeping.openCheckoutTask(event.bookingId(), event.roomNumber(), event.at());
    }

    private void withdrawTask(BookingEvent event) {
        housekeeping.withdrawCheckoutTask(event.bookingId());
    }
}
