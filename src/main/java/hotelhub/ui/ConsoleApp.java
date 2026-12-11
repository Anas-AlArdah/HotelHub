package hotelhub.ui;

import java.util.NoSuchElementException;

public final class ConsoleApp {
    private final ConsoleIO io;
    private final ReceptionistMenu receptionist;
    private final HousekeepingMenu housekeeping;
    private final ManagerMenu manager;
    private final Runnable runAcceptanceScenarios;

    public ConsoleApp(ConsoleIO io, ReceptionistMenu receptionist, HousekeepingMenu housekeeping, ManagerMenu manager,
            Runnable runAcceptanceScenarios) {
        this.io = io;
        this.receptionist = receptionist;
        this.housekeeping = housekeeping;
        this.manager = manager;
        this.runAcceptanceScenarios = runAcceptanceScenarios;
    }

    public void run() {
        try {
            while (true) {
                io.print("""
                        HotelHub

                        1. Receptionist
                        2. Housekeeping
                        3. Manager
                        4. Run acceptance scenarios
                        5. Exit
                        """);
                switch (io.read("Choice: ")) {
                    case "1" -> receptionist.run();
                    case "2" -> housekeeping.run();
                    case "3" -> manager.run();
                    case "4" -> runAcceptanceScenarios.run();
                    case "5" -> { return; }
                    default -> io.print("Choose a menu number.");
                }
            }
        } catch (NoSuchElementException exception) {
            io.print("Input closed. Exiting HotelHub.");
        }
    }
}
