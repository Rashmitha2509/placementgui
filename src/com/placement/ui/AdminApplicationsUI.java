package com.placement.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

import com.placement.data.DBConnection;

public class AdminApplicationsUI extends JFrame {

    JTable table;
    DefaultTableModel model;

    public AdminApplicationsUI() {

        setTitle("Admin - Applications Panel");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        // ================= TOP BAR =================
        JPanel top = new JPanel();
        top.setBackground(new Color(25, 42, 86));

        JLabel title = new JLabel("Student Applications Dashboard");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JButton refresh = new JButton("Refresh 🔄");

        refresh.addActionListener(e -> loadData());

        top.add(title);
        top.add(refresh);

        add(top, BorderLayout.NORTH);

        // ================= TABLE =================
        String[] cols = {
                "Application ID",
                "Student ID",
                "Job ID",
                "Job Title",
                "Match %",
                "Status"
        };

        model = new DefaultTableModel(cols, 0);
        table = new JTable(model);

        table.setRowHeight(25);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        add(new JScrollPane(table), BorderLayout.CENTER);

        loadData();

        setVisible(true);
    }

    // ================= LOAD DATA =================
    void loadData() {

        model.setRowCount(0);

        try {
            Connection con = DBConnection.getConnection();

            String sql =
                    "SELECT a.id, a.student_id, a.job_id, j.title, a.score, a.status " +
                            "FROM applications a " +
                            "JOIN jobs j ON a.job_id = j.id";

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                model.addRow(new Object[] {
                        rs.getInt("id"),
                        rs.getInt("student_id"),
                        rs.getInt("job_id"),
                        rs.getString("title"),
                        rs.getDouble("score") + "%",
                        rs.getString("status")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}