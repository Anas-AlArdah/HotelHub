package hotelhub.ui;

import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.function.Function;

public final class ConsoleIO {
    private final Scanner input;
    private final PrintWriter output;

    public ConsoleIO(Scanner input, PrintWriter output) {
        this.input = input;
        this.output = output;
    }

    public String read(String prompt) {
        output.print(prompt);
        output.flush();
        if (!input.hasNextLine()) {
            throw new java.util.NoSuchElementException("Console input ended.");
        }
        return input.nextLine().strip();
    }

    public void print(String message) {
        output.println(message);
        output.flush();
    }

    LocalDate date(String prompt) {
        try {
            return LocalDate.parse(read(prompt));
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("Enter a date in YYYY-MM-DD format.");
        }
    }

    YearMonth month(String prompt) {
        try {
            return YearMonth.parse(read(prompt));
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("Enter a month in YYYY-MM format.");
        }
    }

    boolean yesOrNo(String prompt) {
        return switch (read(prompt).toLowerCase(Locale.ROOT)) {
            case "y", "yes" -> true;
            case "", "n", "no" -> false;
            default -> throw new IllegalArgumentException("Enter y for yes or n for no.");
        };
    }

    <T> T choose(List<T> values, Function<T, String> description, String label) {
        if (values.isEmpty()) {
            throw new IllegalArgumentException("No " + label + " choices are available.");
        }
        for (int index = 0; index < values.size(); index++) {
            print((index + 1) + ". " + description.apply(values.get(index)));
        }
        try {
            int selection = Integer.parseInt(read("Select " + label + " (1-" + values.size() + "): "));
            if (selection >= 1 && selection <= values.size()) {
                return values.get(selection - 1);
            }
        } catch (NumberFormatException exception) {
            // All invalid selections get the same message.
        }
        throw new IllegalArgumentException("Select a number from 1 to " + values.size() + ".");
    }
}
