package view.panels;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Map;
import javax.swing.BorderFactory;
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
      JPanel card = new JPanel(new GridLayout(2, 1));
      card.setBackground(UiUtil.CARD);
      card.setBorder(BorderFactory.createCompoundBorder(
          BorderFactory.createLineBorder(UiUtil.ACCENT, 1), new EmptyBorder(12, 14, 12, 14)));

      JLabel v = new JLabel(value, SwingConstants.LEFT);
      v.setFont(v.getFont().deriveFont(Font.BOLD, 24f));
      card.add(v);
      card.add(new JLabel(label));
      cards.add(card);
    });

    cards.revalidate();
    cards.repaint();
  }
}
