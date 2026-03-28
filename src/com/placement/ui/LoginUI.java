package com.placement.ui;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import com.placement.data.DBConnection;

public class LoginUI extends JFrame {

    JTextField email;
    JPasswordField password;
    JComboBox<String> roleBox;

    public LoginUI() {

        setTitle("Login");
        setSize(400, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel main = new JPanel(new GridBagLayout());
        main.setBackground(new Color(240, 248, 255));

        JPanel card = new JPanel(new GridLayout(6, 1, 10, 10));
        card.setPreferredSize(new Dimension(300, 300));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("LOGIN", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(70, 130, 180));

        email = new JTextField();
        email.setBorder(BorderFactory.createTitledBorder("Email"));

        password = new JPasswordField();
        password.setBorder(BorderFactory.createTitledBorder("Password"));

        roleBox = new JComboBox<>(new String[]{"Student", "Admin"});
        roleBox.setBorder(BorderFactory.createTitledBorder("Login As"));

        JButton loginBtn = new JButton("Login");
        loginBtn.setBackground(new Color(70, 130, 180));
        loginBtn.setForeground(Color.WHITE);

        JButton registerBtn = new JButton("Register");
        registerBtn.setBackground(new Color(255, 111, 145));
        registerBtn.setForeground(Color.WHITE);

        card.add(title);
        card.add(email);
        card.add(password);
        card.add(roleBox);
        card.add(loginBtn);
        card.add(registerBtn);

        main.add(card);
        add(main);

        // 🔥 LOGIN LOGIC
        loginBtn.addActionListener(e -> login());

        // 🔥 REGISTER PAGE
        registerBtn.addActionListener(e -> {
            new RegisterUI();
            dispose();
        });

        setVisible(true);
    }

    void login() {

        try {
            String em = email.getText();
            String pw = new String(password.getPassword());
            String role = roleBox.getSelectedItem().toString();

            if (em.isEmpty() || pw.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter email and password");
                return;
            }

            Connection con = DBConnection.getConnection();

            String sql = "SELECT * FROM users WHERE email=? AND password=? AND role=?";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, em);
            ps.setString(2, pw);
            ps.setString(3, role);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                JOptionPane.showMessageDialog(this, "Login Successful!");

                if (role.equals("Admin")) {
                    new AdminUI();   // you will create next
                } else {
                    new StudentUI(em); // student dashboard
                }

                dispose();

            } else {
                JOptionPane.showMessageDialog(this, "Invalid Credentials!");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Login Error!");
        }
    }
}