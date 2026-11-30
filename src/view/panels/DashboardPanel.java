package view.panels;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.io.File;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import view.UiUtil;

/** Welcome screen with live store numbers. */
public class DashboardPanel extends JPanel {
  private final JLabel welcome = UiUtil.heading("Welcome");
  private final JPanel cards = new JPanel(new GridLayout(2, 4, 12, 12));
  private final JLabel note = new JLabel(" ");

  public DashboardPanel() {
    super(new BorderLayout(0, 16));
    setBorder(new EmptyBorder(16, 20, 16, 20));

    JPanel top = new JPanel(new GridLayout(2, 1));
    top.add(welcome);
    top.add(note);

    add(top, BorderLayout.NORTH);
    add(cards, BorderLayout.CENTER);
  }

  public void setWelcome(String text) {
    welcome.setText(text);
  }

  public void setNote(String text) {
    note.setText(text);
  }

  public void setStats(Map<String, String> stats) {
    cards.removeAll();

    stats.forEach((label, value) -> {
      JPanel card = new JPanel(new BorderLayout(8, 8));
      card.setBackground(UiUtil.CARD);
      card.setBorder(BorderFactory.createCompoundBorder(
          BorderFactory.createLineBorder(UiUtil.ACCENT, 1), new EmptyBorder(14, 14, 14, 14)));

      JLabel l = new JLabel(label);
      l.setFont(l.getFont().deriveFont(Font.PLAIN, 12f));
      card.add(l, BorderLayout.SOUTH);

      JPanel body = new JPanel(new BorderLayout(8, 0));
      body.setOpaque(false);

      JLabel v = new JLabel(value);
      float fontSize = value.length() > 6 ? 20f : 26f;
      v.setFont(v.getFont().deriveFont(Font.BOLD, fontSize));
      v.setVerticalAlignment(SwingConstants.TOP);
      body.add(v, BorderLayout.WEST);

      String iconPath = getCardIconPath(label);
      File iconFile = new File(iconPath);
      if (iconFile.exists()) {
        ImageIcon raw = new ImageIcon(iconFile.getAbsolutePath());
        int imgW = raw.getIconWidth();
        int imgH = raw.getIconHeight();
        int maxW = value.length() > 6 ? 95 : 115;
        int maxH = 125;

        double scale = Math.min((double) maxW / Math.max(1, imgW), (double) maxH / Math.max(1, imgH));
        int targetW = Math.max(1, (int) (imgW * scale));
        int targetH = Math.max(1, (int) (imgH * scale));

        Image scaled = raw.getImage().getScaledInstance(targetW, targetH, Image.SCALE_SMOOTH);
        JLabel iconLabel = new JLabel(new ImageIcon(scaled));
        iconLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        iconLabel.setVerticalAlignment(SwingConstants.CENTER);
        body.add(iconLabel, BorderLayout.CENTER);
      }

      card.add(body, BorderLayout.CENTER);
      cards.add(card);
    });

    cards.revalidate();
    cards.repaint();
  }

  private String getCardIconPath(String label) {
    return switch (label) {
      case "Product titles" -> "images/card_products.png";
      case "Out of stock" -> "images/card_out_of_stock.png";
      case "Units in stock" -> "images/card_stock.png";
      case "Customers" -> "images/card_customers.png";
      case "Active staff" -> "images/card_staff.png";
      case "Transactions today" -> "images/card_transactions.png";
      case "Sales today (PHP)" -> "images/card_sales_today.png";
      case "Sales this month (PHP)" -> "images/card_sales_month.png";
      default -> "images/" + label.toLowerCase().replaceAll("[^a-z0-9]+", "_") + ".png";
    };
  }
}
