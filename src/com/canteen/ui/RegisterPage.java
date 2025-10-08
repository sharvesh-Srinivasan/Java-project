package com.canteen.ui;

import javax.swing.*;
import java.awt.*;

public class RegisterPage extends JFrame {
    JTextField nameField, emailField;
    JPasswordField passwordField;
    // optional prefill roll
    private String prefillRoll = null;

    public RegisterPage() {
        initUI();
    }

    // constructor with prefill roll (called from StudentLoginPage)
    public RegisterPage(String roll) {
        this.prefillRoll = roll;
        initUI();
    }

    private void initUI() {
        setTitle("Register - Canteen");
        setSize(520, 340);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        Color headerBg = new Color(0x1565C0);
        JLabel header = new JLabel("Register New Account", SwingConstants.LEFT);
        header.setOpaque(true);
        header.setBackground(headerBg);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 18));
        header.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(0xF5F7FA));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(new JLabel("Name:"), gbc);
        nameField = new JTextField();
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(new JLabel("Email:"), gbc);
        emailField = new JTextField();
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(emailField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        form.add(new JLabel("Password:"), gbc);
        passwordField = new JPasswordField();
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(passwordField, gbc);

        // optional roll label (display only)
        if (prefillRoll != null) {
            gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
            form.add(new JLabel("Roll (username):"), gbc);
            JTextField rollDisplay = new JTextField(prefillRoll);
            rollDisplay.setEditable(false);
            gbc.gridx = 1; gbc.weightx = 1.0;
            form.add(rollDisplay, gbc);
        }

        JButton backBtn = new JButton("Back");
        backBtn.setBackground(new Color(0xECEFF1));
        backBtn.setForeground(new Color(0x37474F));
        JButton registerBtn = new JButton("Register");
        registerBtn.setBackground(new Color(0x0288D1)); registerBtn.setForeground(Color.WHITE);

        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.5; gbc.gridwidth = 1;
        form.add(backBtn, gbc);
        gbc.gridx = 1; gbc.gridy = 4; gbc.weightx = 0.5;
        form.add(registerBtn, gbc);

        add(form, BorderLayout.CENTER);

        backBtn.addActionListener(e -> { new LoginPage().setVisible(true); dispose(); });

        registerBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String pw = new String(passwordField.getPassword());
            if (name.isEmpty() || pw.isEmpty()) { JOptionPane.showMessageDialog(this, "Please fill name and password."); return; }
            String roll = prefillRoll != null ? prefillRoll : email; // fallback: use email as username
            User u = new User(roll, name, email, pw);
            DataStore.saveUser(u);
            JOptionPane.showMessageDialog(this, "Registered successfully. Logging in...");
            new MenuPage("Student: " + roll, "studentLogin").setVisible(true);
            dispose();
        });
    }
}
