package com.placement.ui;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

import com.placement.data.DBConnection;

public class AddJobUI extends JFrame {

    JTextField titleField, companyField, locationField, salaryField, skillsField;
    JTextArea descArea;

    public AddJobUI() {

        setTitle("Add Job");
        setSize(520, 650);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel title = new JLabel("Add New Job");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setBounds(160, 20, 200, 30);

        titleField = new JTextField();
        companyField = new JTextField();
        locationField = new JTextField();
        salaryField = new JTextField();
        skillsField = new JTextField();
        descArea = new JTextArea();

        addLabel("Job Title", 80);
        addLabel("Company", 140);
        addLabel("Location", 200);
        addLabel("Salary", 260);
        addLabel("Required Skills", 320);
        addLabel("Description", 380);

        titleField.setBounds(170, 80, 250, 30);
        companyField.setBounds(170, 140, 250, 30);
        locationField.setBounds(170, 200, 250, 30);
        salaryField.setBounds(170, 260, 250, 30);
        skillsField.setBounds(170, 320, 250, 30);
        descArea.setBounds(170, 380, 250, 80);

        JButton saveBtn = new JButton("Save Job");
        saveBtn.setBounds(180, 480, 150, 40);

        saveBtn.addActionListener(e -> saveJob());

        add(title);
        add(titleField);
        add(companyField);
        add(locationField);
        add(salaryField);
        add(skillsField);
        add(descArea);
        add(saveBtn);

        setVisible(true);
    }

    void addLabel(String text, int y) {
        JLabel label = new JLabel(text);
        label.setBounds(40, y, 120, 30);
        add(label);
    }

    void saveJob() {

        try {
            Connection con = DBConnection.getConnection();

            String sql = "INSERT INTO jobs(title, company, location, salary, description, skills) VALUES(?,?,?,?,?,?)";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, titleField.getText());
            ps.setString(2, companyField.getText());
            ps.setString(3, locationField.getText());
            ps.setString(4, salaryField.getText());
            ps.setString(5, descArea.getText());
            ps.setString(6, skillsField.getText().toLowerCase());

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Job Added Successfully!");

            dispose();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}