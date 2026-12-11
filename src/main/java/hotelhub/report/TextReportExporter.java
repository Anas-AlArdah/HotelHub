package hotelhub.report;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class TextReportExporter {
    private final ReportFormatter formatter;

    public TextReportExporter(ReportFormatter formatter) {
        this.formatter = formatter;
    }

    public void export(MonthlyReport report, Path target) throws IOException {
        Files.writeString(target, formatter.format(report), StandardCharsets.UTF_8);
    }
}
