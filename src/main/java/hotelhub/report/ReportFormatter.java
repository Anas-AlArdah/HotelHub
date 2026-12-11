package hotelhub.report;

import java.math.RoundingMode;

public final class ReportFormatter {
    public String format(MonthlyReport report) {
        String percent = report.occupancyRate().movePointRight(2).setScale(2, RoundingMode.HALF_UP).toPlainString();
        String newline = System.lineSeparator();
        return String.join(newline,
                "Monthly report for " + report.month(),
                "Booked room-nights: " + report.bookedRoomNights(),
                "Capacity room-nights: " + report.capacityRoomNights(),
                "Occupancy: " + percent + "%",
                "Revenue: " + report.revenue()) + newline;
    }
}
