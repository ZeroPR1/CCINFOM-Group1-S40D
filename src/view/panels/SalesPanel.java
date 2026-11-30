package view.panels;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import model.Customer;
import model.Product;
import model.Sale;
import model.SaleRow;
import model.Staff;
import view.UiUtil;

/** Sales record management: transaction, customer, staff, product, quantity, date, discount. */
public class SalesPanel extends RecordPanel {
  /** An item in a drop-down: the value it stands for and the text shown. */
  public record Choice<T>(T value, String label) {
    @Override
    public String toString() {
      return label;
    }
  }

  private final JTextField id = new JTextField(8);
  private final JComboBox<Choice<Customer>> customer = new JComboBox<>();
  private final JComboBox<Choice<Staff>> staff = new JComboBox<>();
  private final JComboBox<Choice<Product>> product = new JComboBox<>();
  private final JTextField quantity = new JTextField(6);
  private final JTextField purchaseDate = new JTextField(10);
  private final JTextField discount = new JTextField(6);
  private final JLabel estimate = new JLabel("-");

  private final JTextField filterDate = new JTextField(10);
  private int currentStaffId = 0;

  public SalesPanel() {
    super("Sales Transactions", "transaction ID",
          new String[]{"ID", "Date", "Customer #", "Customer", "Staff ID", "Staff", "Product Code",
                       "Title", "Qty", "Unit Price", "Discount %", "Total"});

    id.setEditable(false);
    addField("Transaction ID (auto)", id);
    addField("Customer", customer);
    addField("Processed by (staff)", staff);
    addField("Product", product);
    addField("Quantity", quantity);
    addField("Purchase date (yyyy-MM-dd)", purchaseDate);
    addField("Discount (%)", discount);
    addField("Total after discount (PHP)", estimate);

    Runnable refresh = this::updateEstimate;
    product.addActionListener(e -> refresh.run());
    quantity.getDocument().addDocumentListener(new Changed(refresh));
    discount.getDocument().addDocumentListener(new Changed(refresh));

    addFilter(new JLabel("Transactions on (yyyy-MM-dd):"));
    addFilter(filterDate);
    filterDate.setText(LocalDate.now().toString());
    clearForm();
  }

  /** Refills the drop-downs from the latest records, keeping the current choices where possible. */
  public void setLookups(List<Customer> customers, List<Staff> activeStaff, List<Product> products) {
    Integer keepCustomer = customer.getSelectedItem() == null ? null : selectedCustomer().number();
    Integer keepStaff = staff.getSelectedItem() == null ? null : selectedStaff().id();
    String keepProduct = product.getSelectedItem() == null ? null : selectedProduct().code();

    DefaultComboBoxModel<Choice<Customer>> cm = new DefaultComboBoxModel<>();
    customers.forEach(c -> cm.addElement(new Choice<>(c, c.number() + " - " + c.fullName())));
    customer.setModel(cm);

    DefaultComboBoxModel<Choice<Staff>> sm = new DefaultComboBoxModel<>();
    activeStaff.forEach(s -> sm.addElement(new Choice<>(s, s.id() + " - " + s.fullName() + " (" + s.role() + ")")));
    staff.setModel(sm);

    DefaultComboBoxModel<Choice<Product>> pm = new DefaultComboBoxModel<>();
    products.forEach(p -> pm.addElement(new Choice<>(p, p.code() + " - " + p.title() + " [" + p.format()
                                                         + "] stock " + p.stock())));
    product.setModel(pm);

    if (keepCustomer != null) selectCustomer(keepCustomer);
    if (keepStaff != null) selectStaff(keepStaff); else selectStaff(currentStaffId);
    if (keepProduct != null) selectProduct(keepProduct);
    updateEstimate();
  }

  public void setCurrentStaff(int staffId) {
    currentStaffId = staffId;
    selectStaff(staffId);
  }

