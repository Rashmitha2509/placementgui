package com.placement.ui;

import com.placement.data.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class StudentUI extends JFrame {

    String loggedInEmail;

    JPanel contentPanel = new JPanel(new CardLayout());

    public StudentUI(String email) {
        this.loggedInEmail = email;

        setTitle("Student Dashboard");
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        add(mainLayout());

        setVisible(true);

        // ✅ AUTO REFRESH (REAL-TIME FEEL)
        new javax.swing.Timer(5000, e -> refreshUI()).start();
    }

    void refreshUI() {
        contentPanel.removeAll();
        contentPanel.add(createDashboardPanel(), "dashboard"); // ✅ added
        contentPanel.add(createJobPanel(), "jobs");
        contentPanel.add(createApplicationPanel(), "apps");
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    // ================= MAIN =================
    JPanel mainLayout() {

        JPanel main = new JPanel(new BorderLayout());

        main.add(sideBar(), BorderLayout.WEST);
        main.add(contentPanel, BorderLayout.CENTER);
        contentPanel.add(createDashboardPanel(), "dashboard");
        contentPanel.add(createJobPanel(), "jobs");
        contentPanel.add(createApplicationPanel(), "apps");

        return main;
    }

    // ================= SIDEBAR =================
    JPanel sideBar() {

        JPanel side = new JPanel();
        side.setPreferredSize(new Dimension(250, 750));
        side.setBackground(new Color(255, 182, 193));
        side.setLayout(null);

        JLabel title = new JLabel("WELCOME BACK!");
        title.setBounds(40, 30, 200, 30);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        JButton jobsBtn = new JButton("Jobs");
        jobsBtn.setBounds(40, 120, 160, 40);
        styleButton(jobsBtn);

        JButton appBtn = new JButton("Applications");
        appBtn.setBounds(40, 180, 160, 40);
        styleButton(appBtn);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBounds(40, 600, 160, 40);
        logoutBtn.setBackground(new Color(220, 38, 38));
        logoutBtn.setForeground(Color.WHITE);
        JButton dashBtn = new JButton("Dashboard");
        dashBtn.setBounds(40, 80, 160, 40);
        styleButton(dashBtn);

        dashBtn.addActionListener(e ->
                ((CardLayout) contentPanel.getLayout()).show(contentPanel, "dashboard")
        );

        side.add(dashBtn);

        jobsBtn.addActionListener(e ->
                ((CardLayout) contentPanel.getLayout()).show(contentPanel, "jobs")
        );

        appBtn.addActionListener(e ->
                ((CardLayout) contentPanel.getLayout()).show(contentPanel, "apps")
        );

        logoutBtn.addActionListener(e -> logout());

        side.add(title);
        side.add(jobsBtn);
        side.add(appBtn);
        side.add(logoutBtn);

        return side;
    }

    void styleButton(JButton btn) {
        btn.setBackground(new Color(255, 105, 180));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
    }

    // ================= JOB PANEL =================
    JPanel createJobPanel() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(255, 240, 245));

        JPanel jobPanel = new JPanel();
        jobPanel.setLayout(new GridLayout(0, 1, 10, 10));
        jobPanel.setBackground(new Color(255, 240, 245));

        loadJobs(jobPanel);

        JScrollPane sp = new JScrollPane(jobPanel);
        sp.setBorder(null);

        panel.add(sp, BorderLayout.CENTER);

        return panel;
    }

    // ================= APPLICATION PANEL =================
    JPanel createApplicationPanel() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(255, 240, 245));

        JPanel appPanel = new JPanel();
        appPanel.setLayout(new GridLayout(0, 1, 10, 10));
        appPanel.setBackground(new Color(255, 240, 245));

        loadApplications(appPanel);

        JScrollPane sp = new JScrollPane(appPanel);
        sp.setBorder(null);

        panel.add(sp, BorderLayout.CENTER);

        return panel;
    }

    // ================= LOAD JOBS =================
    void loadJobs(JPanel panel) {

        try {
            Connection con = DBConnection.getConnection();

            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM jobs");

            int studentId = getStudentId(loggedInEmail);
            String studentSkills = getStudentSkills(studentId);

            while (rs.next()) {

                int jobId = rs.getInt("id");

                JPanel card = glassCard();

                int matchScore = calculateMatch(studentSkills, rs.getString("skills"));

                JLabel title = new JLabel(rs.getString("title") + " - " + rs.getString("company"));
                title.setBounds(20, 10, 500, 25);

                // ⭐ RECOMMENDATION
                if (matchScore >= 60) {
                    title.setText(title.getText() + " ⭐ Recommended");
                    title.setForeground(new Color(34, 197, 94));
                }

                JLabel match = new JLabel("Match: " + matchScore + "%");
                match.setBounds(20, 40, 200, 20);

                JLabel loc = new JLabel("Location: " + rs.getString("location"));
                loc.setBounds(20, 65, 300, 20);

                JButton apply = new JButton("Apply");
                apply.setBounds(750, 35, 120, 40);

                // CHECK IF ALREADY APPLIED
                if (isApplied(studentId, jobId)) {
                    apply.setText("Applied");
                    apply.setEnabled(false);
                }

                apply.addActionListener(e -> applyJob(jobId));

                card.add(title);
                card.add(match);
                card.add(loc);
                card.add(apply);

                panel.add(card);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= LOAD APPLICATIONS =================
    void loadApplications(JPanel panel) {

        try {
            Connection con = DBConnection.getConnection();

            int studentId = getStudentId(loggedInEmail);

            PreparedStatement ps = con.prepareStatement(
                    "SELECT a.id, j.title, j.company, a.score, a.status " +
                            "FROM applications a JOIN jobs j ON a.job_id=j.id " +
                            "WHERE a.student_id=?"
            );

            ps.setInt(1, studentId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                int appId = rs.getInt("id");

                JPanel card = glassCard();

                JLabel title = new JLabel(rs.getString("title") + " - " + rs.getString("company"));
                title.setBounds(20, 10, 500, 25);

                JLabel score = new JLabel("Match: " + rs.getInt("score") + "%");
                score.setBounds(20, 40, 200, 20);

                String st = rs.getString("status");

                JProgressBar progress = new JProgressBar(0, 100);
                progress.setBounds(20, 65, 250, 25);
                progress.setStringPainted(true);

                if (st.equalsIgnoreCase("Pending")) {
                    progress.setValue(30);
                    progress.setForeground(Color.ORANGE);
                }
                else if (st.equalsIgnoreCase("Accepted")) {
                    progress.setValue(100);
                    progress.setForeground(new Color(34,197,94));
                }
                else {
                    progress.setValue(0);
                    progress.setForeground(Color.RED);
                }

                progress.setString(st);



                JButton undo = new JButton("Undo");
                undo.setBounds(750, 35, 100, 35);

                undo.addActionListener(e -> deleteApplication(appId));

                card.add(title);
                card.add(score);
                card.add(progress);
                card.add(undo);

                panel.add(card);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= APPLY =================
    void applyJob(int jobId) {

        try {
            Connection con = DBConnection.getConnection();

            int studentId = getStudentId(loggedInEmail);

            String studentSkills = getStudentSkills(studentId);
            String jobSkills = getJobSkills(jobId);

            int score = calculateMatch(studentSkills, jobSkills);

            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO applications(student_id, job_id, score, status) VALUES (?,?,?,?)"
            );

            ps.setInt(1, studentId);
            ps.setInt(2, jobId);
            ps.setInt(3, score);
            ps.setString(4, "Pending");

            ps.executeUpdate();

            // ✅ EMAIL SIMULATION
            JOptionPane.showMessageDialog(this,
                    "📧 Email Sent!\n\nYou applied successfully.\nCompany will contact you soon.");

            refreshUI();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= CHECK APPLIED =================
    boolean isApplied(int sid, int jid) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM applications WHERE student_id=? AND job_id=?"
            );
            ps.setInt(1, sid);
            ps.setInt(2, jid);
            return ps.executeQuery().next();
        } catch (Exception e) {
            return false;
        }
    }

    // ================= MATCH =================
    int calculateMatch(String s, String j) {

        if (s == null || j == null) return 0;

        String[] sa = s.toLowerCase().split(",");
        String[] ja = j.toLowerCase().split(",");

        int match = 0;

        for (String j1 : ja) {
            for (String s1 : sa) {
                if (j1.trim().equals(s1.trim())) {
                    match += 2; // weighted scoring
                }
            }
        }

        return Math.min(100, (match * 100) / (ja.length * 2));
    }
    // ================= HELPERS =================
    int getStudentId(String email) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("SELECT id FROM users WHERE email=?");
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("id");
        } catch (Exception e) { e.printStackTrace(); }
        return -1;
    }
    int getTotalApplications(int sid) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "SELECT COUNT(*) FROM applications WHERE student_id=?"
            );
            ps.setInt(1, sid);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {}
        return 0;
    }

    int getAcceptedCount(int sid) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "SELECT COUNT(*) FROM applications WHERE student_id=? AND status='Accepted'"
            );
            ps.setInt(1, sid);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {}
        return 0;
    }

    int calculatePlacementChance(int sid) {

        int total = getTotalApplications(sid);
        int accepted = getAcceptedCount(sid);

        if (total == 0) return 10;

        int ratio = (accepted * 100) / total;

        // 🤖 SMART PREDICTION
        if (ratio >= 80) return 95;
        if (ratio >= 60) return 85;
        if (ratio >= 40) return 70;
        if (ratio >= 20) return 50;

        return 30;
    }

    String getStudentSkills(int id) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("SELECT skills FROM users WHERE id=?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("skills");
        } catch (Exception e) { e.printStackTrace(); }
        return "";
    }

    String getJobSkills(int id) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("SELECT skills FROM jobs WHERE id=?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("skills");
        } catch (Exception e) { e.printStackTrace(); }
        return "";
    }

    void deleteApplication(int id) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("DELETE FROM applications WHERE id=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            refreshUI();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void logout() {
        int c = JOptionPane.showConfirmDialog(this,
                "Logout?", "Confirm", JOptionPane.YES_NO_OPTION);

        if (c == JOptionPane.YES_OPTION) {
            dispose();
            new LoginUI();
        }
    }
    // ================= GLASS CARD =================
    JPanel glassCard() {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(900, 120));
        card.setBackground(new Color(255, 255, 255, 180)); // glass effect
        card.setBorder(BorderFactory.createLineBorder(new Color(255, 182, 193), 2));
        return card;
    }
    // ================= PLACEMENT DASHBOARD =================
    JPanel createDashboardPanel() {

        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(255, 240, 245));

        JLabel title = new JLabel("📊 Placement Dashboard");
        title.setBounds(30, 20, 400, 30);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        int sid = getStudentId(loggedInEmail);

        int totalApps = getTotalApplications(sid);
        int accepted = getAcceptedCount(sid);
        int prediction = calculatePlacementChance(sid);

        JLabel apps = new JLabel("Total Applications: " + totalApps);
        apps.setBounds(30, 80, 300, 25);

        JLabel acc = new JLabel("Accepted: " + accepted);
        acc.setBounds(30, 110, 300, 25);

        JLabel pred = new JLabel("Placement Probability: " + prediction + "%");
        pred.setBounds(30, 140, 300, 25);

        // 🔥 PROGRESS BAR
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setBounds(30, 180, 300, 30);
        bar.setValue(prediction);
        bar.setStringPainted(true);

        if (prediction >= 75) bar.setForeground(new Color(34,197,94)); // green
        else if (prediction >= 40) bar.setForeground(Color.ORANGE);
        else bar.setForeground(Color.RED);

        // 📈 GRAPH
        JPanel graph = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                int width = getWidth();
                int height = getHeight();

                int max = Math.max(totalApps, accepted);
                if (max == 0) max = 1;

                int barWidth = 80;

                // SCALE HEIGHT PROPERLY
                int appHeight = (totalApps * (height - 60)) / max;
                int accHeight = (accepted * (height - 60)) / max;

                // --- APPLICATION BAR ---
                g.setColor(new Color(255,105,180)); // pink
                g.fillRect(100, height - appHeight - 30, barWidth, appHeight);

                g.setColor(Color.BLACK);
                g.drawString("Applications", 90, height - 10);
                g.drawString(String.valueOf(totalApps), 120, height - appHeight - 35);

                // --- ACCEPTED BAR ---
                g.setColor(new Color(34,197,94)); // green
                g.fillRect(250, height - accHeight - 30, barWidth, accHeight);

                g.setColor(Color.BLACK);
                g.drawString("Placed", 260, height - 10);
                g.drawString(String.valueOf(accepted), 280, height - accHeight - 35);

                // --- AXIS LINE ---
                g.drawLine(50, height - 30, width - 50, height - 30);
            }
        };

        graph.setBounds(400, 80, 400, 300);
        graph.setBackground(Color.WHITE);

        graph.setBounds(400, 80, 350, 250);
        graph.setBackground(Color.WHITE);

        panel.add(title);
        panel.add(apps);
        panel.add(acc);
        panel.add(pred);
        panel.add(bar);
        panel.add(graph);

        return panel;
    }
}