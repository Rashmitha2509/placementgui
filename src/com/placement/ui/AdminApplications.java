package com.placement.ui;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

import com.placement.data.DBConnection;

public class AdminApplications extends JFrame {

    JTextArea area;

    public AdminApplications() {

        setTitle("Student Applications");
        setSize(900, 600);
        setLocationRelativeTo(null);

        area = new JTextArea();
        area.setFont(new Font("Consolas", Font.PLAIN, 14));

        JScrollPane scroll = new JScrollPane(area);

        add(scroll);

        loadApplications();

        setVisible(true);
    }

    // ================= LOAD APPLICATIONS =================
    void loadApplications() {

        try {
            Connection con = DBConnection.getConnection();

            String sql = "SELECT * FROM applications";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            StringBuilder sb = new StringBuilder();

            while (rs.next()) {

                sb.append("ID: ").append(rs.getInt("id"))
                        .append(" | Job ID: ").append(rs.getInt("job_id"))
                        .append(" | Student: ").append(rs.getString("student_email"))
                        .append(" | Status: ").append(rs.getString("status"))
                        .append("\n");
            }

            area.setText(sb.toString());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}