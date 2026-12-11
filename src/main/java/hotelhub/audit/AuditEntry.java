package hotelhub.audit;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public record AuditEntry(Instant at, String action, Optional<UUID> bookingId, String detail) {
}
