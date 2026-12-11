package hotelhub.app;

import com.thirdparty.GlobalPayGateway;
import com.thirdparty.PayFastClient;
import hotelhub.acceptance.AcceptanceScenarioRunner;
import hotelhub.acceptance.ScenarioResult;
import hotelhub.audit.AuditListener;
import hotelhub.audit.AuditLog;
import hotelhub.audit.InMemoryAuditLog;
import hotelhub.booking.BookingService;
import hotelhub.command.CommandHistory;
import hotelhub.error.RoomLoadException;
import hotelhub.event.BookingEventPublisher;
import hotelhub.event.BookingEventType;
import hotelhub.guest.GuestService;
import hotelhub.guest.Membership;
import hotelhub.housekeeping.HousekeepingListener;
import hotelhub.housekeeping.HousekeepingService;
import hotelhub.notification.EmailBookingListener;
import hotelhub.notification.SmsBookingListener;
import hotelhub.payment.DateBasedRefundPolicy;
import hotelhub.payment.GoldRefundPolicy;
import hotelhub.payment.PaymentProvider;
import hotelhub.payment.PaymentService;
import hotelhub.payment.RefundPolicy;
import hotelhub.payment.adapter.GlobalPayAdapter;
import hotelhub.payment.adapter.PayFastAdapter;
import hotelhub.pricing.BasePriceCalculator;
import hotelhub.pricing.PricingPolicy;
import hotelhub.pricing.PricingService;
import hotelhub.pricing.RamadanPricingPolicy;
import hotelhub.pricing.StandardPricingPolicy;
import hotelhub.report.ReportFormatter;
import hotelhub.report.ReportService;
import hotelhub.report.TextReportExporter;
import hotelhub.repository.BookingRepository;
import hotelhub.repository.GuestRepository;
import hotelhub.repository.RoomRepository;
import hotelhub.repository.memory.InMemoryBookingRepository;
import hotelhub.repository.memory.InMemoryGuestRepository;
import hotelhub.repository.memory.InMemoryHousekeepingTaskRepository;
import hotelhub.repository.memory.InMemoryRoomRepository;
import hotelhub.room.DoubleRoomCreator;
import hotelhub.room.RoomFileLoader;
import hotelhub.room.SingleRoomCreator;
import hotelhub.room.SuiteRoomCreator;
import hotelhub.ui.ConsoleApp;
import hotelhub.ui.ConsoleIO;
import hotelhub.ui.HousekeepingMenu;
import hotelhub.ui.ManagerMenu;
import hotelhub.ui.ReceptionistMenu;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Scanner;
import java.util.function.Consumer;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        Clock clock = Clock.systemDefaultZone();
        try {
            Properties config = loadConfig();
            if (args.length == 1 && "--acceptance".equals(args[0])) {
                runAcceptanceScenarios(clock, config, System.out::println);
                return;
            }
            ConsoleIO io = new ConsoleIO(new Scanner(System.in, StandardCharsets.UTF_8),
                    new PrintWriter(System.out, true, StandardCharsets.UTF_8));
            HotelServices hotel = assemble(clock, config, io::print);
            ReportFormatter formatter = new ReportFormatter();
            new ConsoleApp(io,
                    new ReceptionistMenu(io, hotel.guests(), hotel.bookings(), hotel.rooms(), hotel.history()),
                    new HousekeepingMenu(io, hotel.housekeeping()),
                    new ManagerMenu(io, hotel.pricing(), hotel.policies(), hotel.payments(), hotel.reports(),
                            formatter, new TextReportExporter(formatter), hotel.audit()),
                    () -> runAcceptanceScenarios(clock, config, io::print)).run();
        } catch (IOException | RoomLoadException | IllegalArgumentException exception) {
            System.err.println("HotelHub could not start: " + exception.getMessage());
        }
    }

    private static void runAcceptanceScenarios(Clock clock, Properties config, Consumer<String> print) {
        AcceptanceScenarioRunner runner = new AcceptanceScenarioRunner(
                (scenarioClock, output) -> assemble(scenarioClock, config, output), clock.getZone());
        List<ScenarioResult> results = runner.runAll();
        int passed = 0;
        for (ScenarioResult result : results) {
            if (result.passed()) {
                passed++;
            }
            print.accept(result.id() + (result.passed() ? " PASS" : " FAIL")
                    + " | Expected: " + result.expected() + " | Actual: " + result.actual());
        }
        print.accept(passed + "/" + results.size() + " acceptance scenarios passed.");
    }

    private static Properties loadConfig() throws IOException {
        Properties config = new Properties();
        try (InputStream input = Main.class.getResourceAsStream("/hotelhub.properties")) {
            if (input == null) {
                throw new IOException("The hotelhub.properties resource could not be found.");
            }
            config.load(input);
        }
        return config;
    }

    private static HotelServices assemble(Clock clock, Properties config, Consumer<String> notifications) {
        RoomRepository rooms = new InMemoryRoomRepository();
        GuestRepository guests = new InMemoryGuestRepository();
        BookingRepository bookings = new InMemoryBookingRepository();
        AuditLog audit = new InMemoryAuditLog();
        HousekeepingService housekeeping = new HousekeepingService(new InMemoryHousekeepingTaskRepository(), rooms);

        RoomFileLoader loader = new RoomFileLoader(Map.of("SINGLE", new SingleRoomCreator(),
                "DOUBLE", new DoubleRoomCreator(), "SUITE", new SuiteRoomCreator()), rooms);
        loader.load(Main.class.getResourceAsStream("/rooms.txt"));

        Currency currency = Currency.getInstance("USD");
        PricingPolicy standard = new StandardPricingPolicy();
        Map<String, PricingPolicy> policies = Map.of("Standard", standard, "Ramadan Offer", new RamadanPricingPolicy());
        PricingService pricing = new PricingService(new BasePriceCalculator(), standard, currency);

        PayFastAdapter payFast = new PayFastAdapter(new PayFastClient(), config.getProperty("payment.payfast.merchantKey"));
        GlobalPayAdapter globalPay = new GlobalPayAdapter(new GlobalPayGateway(), config.getProperty("payment.globalpay.apiToken"));
        PaymentProvider provider = PaymentProvider.valueOf(config.getProperty("payment.provider", "PAYFAST")
                .strip().toUpperCase(Locale.ROOT));
        RefundPolicy dateBased = new DateBasedRefundPolicy();
        PaymentService payments = new PaymentService(Map.of(payFast.provider(), payFast, globalPay.provider(), globalPay),
                provider, Map.of(Membership.REGULAR, dateBased, Membership.SILVER, dateBased,
                        Membership.GOLD, new GoldRefundPolicy()), clock);

        BookingEventPublisher events = new BookingEventPublisher();
        HousekeepingListener tasks = new HousekeepingListener(housekeeping);
        events.subscribe(BookingEventType.CHECKED_OUT, tasks);
        events.subscribe(BookingEventType.CHECKOUT_UNDONE, tasks);
        AuditListener auditListener = new AuditListener(audit);
        EmailBookingListener email = new EmailBookingListener(notifications);
        SmsBookingListener sms = new SmsBookingListener(notifications);
        for (BookingEventType type : BookingEventType.values()) {
            events.subscribe(type, auditListener);
            events.subscribe(type, email);
            events.subscribe(type, sms);
        }

        BookingService bookingService = new BookingService(bookings, guests, rooms, pricing, payments, events,
                housekeeping, clock);
        return new HotelServices(rooms, new GuestService(guests), bookingService, pricing, payments, housekeeping,
                new CommandHistory(audit, clock), audit, new ReportService(bookings, rooms, currency), policies);
    }
}
