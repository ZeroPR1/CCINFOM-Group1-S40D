package view.panels;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import view.UiUtil;

/**
 * Common layout of every record-management screen: a form, Add/Update/Delete buttons,
 * search by ID, a filter bar, and a table of records. Subclasses supply the fields.
 */
public abstract class RecordPanel extends JPanel {
  protected final DefaultTableModel tableModel;
  protected final JTable table;

  private final JPanel formPanel = new JPanel(new GridBagLayout());
  private final JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
  private int fieldCount = 0;
  private int filterCount = 0;
  private boolean loading = false;

  private final JButton addBtn = new JButton("Add");
  private final JButton updateBtn = new JButton("Update");
  private final JButton deleteBtn = new JButton("Delete");
  private final JButton clearBtn = new JButton("Clear Form");
  private final JTextField searchField = new JTextField(10);
  private final JButton viewByIdBtn = new JButton("View by ID");
  private final JButton showAllBtn = new JButton("Show All");
  private final JButton applyFilterBtn = new JButton("Apply Filter");
  private final JButton resetFilterBtn = new JButton("Reset Filter");
  private final JLabel statusLabel = new JLabel(" ");

  protected RecordPanel(String title, String idLabel, String[] columns) {
    super(new BorderLayout(0, 8));
    setBorder(new EmptyBorder(12, 16, 12, 16));

    tableModel = new DefaultTableModel(columns, 0) {
      @Override
      public boolean isCellEditable(int row, int column) {
        return false;
      }
    };
    table = new JTable(tableModel);
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    table.setRowHeight(24);
    table.setAutoCreateRowSorter(true);
    table.getTableHeader().setReorderingAllowed(false);
    table.getSelectionModel().addListSelectionListener(e -> {
      int viewRow = table.getSelectedRow();

      if (!e.getValueIsAdjusting() && !loading && viewRow >= 0) {
        fillForm(table.convertRowIndexToModel(viewRow));
      }
    });

    formPanel.setBorder(BorderFactory.createTitledBorder("Record details"));

    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
    buttons.add(addBtn);
    buttons.add(updateBtn);
    buttons.add(deleteBtn);
    buttons.add(clearBtn);

    JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
    search.add(new JLabel("Search by " + idLabel + ":"));
    search.add(searchField);
    search.add(viewByIdBtn);
    search.add(showAllBtn);

    filterBar.setBorder(BorderFactory.createTitledBorder("Filter"));
    filterBar.add(applyFilterBtn);
    filterBar.add(resetFilterBtn);

    JPanel north = new JPanel();
    north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));
    north.add(left(UiUtil.heading(title)));
    north.add(left(formPanel));
    north.add(left(buttons));
    north.add(left(search));
    north.add(left(filterBar));

    add(north, BorderLayout.NORTH);
    add(new JScrollPane(table), BorderLayout.CENTER);
    add(statusLabel, BorderLayout.SOUTH);
  }

  private static JComponent left(JComponent c) {
    c.setAlignmentX(LEFT_ALIGNMENT);
    return c;
  }

  /* ---------- building blocks for subclasses ---------- */

  /** Adds a labelled input to the form, two fields per row. */
  protected void addField(String label, JComponent input) {
    GridBagConstraints lc = new GridBagConstraints();
    lc.gridx = (fieldCount % 2) * 2;
    lc.gridy = fieldCount / 2;
    lc.anchor = GridBagConstraints.WEST;
    lc.insets = new Insets(3, 8, 3, 6);
    formPanel.add(new JLabel(label), lc);

    GridBagConstraints ic = new GridBagConstraints();
    ic.gridx = lc.gridx + 1;
    ic.gridy = lc.gridy;
    ic.weightx = 1;
    ic.fill = GridBagConstraints.HORIZONTAL;
    ic.insets = new Insets(3, 0, 3, 12);
    formPanel.add(input, ic);
    fieldCount++;
  }

  /** Adds a label or control to the filter bar (before the Apply/Reset buttons). */
  protected void addFilter(JComponent c) {
    filterBar.add(c, filterCount++);
  }

  protected String cell(int modelRow, int col) {
    Object v = tableModel.getValueAt(modelRow, col);
    return v == null ? "" : String.valueOf(v);
  }

  /** Copies the table row (model index) into the form fields. */
  protected abstract void fillForm(int modelRow);

  /** Empties the form and unselects the table. */
  public abstract void clearForm();

  /* ---------- used by controllers ---------- */

  public JButton getAddBtn() { return addBtn; }
  public JButton getUpdateBtn() { return updateBtn; }
  public JButton getDeleteBtn() { return deleteBtn; }
  public JButton getClearBtn() { return clearBtn; }
  public JButton getViewByIdBtn() { return viewByIdBtn; }
  public JButton getShowAllBtn() { return showAllBtn; }
  public JButton getApplyFilterBtn() { return applyFilterBtn; }
  public JButton getResetFilterBtn() { return resetFilterBtn; }
  public String getSearchText() { return searchField.getText(); }

  /** Subclasses override to put filter controls back to "All". */
  public void resetFilters() {
    searchField.setText("");
  }

  public void setRows(List<Object[]> rows) {
    loading = true;

    try {
      tableModel.setRowCount(0);

      for (Object[] r : rows) {
        tableModel.addRow(r);
      }
    } finally {
      loading = false;
    }

    setStatus(rows.size() + " record(s) shown.");
  }

  /** After a "view by ID" returns one row, select it so the form fills in. */
  public void selectIfSingle() {
    if (tableModel.getRowCount() == 1) {
      table.setRowSelectionInterval(0, 0);
    }
  }

  public void setStatus(String text) {
    statusLabel.setText(text);
  }

  public void showError(String message) {
    JOptionPane.showMessageDialog(this, message, "Cannot complete action", JOptionPane.ERROR_MESSAGE);
  }

  public boolean confirm(String message) {
    return JOptionPane.showConfirmDialog(this, message, "Please confirm",
                                         JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
  }
}
