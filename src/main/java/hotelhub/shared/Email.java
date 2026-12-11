package hotelhub.shared;

import hotelhub.error.InvalidEmailException;
import java.util.regex.Pattern;

public record Email(String value) {
    private static final Pattern ADDRESS = Pattern.compile(
            "[^\\s@.]+(?:\\.[^\\s@.]+)*@[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?"
                    + "(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?)+");

    public Email {
        if (value == null || !ADDRESS.matcher(value.strip()).matches()) {
            throw new InvalidEmailException("Invalid email address. Use an address such as guest@example.com.");
        }
        value = value.strip();
    }
}
