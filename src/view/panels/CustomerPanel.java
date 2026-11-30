package view.panels;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import model.Customer;
import view.UiUtil;

/** Customer record management: number, last name, first name, email, registration date. */
public class CustomerPanel extends RecordPanel {
  private final JTextField number = new JTextField(8);
  private final JTextField lastName = new JTextField(16);
  private final JTextField firstName = new JTextField(16);
  private final JTextField email = new JTextField(22);
  private final JTextField registered = new JTextField(10);

  private final JComboBox<String> filterMonth = UiUtil.monthCombo();
  private final JSpinner filterYear = UiUtil.yearSpinner();

  public CustomerPanel() {
    super("Customer Records", "customer number",
          new String[]{"Customer #", "Last Name", "First Name", "Email", "Registered"});

    number.setEditable(false);
    addField("Customer number (auto)", number);
    addField("Last name", lastName);
    addField("First name", firstName);
    addField("Email", email);
    addField("Registration date (yyyy-MM-dd)", registered);

    addFilter(new JLabel("Registered in:"));
    addFilter(filterMonth);
    addFilter(filterYear);
    clearForm();
  }

  /** @param forUpdate true when the customer number must be present */
  public Customer readForm(boolean forUpdate) {
    int id = forUpdate ? UiUtil.parseId(number.getText(), "Customer number") : 0;

    return new Customer(id, UiUtil.required(lastName.getText(), "Last name", 60),
                        UiUtil.required(firstName.getText(), "First name", 60),
                        UiUtil.email(email.getText()),
                        UiUtil.parseDate(registered.getText(), "Registration date"));
  }

  public String getNumberText() { return number.getText(); }
  public int getFilterMonth() { return filterMonth.getSelectedIndex() + 1; }
  public int getFilterYear() { return (Integer) filterYear.getValue(); }

  public void showCustomers(List<Customer> customers) {
    List<Object[]> rows = new ArrayList<>();

    for (Customer c : customers) {
      rows.add(new Object[]{c.number(), c.lastName(), c.firstName(), c.email(), c.registrationDate()});
    }

    setRows(rows);
  }

  @Override
  protected void fillForm(int r) {
    number.setText(cell(r, 0));
    lastName.setText(cell(r, 1));
    firstName.setText(cell(r, 2));
    email.setText(cell(r, 3));
    registered.setText(cell(r, 4));
  }

  @Override
  public void clearForm() {
    number.setText("");
    lastName.setText("");
    firstName.setText("");
    email.setText("");
    registered.setText(LocalDate.now().toString());
    table.clearSelection();
  }
}
