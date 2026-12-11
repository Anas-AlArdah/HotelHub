package hotelhub.acceptance;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.concurrent.atomic.AtomicReference;

public final class ScenarioClock extends Clock {
    private final AtomicReference<Instant> instant;
    private final ZoneId zone;

    public ScenarioClock(LocalDate date, ZoneId zone) {
        this(new AtomicReference<>(date.atStartOfDay(zone).toInstant()), zone);
    }

    private ScenarioClock(AtomicReference<Instant> instant, ZoneId zone) {
        this.instant = instant;
        this.zone = zone;
    }

    public void advanceTo(LocalDate date) {
        Instant next = date.atStartOfDay(zone).toInstant();
        instant.updateAndGet(current -> {
            if (next.isBefore(current)) {
                throw new IllegalArgumentException("The scenario clock cannot move backwards.");
            }
            return next;
        });
    }

    @Override
    public Instant instant() {
        return instant.get();
    }

    @Override
    public ZoneId getZone() {
        return zone;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return new ScenarioClock(instant, zone);
    }
}
