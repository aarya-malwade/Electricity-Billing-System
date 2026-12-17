import javax.swing.*;

public class LoginPage extends JFrame {

    JTextField userField;
    JPasswordField passField;

    LoginPage() {
        setTitle("Login Page");
        setSize(350, 250);
        setLayout(null);
        setLocationRelativeTo(null);

        JLabel u = new JLabel("Username");
        u.setBounds(30, 40, 100, 25);
        add(u);

        userField = new JTextField();
        userField.setBounds(130, 40, 150, 25);
        add(userField);

        JLabel p = new JLabel("Password");
        p.setBounds(30, 90, 100, 25);
        add(p);

        passField = new JPasswordField();
        passField.setBounds(130, 90, 150, 25);
        add(passField);

        JButton login = new JButton("Login");
        login.setBounds(110, 150, 100, 30);
        add(login);

        // बटनवर क्लिक केल्यावर फक्त मेसेज दिसेल, पुढचं पेज आताच ओपन होणार नाही
        login.addActionListener(e -> {
            String enteredUser = userField.getText();
            String enteredPass = new String(passField.getPassword());

            if (enteredUser.equals("admin") && enteredPass.equals("admin")) {
                JOptionPane.showMessageDialog(this, "Login Successful! Opening admin dashboard.");
                new AdminPage();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Credentials");
            }
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginPage::new);
    }
}
