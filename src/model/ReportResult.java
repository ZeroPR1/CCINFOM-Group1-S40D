package model;

import java.util.List;

/** Column headings plus already-formatted rows of a generated report. */
public record ReportResult(String[] columns, List<Object[]> rows) {
}
