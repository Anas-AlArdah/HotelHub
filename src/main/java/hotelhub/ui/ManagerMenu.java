package hotelhub.ui;

import hotelhub.audit.AuditEntry;
import hotelhub.audit.AuditLog;
import hotelhub.payment.PaymentProvider;
import hotelhub.payment.PaymentService;
import hotelhub.pricing.PricingPolicy;
import hotelhub.pricing.PricingService;
import hotelhub.report.MonthlyReport;
import hotelhub.report.ReportFormatter;
import hotelhub.report.ReportService;
import hotelhub.report.TextReportExporter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public final class ManagerMenu {
    private final ConsoleIO io;
    private final PricingService pricing;
    private final Map<String, PricingPolicy> policies;
    private final PaymentService payments;
    private final ReportService reports;
    private final ReportFormatter formatter;
    private final TextReportExporter exporter;
    private final AuditLog audit;

    public ManagerMenu(ConsoleIO io, PricingService pricing, Map<String, PricingPolicy> policies,
            PaymentService payments, ReportService reports, ReportFormatter formatter,
            TextReportExporter exporter, AuditLog audit) {
        this.io = io;
        this.pricing = pricing;
        this.policies = Map.copyOf(policies);
        this.payments = payments;
        this.reports = reports;
        this.formatter = formatter;
        this.exporter = exporter;
        this.audit = audit;
    }

    public void run() {
        while (true) {
            io.print("""

                    Manager
                    1. Change pricing policy
                    2. Change payment provider
                    3. Show monthly report
                    4. Export monthly report
                    5. Show audit log
                    0. Back""");
            try {
                switch (io.read("Choice: ")) {
                    case "1" -> changePricingPolicy();
                    case "2" -> changePaymentProvider();
                    case "3" -> showReport();
                    case "4" -> exportReport();
                    case "5" -> showAudit();
                    case "0" -> { return; }
                    default -> io.print("Choose a menu number.");
                }
            } catch (IllegalArgumentException | SecurityException | IOException exception) {
                io.print("Error: " + exception.getMessage());
            }
        }
    }

    private void changePricingPolicy() {
        List<String> choices = policies.keySet().stream().sorted().toList();
        String policy = io.choose(choices, Function.identity(), "pricing policy");
        pricing.usePolicy(policies.get(policy));
        io.print("Pricing policy set to " + policy + ".");
    }

    private void changePaymentProvider() {
        PaymentProvider provider = io.choose(List.of(PaymentProvider.values()), PaymentProvider::name, "payment provider");
        payments.useProvider(provider);
        io.print("Payment provider set to " + provider + ".");
    }

    private void showReport() {
        io.print(formatter.format(readReport()).stripTrailing());
    }

    private void exportReport() throws IOException {
        MonthlyReport report = readReport();
        String filename = io.read("Output path (Enter for hotelhub-" + report.month() + ".txt): ");
        Path target = Path.of(filename.isEmpty() ? "hotelhub-" + report.month() + ".txt" : filename);
        exporter.export(report, target);
        io.print("Report written to " + target.toAbsolutePath().normalize() + ".");
    }

    private void showAudit() {
        List<AuditEntry> entries = audit.entries();
        if (entries.isEmpty()) {
            io.print("The audit log is empty.");
        }
        for (AuditEntry entry : entries) {
            String booking = entry.bookingId().map(id -> " | Booking " + id).orElse("");
            io.print(entry.at() + " | " + entry.action() + booking + " | " + entry.detail());
        }
    }

    private MonthlyReport readReport() {
        return reports.monthly(io.month("Month (YYYY-MM): "));
    }
}
