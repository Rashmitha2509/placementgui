package com.placement.ui;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import com.placement.data.DBConnection;

public class RegisterUI extends JFrame {

    JTextField name, email, skills, branch, exp;
    JPasswordField password;

    public RegisterUI() {

        setTitle("Student Registration");
        setSize(450, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel main = new JPanel(new GridBagLayout());
        main.setBackground(new Color(255, 246, 249)); // glassy pink

        JPanel card = new JPanel(new GridLayout(9, 1, 10, 10));
        card.setPreferredSize(new Dimension(320, 500));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Register", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(255, 111, 145));

        name = new JTextField();
        name.setBorder(BorderFactory.createTitledBorder("Full Name"));

        email = new JTextField();
        email.setBorder(BorderFactory.createTitledBorder("Email"));

        password = new JPasswordField();
        password.setBorder(BorderFactory.createTitledBorder("Password"));

        skills = new JTextField();
        skills.setBorder(BorderFactory.createTitledBorder("Skills (comma separated)"));

        branch = new JTextField();
        branch.setBorder(BorderFactory.createTitledBorder("Branch"));

        exp = new JTextField();
        exp.setBorder(BorderFactory.createTitledBorder("Experience (years)"));

        JButton registerBtn = new JButton("Create Account");
        registerBtn.setBackground(new Color(255, 111, 145));
        registerBtn.setForeground(Color.WHITE);

        JButton backBtn = new JButton("Back to Login");
        backBtn.setBackground(new Color(77, 150, 255));
        backBtn.setForeground(Color.WHITE);

        card.add(title);
        card.add(name);
        card.add(email);
        card.add(password);
        card.add(skills);
        card.add(branch);
        card.add(exp);
        card.add(registerBtn);
        card.add(backBtn);

        main.add(card);
        add(main);

        registerBtn.addActionListener(e -> registerUser());

        backBtn.addActionListener(e -> {
            new LoginUI();
            dispose();
        });

        setVisible(true);
    }

    // 💥 FIXED REGISTER METHOD
    void registerUser() {

        try {
            String n = name.getText().trim();
            String em = email.getText().trim();
            String pw = new String(password.getPassword()).trim();

            String sk = skills.getText().trim().toLowerCase();
            String br = branch.getText().trim();
            String ex = exp.getText().trim();

            // Validation
            if (n.isEmpty() || em.isEmpty() || pw.isEmpty() || sk.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill required fields!");
                return;
            }

            if (ex.isEmpty()) {
                ex = "0";
            }

            Connection con = DBConnection.getConnection();

            // 💥 IMPORTANT FIX: skills added
            String sql = "INSERT INTO users(name,email,password,role,skills) VALUES (?,?,?,?,?)";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, n);
            ps.setString(2, em);
            ps.setString(3, pw);
            ps.setString(4, "Student");
            ps.setString(5, sk);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Registration Successful!");
                new LoginUI();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Registration Failed!");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }
}