package view;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Entry point: shows the login window, then the main window. */
public class App {
  public static void main(String[] args) {
    try {
      UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    } catch (Exception ignored) {
      // fall back to the default look
    }

    SwingUtilities.invokeLater(App::showLogin);
  }

  static void showLogin() {
    new LoginView(staff -> new MainFrame(staff, App::showLogin).setVisible(true)).setVisible(true);
  }
}
