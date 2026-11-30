package view;

import controller.CustomerCtrl;
import controller.ProductCtrl;
import controller.ReportCtrl;
import controller.SaleCtrl;
import controller.StaffCtrl;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Image;
import java.io.File;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import model.Customer;
import model.CustomerDAO;
import model.ProductDAO;
import model.ReportDAO;
import model.SaleDAO;
import model.Staff;
import model.StaffDAO;
import view.panels.CustomerPanel;
import view.panels.DashboardPanel;
import view.panels.ProductPanel;
import view.panels.ReportsView;
import view.panels.SalesPanel;
import view.panels.StaffPanel;

/** Main window: a menu on the left and the selected screen on the right. */
public class MainFrame extends JFrame {
  /** Which roles may open which screen. Edit this table to change permissions. */
  private static final Map<String, Set<String>> ACCESS = new LinkedHashMap<>();

  static {
    ACCESS.put("Dashboard", Set.of("Manager", "Cashier", "Stock Clerk"));
    ACCESS.put("Products", Set.of("Manager", "Stock Clerk"));
    ACCESS.put("Customers", Set.of("Manager", "Cashier"));
    ACCESS.put("Sales", Set.of("Manager", "Cashier"));
    ACCESS.put("Staff", Set.of("Manager"));
    ACCESS.put("Reports", Set.of("Manager"));
  }

  private final CardLayout cards = new CardLayout();
  private final JPanel content = new JPanel(cards);
  private final Map<String, Runnable> onShow = new HashMap<>();
  private final Map<String, JButton> menu = new LinkedHashMap<>();

  public MainFrame(Staff user, Runnable onLogout) {
    super("Music & Movie Media Store Manager");
    setDefaultCloseOperation(EXIT_ON_CLOSE);
    setSize(1150, 760);
    setLocationRelativeTo(null);

    ReportDAO reportDao = new ReportDAO();

    DashboardPanel dashboard = new DashboardPanel();
    dashboard.setWelcome("Welcome, " + user.firstName() + "!");
    dashboard.setNote("Logged in as " + user.fullName() + " (" + user.role() + ")");
    add("Dashboard", dashboard, () -> {
      try {
        dashboard.setStats(reportDao.dashboardStats());
      } catch (Exception e) {
        showError(e.getMessage());
      }
    });

    ProductPanel productPanel = new ProductPanel();
    ProductCtrl productCtrl = new ProductCtrl(productPanel, new ProductDAO());
    add("Products", productPanel, () -> load(productCtrl::refresh));

    CustomerPanel customerPanel = new CustomerPanel();
    CustomerCtrl customerCtrl = new CustomerCtrl(customerPanel, new CustomerDAO());
    add("Customers", customerPanel, () -> load(customerCtrl::refresh));

    StaffPanel staffPanel = new StaffPanel();
    StaffCtrl staffCtrl = new StaffCtrl(staffPanel, new StaffDAO(), user);
    add("Staff", staffPanel, () -> load(staffCtrl::refresh));

    SalesPanel salesPanel = new SalesPanel();
    SaleCtrl saleCtrl = new SaleCtrl(salesPanel, new SaleDAO(), new CustomerDAO(), new StaffDAO(),
                                     new ProductDAO(), user);
    add("Sales", salesPanel, () -> load(saleCtrl::refresh));

    ReportsView reports = new ReportsView();
    new ReportCtrl(reports, reportDao);
    add("Reports", reports, () -> { });

    JPanel sidebar = new JPanel();
    sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
    sidebar.setBackground(UiUtil.SIDEBAR);
    sidebar.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
    sidebar.setPreferredSize(new Dimension(220, 0));

    File logoFile = new File("images/logo.png");
    if (logoFile.exists()) {
      ImageIcon raw = new ImageIcon(logoFile.getAbsolutePath());
      int targetW = 190;
      int targetH = (raw.getIconHeight() * targetW) / Math.max(1, raw.getIconWidth());
      if (targetH > 140) {
        targetH = 140;
        targetW = (raw.getIconWidth() * targetH) / Math.max(1, raw.getIconHeight());
      }
      Image scaled = raw.getImage().getScaledInstance(targetW, targetH, Image.SCALE_SMOOTH);
      JLabel logoLabel = new JLabel(new ImageIcon(scaled));
      logoLabel.setAlignmentX(LEFT_ALIGNMENT);
      sidebar.add(logoLabel);
      sidebar.add(Box.createVerticalStrut(12));
    }

    JLabel brand = new JLabel("Media Store");
    brand.setForeground(Color.WHITE);
    brand.setFont(brand.getFont().deriveFont(java.awt.Font.BOLD, 18f));
    sidebar.add(brand);
    sidebar.add(Box.createVerticalStrut(16));

    for (String name : ACCESS.keySet()) {
      if (!ACCESS.get(name).contains(user.role())) {
        continue;
      }

      JButton b = new JButton(name);
      b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
      b.setAlignmentX(LEFT_ALIGNMENT);
      b.setForeground(Color.WHITE);
      b.setBackground(UiUtil.SIDEBAR);
      b.setOpaque(true);
      b.setBorderPainted(false);
      b.setFocusPainted(false);
      b.addActionListener(e -> show(name));
      menu.put(name, b);
      sidebar.add(b);
      sidebar.add(Box.createVerticalStrut(4));
    }

    sidebar.add(Box.createVerticalGlue());
    JButton logout = new JButton("Log out");
    logout.setAlignmentX(LEFT_ALIGNMENT);
    logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
    logout.addActionListener(e -> {
      dispose();
      onLogout.run();
    });
    sidebar.add(logout);

    add(sidebar, BorderLayout.WEST);
    add(content, BorderLayout.CENTER);
    show("Dashboard");
  }

  private void add(String name, JPanel panel, Runnable refresh) {
    content.add(panel, name);
    onShow.put(name, refresh);
  }

  private void show(String name) {
    menu.forEach((n, b) -> b.setBackground(n.equals(name) ? UiUtil.ACCENT : UiUtil.SIDEBAR));
    cards.show(content, name);
    onShow.get(name).run();
  }

  private interface Loader {
    void run() throws Exception;
  }

  private void load(Loader loader) {
    try {
      loader.run();
    } catch (Exception e) {
      showError(e.getMessage());
    }
  }

  private void showError(String message) {
    JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
  }
}
