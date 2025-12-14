// LoginFrame.java
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    JTextField userField;
    JPasswordField passField;

    public LoginFrame() {
        setTitle("Jetly – Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 320);
        setLocationRelativeTo(null);
        setResizable(false);

        // light-blue background gradient by default
        JPanel bg = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(173, 216, 230),
                        0, getHeight(), new Color(135, 206, 235));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        bg.setLayout(null);
        setContentPane(bg);

        JLabel title = new JLabel("Jetly");
        title.setFont(new Font("SansSerif", Font.BOLD, 34));
        title.setForeground(new Color(10, 34, 64)); // navy-ish text
        title.setBounds(30, 20, 200, 40);
        bg.add(title);

        JLabel userLbl = new JLabel("Username:");
        userLbl.setBounds(30, 90, 80, 25);
        bg.add(userLbl);

        userField = new JTextField();
        userField.setBounds(120, 90, 250, 25);
        bg.add(userField);

        JLabel passLbl = new JLabel("Password:");
        passLbl.setBounds(30, 130, 80, 25);
        bg.add(passLbl);

        passField = new JPasswordField();
        passField.setBounds(120, 130, 250, 25);
        bg.add(passField);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(120, 180, 250, 38);
        loginBtn.setFocusPainted(false);
        loginBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        bg.add(loginBtn);

        // Enter or click to login
        passField.addActionListener(e -> login());
        loginBtn.addActionListener(e -> login());

        setVisible(true);
    }

    private void login() {
        String user = userField.getText().trim();
        if (user.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a username.");
            return;
        }
        // open TravelGUI with username
        SwingUtilities.invokeLater(() -> new TravelGUI(user));
        dispose();
    }
}