  /** Reads and validates the form; throws IllegalArgumentException with a user-friendly message. */
  public Sale readForm(boolean forUpdate) {
    int tid = forUpdate ? UiUtil.parseId(id.getText(), "Transaction ID") : 0;

    if (customer.getSelectedItem() == null) throw new IllegalArgumentException("Add a customer first.");
    if (staff.getSelectedItem() == null) throw new IllegalArgumentException("There is no active staff member to process the sale.");
    if (product.getSelectedItem() == null) throw new IllegalArgumentException("Add a product first.");

    return new Sale(tid, selectedCustomer().number(), selectedStaff().id(), selectedProduct().code(),
                    UiUtil.parseInt(quantity.getText(), "Quantity", 1, 10000),
                    UiUtil.parseDate(purchaseDate.getText(), "Purchase date"),
                    UiUtil.parseDecimal(discount.getText(), "Discount", 0, 100),
                    selectedProduct().price()); // the DAO replaces this with the price on record
  }

  public String getIdText() { return id.getText(); }
  public String getFilterDate() { return filterDate.getText(); }

  public void showSales(List<SaleRow> sales) {
    List<Object[]> rows = new ArrayList<>();

    for (SaleRow r : sales) {
      Sale s = r.sale();
      rows.add(new Object[]{s.id(), s.purchaseDate(), s.customerNumber(), r.customerName(), s.staffId(),
                            r.staffName(), s.productCode(), r.productTitle(), s.quantity(),
                            s.unitPrice().toPlainString(), s.discount().toPlainString(),
                            s.total().toPlainString()});
    }

    setRows(rows);
  }

  /* ---------- selection helpers ---------- */

  @SuppressWarnings("unchecked")
  private Customer selectedCustomer() { return ((Choice<Customer>) customer.getSelectedItem()).value(); }
  @SuppressWarnings("unchecked")
  private Staff selectedStaff() { return ((Choice<Staff>) staff.getSelectedItem()).value(); }
  @SuppressWarnings("unchecked")
  private Product selectedProduct() { return ((Choice<Product>) product.getSelectedItem()).value(); }

  private void selectCustomer(int number) {
    for (int i = 0; i < customer.getItemCount(); i++) {
      if (customer.getItemAt(i).value().number() == number) { customer.setSelectedIndex(i); return; }
    }
  }

  private void selectStaff(int staffId) {
    for (int i = 0; i < staff.getItemCount(); i++) {
      if (staff.getItemAt(i).value().id() == staffId) { staff.setSelectedIndex(i); return; }
    }
  }

  private void selectProduct(String code) {
    for (int i = 0; i < product.getItemCount(); i++) {
      if (product.getItemAt(i).value().code().equals(code)) { product.setSelectedIndex(i); return; }
    }
  }

  private void updateEstimate() {
    try {
      if (product.getSelectedItem() == null) throw new IllegalArgumentException();

      Sale s = new Sale(0, 0, 0, "", UiUtil.parseInt(quantity.getText(), "q", 1, 10000),
                        LocalDate.now(), UiUtil.parseDecimal(discount.getText(), "d", 0, 100),
                        selectedProduct().price());
      estimate.setText(s.total().toPlainString());
    } catch (IllegalArgumentException e) {
      estimate.setText("-");
    }
  }

  @Override
  protected void fillForm(int r) {
    id.setText(cell(r, 0));
    purchaseDate.setText(cell(r, 1));
    selectCustomer(Integer.parseInt(cell(r, 2)));
    selectStaff(Integer.parseInt(cell(r, 4)));
    selectProduct(cell(r, 6));
    quantity.setText(cell(r, 8));
    discount.setText(cell(r, 10));
    updateEstimate();
  }

  @Override
  public void clearForm() {
    id.setText("");
    quantity.setText("1");
    purchaseDate.setText(LocalDate.now().toString());
    discount.setText("0");
    if (staff.getItemCount() > 0) selectStaff(currentStaffId);
    table.clearSelection();
    updateEstimate();
  }

  @Override
  public void resetFilters() {
    super.resetFilters();
    filterDate.setText(LocalDate.now().toString());
  }

  /** Runs a callback whenever a text field changes. */
  private static final class Changed implements DocumentListener {
    private final Runnable action;

    Changed(Runnable action) { this.action = action; }

    @Override public void insertUpdate(DocumentEvent e) { action.run(); }
    @Override public void removeUpdate(DocumentEvent e) { action.run(); }
    @Override public void changedUpdate(DocumentEvent e) { action.run(); }
  }
}
