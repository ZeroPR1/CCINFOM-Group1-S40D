package view;

import java.awt.Color;
import java.awt.Font;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.Locale;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

/** Colours, input parsing and small widgets used by every screen. */
public final class UiUtil {
  public static final Color SIDEBAR = new Color(33, 37, 54);
  public static final Color SIDEBAR_HOVER = new Color(52, 58, 84);
  public static final Color ACCENT = new Color(98, 91, 224);
  public static final Color CARD = new Color(245, 246, 252);

  private UiUtil() {}

  public static JLabel heading(String text) {
    JLabel l = new JLabel(text);
    l.setFont(l.getFont().deriveFont(Font.BOLD, 20f));
    return l;
  }

  /* ---------- input parsing: every method throws IllegalArgumentException with a clear message ---------- */

  public static String required(String value, String label, int maxLength) {
    String v = value == null ? "" : value.trim();

    if (v.isEmpty()) {
      throw new IllegalArgumentException(label + " is required.");
    }

    if (v.length() > maxLength) {
      throw new IllegalArgumentException(label + " must be at most " + maxLength + " characters.");
    }

    return v;
  }

  public static String email(String value) {
    String v = required(value, "Email", 120);

    if (!v.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
      throw new IllegalArgumentException("Email is not a valid address.");
    }

    return v;
  }

  public static int parseInt(String value, String label, int min, int max) {
    try {
      int n = Integer.parseInt(required(value, label, 12));

      if (n < min || n > max) {
        throw new IllegalArgumentException(label + " must be between " + min + " and " + max + ".");
      }

      return n;
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException(label + " must be a whole number.");
    }
  }

  public static BigDecimal parseDecimal(String value, String label, double min, double max) {
    try {
      BigDecimal d = new BigDecimal(required(value, label, 14)).setScale(2, RoundingMode.HALF_UP);

      if (d.doubleValue() < min || d.doubleValue() > max) {
        throw new IllegalArgumentException(label + " must be between " + min + " and " + max + ".");
      }

      return d;
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException(label + " must be a number.");
    }
  }

  public static LocalDate parseDate(String value, String label) {
    try {
      return LocalDate.parse(required(value, label, 10));
    } catch (DateTimeParseException e) {
      throw new IllegalArgumentException(label + " must be a valid date in yyyy-MM-dd format (e.g. 2026-11-18).");
    }
  }

  /** Whole-number id from a form field; fails with a hint when nothing is selected. */
  public static int parseId(String value, String label) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("Select a record in the table (or use View by ID) first.");
    }

    return parseInt(value, label, 1, Integer.MAX_VALUE);
  }

  /* ---------- widgets ---------- */

  public static JComboBox<String> monthCombo() {
    JComboBox<String> box = new JComboBox<>();

    for (Month m : Month.values()) {
      box.addItem(m.getDisplayName(TextStyle.FULL, Locale.ENGLISH));
    }

    box.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
    return box;
  }

  public static JSpinner yearSpinner() {
    JSpinner spinner = new JSpinner(new SpinnerNumberModel(LocalDate.now().getYear(), 1990, 2100, 1));
    spinner.setEditor(new JSpinner.NumberEditor(spinner, "#"));
    return spinner;
  }

  public static String[] withAll(String[] values) {
    String[] out = new String[values.length + 1];
    out[0] = "All";
    System.arraycopy(values, 0, out, 1, values.length);
    return out;
  }
}
