package hotelhub.guest;

import hotelhub.shared.Email;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class Guest {
    private final UUID id;
    private final String name;
    private final Email email;
    private final Optional<String> phone;
    private final Membership membership;

    public Guest(UUID id, String name, Email email, Optional<String> phone, Membership membership) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Guest name is required.");
        }
        this.id = Objects.requireNonNull(id);
        this.name = name.strip();
        this.email = Objects.requireNonNull(email);
        this.phone = phone.map(String::strip).filter(value -> !value.isEmpty());
        this.membership = Objects.requireNonNull(membership);
    }

    public UUID id() {
        return id;
    }

    public String name() {
        return name;
    }

    public Email email() {
        return email;
    }

    public Optional<String> phone() {
        return phone;
    }

    public Membership membership() {
        return membership;
    }
}
