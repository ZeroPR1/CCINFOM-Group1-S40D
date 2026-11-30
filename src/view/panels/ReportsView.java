package view.panels;

import java.awt.BorderLayout;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import view.UiUtil;

/** Holds the four monthly reports, one per tab. */
public class ReportsView extends JPanel {
  private final ReportPanel formatSales = new ReportPanel("Monthly Format Sales Report",
      "Overall sales by media category (Music vs Movie) with a subtotal for each, for the chosen month.");
  private final ReportPanel staffPerformance = new ReportPanel("Monthly Staff Performance Report",
      "Each staff member's number of transactions processed and revenue generated in the chosen month.");
  private final ReportPanel customerPurchases = new ReportPanel("Monthly Customer Purchase Report",
      "Purchases made and total amount spent by each customer in the chosen month.");
  private final ReportPanel productPerformance = new ReportPanel("Monthly Product Performance Report",
      "Quantity sold for each product title in the chosen month.");

  public ReportsView() {
    super(new BorderLayout());
    JTabbedPane tabs = new JTabbedPane();
    tabs.addTab("Format Sales", formatSales);
    tabs.addTab("Staff Performance", staffPerformance);
    tabs.addTab("Customer Purchases", customerPurchases);
    tabs.addTab("Product Performance", productPerformance);

    JPanel header = new JPanel(new BorderLayout());
    header.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 16, 0, 16));
    header.add(UiUtil.heading("Reports"), BorderLayout.WEST);
    add(header, BorderLayout.NORTH);
    add(tabs, BorderLayout.CENTER);
  }

  public ReportPanel getFormatSales() { return formatSales; }
  public ReportPanel getStaffPerformance() { return staffPerformance; }
  public ReportPanel getCustomerPurchases() { return customerPurchases; }
  public ReportPanel getProductPerformance() { return productPerformance; }
}
