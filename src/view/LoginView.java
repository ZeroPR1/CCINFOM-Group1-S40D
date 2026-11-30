package view;

import controller.LoginCtrl;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import model.DaoException;
import model.Staff;

/** Staff log in with their staff ID. Inactive staff cannot enter. */
public class LoginView extends JFrame {
  private final JTextField idField = new JTextField(10);

  public LoginView(Consumer<Staff> onSuccess) {
    super("Media Store Manager - Login");
    setDefaultCloseOperation(EXIT_ON_CLOSE);

    JLabel title = UiUtil.heading("Music & Movie Media Store");
    title.setHorizontalAlignment(SwingConstants.CENTER);

    JButton loginBtn = new JButton("Log in");
    JPanel form = new JPanel(new GridLayout(3, 1, 0, 8));
    form.add(new JLabel("Staff ID:"));
    form.add(idField);
    form.add(loginBtn);

    JPanel root = new JPanel(new BorderLayout(0, 16));
    root.setBorder(new EmptyBorder(24, 32, 24, 32));
    root.add(title, BorderLayout.NORTH);
    root.add(form, BorderLayout.CENTER);
    setContentPane(root);
    getRootPane().setDefaultButton(loginBtn);

    LoginCtrl ctrl = new LoginCtrl();
    loginBtn.addActionListener(e -> {
      try {
        Staff s = ctrl.login(idField.getText());
        dispose();
        onSuccess.accept(s);
      } catch (IllegalArgumentException | DaoException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot log in", JOptionPane.ERROR_MESSAGE);
      }
    });

    pack();
    setLocationRelativeTo(null);
  }
}
