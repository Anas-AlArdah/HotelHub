package hotelhub.audit;

import java.util.ArrayList;
import java.util.List;

public final class InMemoryAuditLog implements AuditLog {
    private final List<AuditEntry> entries = new ArrayList<>();

    @Override
    public void append(AuditEntry entry) {
        entries.add(entry);
    }

    @Override
    public List<AuditEntry> entries() {
        return List.copyOf(entries);
    }
}
