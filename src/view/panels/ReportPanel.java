package view.panels;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.io.FileOutputStream;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.ReportResult;
import view.UiUtil;

/** One report: pick a month and year, generate, view in a table, export to CSV. */
public class ReportPanel extends JPanel {
  private final String title;
  private final JComboBox<String> month = UiUtil.monthCombo();
  private final JSpinner year = UiUtil.yearSpinner();
  private final JButton generateBtn = new JButton("Generate Report");
  private final JButton exportBtn = new JButton("Export to CSV");
  private final DefaultTableModel model = new DefaultTableModel();
  private final JTable table = new JTable(model);
  private final JLabel summary = new JLabel(" ");
  private ReportResult last;

  public ReportPanel(String title, String description) {
    super(new BorderLayout(0, 8));
    this.title = title;
    setBorder(new EmptyBorder(12, 16, 12, 16));

    JPanel north = new JPanel(new BorderLayout());
    north.add(new JLabel(description), BorderLayout.NORTH);

    JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
    controls.add(new JLabel("Month:"));
    controls.add(month);
    controls.add(new JLabel("Year:"));
    controls.add(year);
    controls.add(generateBtn);
    controls.add(exportBtn);
    north.add(controls, BorderLayout.CENTER);

    table.setRowHeight(24);
    table.setEnabled(false);
    table.setDefaultRenderer(Object.class, new ReportCellRenderer());
    exportBtn.addActionListener(e -> exportCsv());

    add(north, BorderLayout.NORTH);
    add(new JScrollPane(table), BorderLayout.CENTER);
    add(summary, BorderLayout.SOUTH);
  }

  public JButton getGenerateBtn() { return generateBtn; }
  public int getMonth() { return month.getSelectedIndex() + 1; }
  public int getYear() { return (Integer) year.getValue(); }

  public void showResult(ReportResult result) {
    last = result;
    model.setDataVector(result.rows().toArray(new Object[0][]), result.columns());
    summary.setText(result.rows().isEmpty()
        ? "No transactions found for " + month.getSelectedItem() + " " + getYear() + "."
        : "Report for " + month.getSelectedItem() + " " + getYear() + ".");
  }

  public void showError(String message) {
    JOptionPane.showMessageDialog(this, message, "Cannot generate report", JOptionPane.ERROR_MESSAGE);
  }

  private void exportCsv() {
    if (last == null || last.rows().isEmpty()) {
      JOptionPane.showMessageDialog(this, "Generate a report with at least one row first.");
      return;
    }

    JFileChooser chooser = new JFileChooser();
    chooser.setSelectedFile(new File(title.replace(' ', '_') + "_" + getYear() + "-"
                                     + String.format("%02d", getMonth()) + ".csv"));

    if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
      return;
    }

    try (Writer w = new OutputStreamWriter(new FileOutputStream(chooser.getSelectedFile()), StandardCharsets.UTF_8)) {
      w.write('\uFEFF'); // lets Excel detect UTF-8
      w.write(csvLine(last.columns()));

      for (Object[] row : last.rows()) {
        w.write(csvLine(row));
      }

      summary.setText("Saved " + chooser.getSelectedFile().getName());
    } catch (IOException ex) {
      showError("Could not save the file: " + ex.getMessage());
    }
  }

  private static String csvLine(Object[] cells) {
    StringBuilder sb = new StringBuilder();

    for (int i = 0; i < cells.length; i++) {
      String v = String.valueOf(cells[i]).replace("\"", "\"\"");
      sb.append(i > 0 ? "," : "").append('"').append(v).append('"');
    }

    return sb.append("\r\n").toString();
  }

  /** Right-aligns numbers and bolds subtotal / total rows. */
  private static final class ReportCellRenderer extends DefaultTableCellRenderer {
    @Override
    public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean focus, int row, int col) {
      Component c = super.getTableCellRendererComponent(t, value, sel, focus, row, col);
      String text = value == null ? "" : value.toString();
      setHorizontalAlignment(text.matches("-?[\\d,]+(\\.\\d+)?") ? SwingConstants.RIGHT : SwingConstants.LEFT);

      String first = String.valueOf(t.getValueAt(row, 0));
      boolean total = first.startsWith("TOTAL") || first.startsWith("Subtotal");
      c.setFont(c.getFont().deriveFont(total ? Font.BOLD : Font.PLAIN));
      return c;
    }
  }
}
