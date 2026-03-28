package com.placement.ui;

import com.placement.data.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminUI extends JFrame {

    CardLayout cardLayout;
    JPanel contentPanel;

    JLabel jobCountLabel, appCountLabel;

    DefaultTableModel appModel, jobModel;
    JTable appTable, jobTable;

    Color bg = new Color(245, 245, 255);
    Color primary = new Color(229, 102, 146, 238);

    JPanel analyticsChartPanel;
    Map<String, Integer> chartData = new HashMap<>();

    public AdminUI() {

        setTitle("Placement System - Admin Panel");
        setSize(1350, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);
        add(createContent(), BorderLayout.CENTER);

        setVisible(true);

        loadStats();

        new javax.swing.Timer(5000, e -> {
            loadApplications();
            loadStats();
        }).start();
    }

    JPanel createSidebar() {

        JPanel side = new JPanel();
        side.setPreferredSize(new Dimension(260, 800));
        side.setBackground(primary);
        side.setLayout(null);

        JLabel title = new JLabel("ADMIN");
        title.setBounds(80, 30, 200, 40);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));

        JButton dash = btn("Dashboard", 120);
        JButton jobs = btn("Jobs", 180);
        JButton addJob = btn("Add Job", 240);
        JButton apps = btn("Applications", 300);
        JButton analytics = btn("Analytics", 360);
        JButton logout = btn("Logout", 420);

        dash.addActionListener(e -> cardLayout.show(contentPanel, "dash"));

        jobs.addActionListener(e -> {
            loadJobs();
            cardLayout.show(contentPanel, "jobs");
        });

        addJob.addActionListener(e -> cardLayout.show(contentPanel, "addjob"));

        apps.addActionListener(e -> {
            loadApplications();
            cardLayout.show(contentPanel, "apps");
        });

        analytics.addActionListener(e -> {
            loadAnalytics();
            cardLayout.show(contentPanel, "analytics");
        });

        logout.addActionListener(e -> {
            new LoginUI();
            dispose();
        });

        side.add(title);
        side.add(dash);
        side.add(jobs);
        side.add(addJob);
        side.add(apps);
        side.add(analytics);
        side.add(logout);

        return side;
    }

    JButton btn(String text, int y) {
        JButton b = new JButton(text);
        b.setBounds(30, y, 200, 45);
        b.setBackground(Color.WHITE);
        b.setForeground(primary);
        b.setFocusPainted(false);
        return b;
    }

    JPanel createContent() {

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        contentPanel.add(dashboard(), "dash");
        contentPanel.add(jobPanel(), "jobs");
        contentPanel.add(addJobPanel(), "addjob");
        contentPanel.add(appPanel(), "apps");
        contentPanel.add(analyticsPanel(), "analytics");

        return contentPanel;
    }

    JPanel dashboard() {

        JPanel p = new JPanel(null);
        p.setBackground(bg);

        JLabel title = new JLabel("Dashboard");
        title.setBounds(30, 20, 400, 40);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(primary);

        jobCountLabel = card(p, "Total Jobs", 80);
        appCountLabel = card(p, "Applications", 350);

        p.add(title);
        return p;
    }

    JLabel card(JPanel p, String text, int x) {

        JPanel c = new JPanel();
        c.setBounds(x, 120, 250, 120);
        c.setBackground(Color.WHITE);
        c.setLayout(null);

        JLabel t = new JLabel(text);
        t.setBounds(20, 10, 200, 30);

        JLabel v = new JLabel("0");
        v.setBounds(20, 50, 200, 50);
        v.setFont(new Font("Segoe UI", Font.BOLD, 30));
        v.setForeground(primary);

        c.add(t);
        c.add(v);
        p.add(c);

        return v;
    }

    JPanel jobPanel() {

        JPanel p = new JPanel(null);
        p.setBackground(bg);

        jobModel = new DefaultTableModel(
                new String[]{"ID", "Title", "Company", "Location", "Skills"}, 0
        );

        jobTable = new JTable(jobModel);

        JScrollPane sp = new JScrollPane(jobTable);
        sp.setBounds(30, 80, 1100, 500);

        JButton delete = new JButton("DELETE JOB");
        delete.setBounds(30, 600, 150, 40);
        delete.setBackground(Color.RED);
        delete.setForeground(Color.WHITE);

        delete.addActionListener(e -> {
            int row = jobTable.getSelectedRow();
            if (row == -1) return;

            int id = Integer.parseInt(jobTable.getValueAt(row, 0).toString());
            deleteJob(id);
            loadJobs();
            loadStats();
        });

        p.add(sp);
        p.add(delete);

        return p;
    }

    JPanel addJobPanel() {

        JPanel p = new JPanel(null);
        p.setBackground(bg);

        JLabel title = new JLabel("Add New Job");
        title.setBounds(30, 20, 400, 40);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(primary);

        JTextField jt = field("Job Title", 80);
        JTextField company = field("Company", 140);
        JTextField location = field("Location", 200);
        JTextField salary = field("Salary", 260);
        JTextField skills = field("Skills (java,sql,spring)", 320);

        JTextArea desc = new JTextArea();
        desc.setBounds(30, 380, 400, 120);

        JButton save = new JButton("SAVE JOB");
        save.setBounds(30, 520, 150, 40);
        save.setBackground(primary);
        save.setForeground(Color.WHITE);

        save.addActionListener(e ->
                saveJob(jt, company, location, salary, skills, desc)
        );

        p.add(title);
        p.add(jt);
        p.add(company);
        p.add(location);
        p.add(salary);
        p.add(skills);
        p.add(desc);
        p.add(save);

        return p;
    }

    JTextField field(String placeholder, int y) {
        JTextField f = new JTextField();
        f.setBounds(30, y, 400, 40);
        f.setBorder(BorderFactory.createTitledBorder(placeholder));
        return f;
    }

    void saveJob(JTextField t1, JTextField t2, JTextField t3,
                 JTextField t4, JTextField t5, JTextArea d) {

        try {
            Connection con = DBConnection.getConnection();

            String sql =
                    "INSERT INTO jobs(title, company, location, salary, skills, description) VALUES(?,?,?,?,?,?)";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, t1.getText());
            ps.setString(2, t2.getText());
            ps.setString(3, t3.getText());
            ps.setString(4, t4.getText());
            ps.setString(5, t5.getText());
            ps.setString(6, d.getText());

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Job Added Successfully");

            loadJobs();
            loadStats();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    JPanel appPanel() {

        JPanel p = new JPanel(null);
        p.setBackground(bg);

        appModel = new DefaultTableModel(
                new String[]{"ID", "Student", "Job", "Match %", "Status"}, 0
        );

        appTable = new JTable(appModel);

        JScrollPane sp = new JScrollPane(appTable);
        sp.setBounds(30, 80, 1100, 550);

        JButton accept = new JButton("ACCEPT");
        JButton reject = new JButton("REJECT");
        JButton refresh = new JButton("REFRESH");

        accept.setBounds(30, 30, 120, 40);
        reject.setBounds(160, 30, 120, 40);
        refresh.setBounds(300, 30, 120, 40);

        accept.setBackground(new Color(34, 197, 94));
        reject.setBackground(Color.RED);
        refresh.setBackground(primary);

        accept.setForeground(Color.WHITE);
        reject.setForeground(Color.WHITE);
        refresh.setForeground(Color.WHITE);

        accept.addActionListener(e -> updateSelected("Accepted"));
        reject.addActionListener(e -> updateSelected("Rejected"));
        refresh.addActionListener(e -> loadApplications());

        appTable.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            JProgressBar bar = new JProgressBar(0, 100);

            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int col) {

                int v = Integer.parseInt(value.toString().replace("%", ""));
                bar.setValue(v);
                bar.setStringPainted(true);

                if (v > 70) bar.setForeground(new Color(34, 197, 94));
                else if (v > 40) bar.setForeground(new Color(245, 158, 11));
                else bar.setForeground(Color.RED);

                return bar;
            }
        });

        p.add(accept);
        p.add(reject);
        p.add(refresh);
        p.add(sp);

        return p;
    }

    // ================= ANALYTICS PANEL =================
    JPanel analyticsPanel() {

        JPanel panel = new JPanel(null);
        panel.setBackground(bg);

        JLabel title = new JLabel("Advanced Analytics");
        title.setBounds(30, 20, 400, 40);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));

        // COLORS ARRAY
        Color[] colors = {
                new Color(255, 99, 132),
                new Color(54, 162, 235),
                new Color(255, 206, 86),
                new Color(75, 192, 192),
                new Color(153, 102, 255),
                new Color(255, 159, 64)
        };

        // ================= PIE CHART =================
        analyticsChartPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                int total = chartData.values().stream().mapToInt(i -> i).sum();
                if (total == 0) return;

                int start = 0;
                int i = 0;

                int legendY = 40;

                for (String key : chartData.keySet()) {

                    int value = chartData.get(key);
                    int angle = (value * 360) / total;

                    Color color = colors[i % colors.length];

                    // Draw Pie
                    g.setColor(color);
                    g.fillArc(30, 30, 250, 250, start, angle);

                    // Draw Legend (color + skill name)
                    g.setColor(color);
                    g.fillRect(300, legendY, 15, 15);

                    g.setColor(Color.BLACK);
                    g.drawString(key + " (" + value + ")", 320, legendY + 12);

                    legendY += 25;

                    start += angle;
                    i++;
                }
            }
        };
        analyticsChartPanel.setBounds(30, 80, 450, 350);

        // ================= BAR CHART =================
        JPanel bar = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                int x = 30;
                int i = 0;

                int max = chartData.values().stream().max(Integer::compare).orElse(1);

                for (String k : chartData.keySet()) {

                    int v = chartData.get(k);
                    int h = (v * 200) / max;

                    Color color = colors[i % colors.length];

                    // Draw Bar
                    g.setColor(color);
                    g.fillRect(x, 250 - h, 40, h);

                    // Skill Name
                    g.setColor(Color.BLACK);
                    g.drawString(k, x, 270);

                    // Value on top
                    g.drawString(String.valueOf(v), x, 250 - h - 5);

                    x += 70;
                    i++;
                }
            }
        };
        bar.setBounds(500, 80, 500, 300);

        // ================= LINE GRAPH =================
        JPanel line = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                int x = 30, px = -1, py = -1;
                int i = 0;

                int max = chartData.values().stream().max(Integer::compare).orElse(1);

                for (String k : chartData.keySet()) {

                    int v = chartData.get(k);
                    int y = 250 - (v * 200) / max;

                    Color color = colors[i % colors.length];

                    g.setColor(color);
                    g.fillOval(x, y, 6, 6);

                    if (px != -1) {
                        g.drawLine(px, py, x, y);
                    }

                    px = x;
                    py = y;
                    x += 60;
                    i++;
                }
            }
        };
        line.setBounds(500, 400, 500, 250);

        JButton csv = new JButton("Export CSV");
        csv.setBounds(30, 450, 150, 40);
        csv.addActionListener(e -> exportCSV());

        JTextArea ai = new JTextArea();
        ai.setBounds(200, 450, 500, 120);

        JButton gen = new JButton("AI Insights");
        gen.setBounds(30, 500, 150, 40);
        gen.addActionListener(e -> ai.setText(generateInsights()));

        panel.add(title);
        panel.add(analyticsChartPanel);
        panel.add(bar);
        panel.add(line);
        panel.add(csv);
        panel.add(gen);
        panel.add(ai);

        return panel;
    }
    void exportCSV() {
        try {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File f = chooser.getSelectedFile();
                PrintWriter pw = new PrintWriter(f + ".csv");

                pw.println("Skill,Count");

                for (String k : chartData.keySet()) {
                    pw.println(k + "," + chartData.get(k));
                }

                pw.close();
                JOptionPane.showMessageDialog(this, "Exported!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    String generateInsights() {
        if (chartData.isEmpty()) return "No Data";

        String top = Collections.max(chartData.entrySet(), Map.Entry.comparingByValue()).getKey();

        return "🔥 Top Skill: " + top +
                "\n💡 Recommendation: Focus on " + top +
                "\n📈 Trend: High demand skill detected";
    }

    void loadAnalytics() {
        try {
            Connection con = DBConnection.getConnection();
            ResultSet rs = con.createStatement().executeQuery("SELECT skills FROM jobs");

            Map<String, Integer> map = new HashMap<>();

            while (rs.next()) {
                String skills = rs.getString("skills");
                if (skills != null) {
                    for (String s : skills.split(",")) {
                        s = s.trim().toLowerCase();
                        map.put(s, map.getOrDefault(s, 0) + 1);
                    }
                }
            }

            chartData = map;
            analyticsChartPanel.repaint();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void loadJobs() { try { Connection con = DBConnection.getConnection(); jobModel.setRowCount(0); ResultSet rs = con.createStatement().executeQuery("SELECT * FROM jobs"); while (rs.next()) { jobModel.addRow(new Object[]{ rs.getInt("id"), rs.getString("title"), rs.getString("company"), rs.getString("location"), rs.getString("skills") }); } } catch (Exception e) { e.printStackTrace(); } }

    void loadApplications() { try { Connection con = DBConnection.getConnection(); appModel.setRowCount(0); String sql = "SELECT a.id, u.name, u.skills AS uskills, j.title, j.skills AS jskills, a.status FROM applications a JOIN users u ON a.student_id = u.id JOIN jobs j ON a.job_id = j.id"; ResultSet rs = con.createStatement().executeQuery(sql); List<Object[]> list = new ArrayList<>(); while (rs.next()) { int match = calculateMatch(rs.getString("uskills"), rs.getString("jskills")); list.add(new Object[]{ rs.getInt("id"), rs.getString("name"), rs.getString("title"), match, rs.getString("status") }); } list.sort((a, b) -> Integer.compare((int) b[3], (int) a[3])); boolean first = true; for (Object[] r : list) { String job = r[2].toString(); if (first) { job += " ⭐ BEST MATCH"; first = false; } appModel.addRow(new Object[]{ r[0], r[1], job, r[3] + "%", r[4] }); } } catch (Exception e) { e.printStackTrace(); } }

    int calculateMatch(String s, String j) { if (s == null || j == null) return 0; String[] a = s.toLowerCase().split(","); String[] b = j.toLowerCase().split(","); int m = 0; for (String x : a) for (String y : b) if (x.trim().equals(y.trim())) m++; return (b.length == 0) ? 0 : (m * 100) / b.length; }

    void updateSelected(String status) { int row = appTable.getSelectedRow(); if (row == -1) return; int id = Integer.parseInt(appTable.getValueAt(row, 0).toString()); try { Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("UPDATE applications SET status=? WHERE id=?"); ps.setString(1, status); ps.setInt(2, id); ps.executeUpdate(); loadApplications(); } catch (Exception e) { e.printStackTrace(); } }

    void deleteJob(int id) { try { Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("DELETE FROM jobs WHERE id=?"); ps.setInt(1, id); ps.executeUpdate(); } catch (Exception e) { e.printStackTrace(); } }

    void loadStats() { try { Connection con = DBConnection.getConnection(); ResultSet r1 = con.createStatement().executeQuery("SELECT COUNT(*) FROM jobs"); if (r1.next()) jobCountLabel.setText(r1.getString(1)); ResultSet r2 = con.createStatement().executeQuery("SELECT COUNT(*) FROM applications"); if (r2.next()) appCountLabel.setText(r2.getString(1)); } catch (Exception e) { e.printStackTrace(); } }
}