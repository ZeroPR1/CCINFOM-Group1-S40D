package view.panels;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import model.Const;
import model.Staff;
import view.UiUtil;

/** Staff record management: ID, name, role, date hired, activity status. */
public class StaffPanel extends RecordPanel {
  private final JTextField id = new JTextField(8);
  private final JTextField lastName = new JTextField(16);
  private final JTextField firstName = new JTextField(16);
  private final JComboBox<String> role = new JComboBox<>(Const.ROLES);
  private final JTextField dateHired = new JTextField(10);
  private final JComboBox<String> status = new JComboBox<>(Const.STATUSES);

  private final JComboBox<String> filterStatus = new JComboBox<>(UiUtil.withAll(Const.STATUSES));
  private final JComboBox<String> filterRole = new JComboBox<>(UiUtil.withAll(Const.ROLES));

  public StaffPanel() {
    super("Staff Records", "staff ID",
          new String[]{"Staff ID", "Last Name", "First Name", "Role", "Date Hired", "Status"});

    id.setEditable(false);
    addField("Staff ID (auto)", id);
    addField("Last name", lastName);
    addField("First name", firstName);
    addField("Role", role);
    addField("Date hired (yyyy-MM-dd)", dateHired);
    addField("Activity status", status);

    addFilter(new JLabel("Status:"));
    addFilter(filterStatus);
    addFilter(new JLabel("Role:"));
    addFilter(filterRole);
    clearForm();
  }

  public Staff readForm(boolean forUpdate) {
    int staffId = forUpdate ? UiUtil.parseId(id.getText(), "Staff ID") : 0;

    return new Staff(staffId, UiUtil.required(lastName.getText(), "Last name", 60),
                     UiUtil.required(firstName.getText(), "First name", 60),
                     (String) role.getSelectedItem(),
                     UiUtil.parseDate(dateHired.getText(), "Date hired"),
                     (String) status.getSelectedItem());
  }

  public String getIdText() { return id.getText(); }
  public String getFilterStatus() { return (String) filterStatus.getSelectedItem(); }
  public String getFilterRole() { return (String) filterRole.getSelectedItem(); }

  public void showStaff(List<Staff> staff) {
    List<Object[]> rows = new ArrayList<>();

    for (Staff s : staff) {
      rows.add(new Object[]{s.id(), s.lastName(), s.firstName(), s.role(), s.dateHired(), s.status()});
    }

    setRows(rows);
  }

  @Override
  protected void fillForm(int r) {
    id.setText(cell(r, 0));
    lastName.setText(cell(r, 1));
    firstName.setText(cell(r, 2));
    role.setSelectedItem(cell(r, 3));
    dateHired.setText(cell(r, 4));
    status.setSelectedItem(cell(r, 5));
  }

  @Override
  public void clearForm() {
    id.setText("");
    lastName.setText("");
    firstName.setText("");
    role.setSelectedIndex(0);
    dateHired.setText(LocalDate.now().toString());
    status.setSelectedIndex(0);
    table.clearSelection();
  }

  @Override
  public void resetFilters() {
    super.resetFilters();
    filterStatus.setSelectedIndex(0);
    filterRole.setSelectedIndex(0);
  }
}
