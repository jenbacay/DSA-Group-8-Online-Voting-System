package GUI;

import Database.DBConnection;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.BasicStroke;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import javax.swing.*;
import javax.swing.border.LineBorder;

public class AdminDashboard extends JFrame implements ActionListener {

    private JPanel sidebar, headerPanel, contentPanel;
    private JLabel adminLabel, welcomeLabel, subtitleLabel;
    private JButton btnDashboard, btnVoters, btnCandidates, btnElection, btnRecords, btnResults, btnLogout;

    private Color darkBlue = new Color(20, 55, 85);
    private Color blue = new Color(35, 125, 225);
    private Color green = new Color(20, 170, 105);
    private Color purple = new Color(115, 75, 210);
    private Color orange = new Color(245, 160, 20);
    private Color background = new Color(240, 246, 252);

    public AdminDashboard() {

        setTitle("Admin Dashboard");
        setSize(900, 600);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        getContentPane().setBackground(background);

        sidebar = new JPanel();
        sidebar.setLayout(null);
        sidebar.setBackground(darkBlue);
        sidebar.setBounds(0, 0, 190, 600);
        add(sidebar);

        JLabel profileIcon = new JLabel(
            new DashboardIcon("user", Color.WHITE, 25)
        );
        profileIcon.setBounds(20, 15, 30, 30);
        sidebar.add(profileIcon);

        adminLabel = new JLabel("Admin");
        adminLabel.setFont(new Font("Arial", Font.BOLD, 15));
        adminLabel.setForeground(Color.WHITE);
        adminLabel.setBounds(55, 15, 110, 30);
        sidebar.add(adminLabel);

        btnDashboard = createButton("Dashboard", "home", 65);
        btnVoters = createButton("Voters", "users", 108);
        btnCandidates = createButton("Candidates", "user", 151);
        btnElection = createButton("Election Management", "calendar", 194);
        btnRecords = createButton("Vote Records", "clipboard", 237);
        btnResults = createButton("Results & Analytics", "chart", 280);
        btnLogout = createButton("Logout", "logout", 323);

        contentPanel = new JPanel();
        contentPanel.setLayout(null);
        contentPanel.setBackground(background);
        contentPanel.setBounds(190, 0, 710, 600);
        add(contentPanel);

        showDashboard();
    }

    private JButton createButton(String text, String iconName, int y) {

        JButton button = new JButton(
            text,
            new DashboardIcon(iconName, Color.WHITE, 19)
        );

        button.setBounds(8, y, 174, 38);
        button.setFont(new Font("Arial", Font.PLAIN, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(darkBlue);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setIconTextGap(13);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);

        sidebar.add(button);
        button.addActionListener(this);

        return button;
    }

    private void showDashboard() {

        contentPanel.removeAll();

        headerPanel = new JPanel();
        headerPanel.setLayout(null);
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBounds(0, 0, 710, 95);
        contentPanel.add(headerPanel);

        welcomeLabel = new JLabel("Welcome, Admin!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 22));
        welcomeLabel.setForeground(darkBlue);
        welcomeLabel.setBounds(25, 18, 350, 30);
        headerPanel.add(welcomeLabel);

        subtitleLabel = new JLabel(
            "Here's an overview of your election management system."
        );
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitleLabel.setForeground(Color.GRAY);
        subtitleLabel.setBounds(25, 50, 550, 25);
        headerPanel.add(subtitleLabel);

        JPanel dashboardPanel = new JPanel();
        dashboardPanel.setLayout(null);
        dashboardPanel.setBackground(background);

        createSummaryCard(
            dashboardPanel,
            "Total Voters",
            getCount("SELECT COUNT(*) FROM voters WHERE registered = 1"),
            "users",
            blue,
            25,
            20
        );

        createSummaryCard(
            dashboardPanel,
            "Total Candidates",
            getCount("SELECT COUNT(*) FROM candidates"),
            "user",
            green,
            365,
            20
        );

        createSummaryCard(
            dashboardPanel,
            "Total Votes Cast",
            getCount("SELECT COUNT(*) FROM votes"),
            "vote",
            purple,
            25,
            180
        );

        createSummaryCard(
            dashboardPanel,
            "Total Elections",
            getCount("SELECT COUNT(*) FROM elections"),
            "calendar",
            orange,
            365,
            180
        );

        JLabel monitoringTitle = new JLabel("Election Monitoring");
        monitoringTitle.setFont(new Font("Arial", Font.BOLD, 19));
        monitoringTitle.setForeground(darkBlue);
        monitoringTitle.setBounds(25, 345, 350, 28);
        dashboardPanel.add(monitoringTitle);

        JLabel monitoringSubtitle = new JLabel(
            "Status and statistics for each election"
        );
        monitoringSubtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        monitoringSubtitle.setForeground(Color.GRAY);
        monitoringSubtitle.setBounds(25, 373, 400, 22);
        dashboardPanel.add(monitoringSubtitle);

        int electionCount = loadElectionCards(dashboardPanel);

        int rows = (electionCount + 1) / 2;

        int panelHeight = Math.max(
            500,
            410 + (rows * 205) + 20
        );

        dashboardPanel.setPreferredSize(
            new java.awt.Dimension(690, panelHeight)
        );

        JScrollPane scrollPane = new JScrollPane(dashboardPanel);
        scrollPane.setBounds(0, 95, 710, 505);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );
        scrollPane.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(background);

        contentPanel.add(scrollPane);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private String getCount(String query) {

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {

            if (rs.next()) {
                return String.valueOf(rs.getInt(1));
            }

        } catch (Exception e) {
            System.out.println(
                "Dashboard count error: " + e.getMessage()
            );
        }

        return "0";
    }

    private void createSummaryCard(
        JPanel parent,
        String title,
        String value,
        String iconName,
        Color cardColor,
        int x,
        int y
    ) {

        JPanel card = new JPanel();
        card.setLayout(null);
        card.setBackground(cardColor);
        card.setBounds(x, y, 300, 145);
        card.setBorder(new LineBorder(cardColor, 1));
        parent.add(card);

        JLabel iconLabel = new JLabel(
            new DashboardIcon(iconName, Color.WHITE, 30)
        );
        iconLabel.setBounds(20, 12, 40, 38);
        card.add(iconLabel);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 15));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(20, 62, 260, 25);
        card.add(titleLabel);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 27));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setBounds(20, 91, 260, 35);
        card.add(valueLabel);
    }

    private int loadElectionCards(JPanel parent) {

        String sql =
            "SELECT election_id, election_name, election_type, " +
            "status, start_datetime FROM elections " +
            "ORDER BY election_id DESC";

        int count = 0;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                int electionID = rs.getInt("election_id");
                String electionName = rs.getString("election_name");
                String electionType = rs.getString("election_type");
                String status = rs.getString("status");
                Timestamp startDate = rs.getTimestamp("start_datetime");

                int eligibleVoters = getEligibleVoters(
                    electionType,
                    startDate
                );

                int votesCast = getElectionVoteCount(electionID);

                int candidates = getElectionCandidateCount(electionID);

                int participants = getElectionParticipantCount(electionID);

                double participation = 0;

                if (eligibleVoters > 0) {
                    participation =
                        (participants * 100.0) / eligibleVoters;
                }

                int column = count % 2;
                int row = count / 2;

                int x = 25 + (column * 340);
                int y = 410 + (row * 205);

                createElectionCard(
                    parent,
                    electionName,
                    status,
                    eligibleVoters,
                    votesCast,
                    candidates,
                    participation,
                    x,
                    y
                );

                count++;
            }

        } catch (Exception e) {
            System.out.println(
                "Election monitoring error: " + e.getMessage()
            );
        }

        return count;
    }

    private int getEligibleVoters(
        String electionType,
        Timestamp startDate
    ) {

        if (startDate == null) {
            return 0;
        }

        String sql;

        if (electionType != null &&
            electionType.trim().equalsIgnoreCase("SK")) {

            sql =
                "SELECT COUNT(*) FROM voters " +
                "WHERE registered = 1 " +
                "AND birthdate IS NOT NULL " +
                "AND TIMESTAMPDIFF(YEAR, birthdate, DATE(?)) " +
                "BETWEEN 15 AND 30";

        } else {

            sql =
                "SELECT COUNT(*) FROM voters " +
                "WHERE registered = 1 " +
                "AND birthdate IS NOT NULL " +
                "AND TIMESTAMPDIFF(YEAR, birthdate, DATE(?)) >= 18";
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setTimestamp(1, startDate);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (Exception e) {
            System.out.println(
                "Eligible voter count error: " + e.getMessage()
            );
        }

        return 0;
    }

    private int getElectionVoteCount(int electionID) {

        String sql =
            "SELECT COUNT(*) FROM votes WHERE election_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, electionID);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (Exception e) {
            System.out.println(
                "Election vote count error: " + e.getMessage()
            );
        }

        return 0;
    }

    private int getElectionCandidateCount(int electionID) {

        String sql =
            "SELECT COUNT(*) FROM candidates c " +
            "INNER JOIN election_positions ep " +
            "ON c.position_id = ep.position_id " +
            "WHERE ep.election_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, electionID);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (Exception e) {
            System.out.println(
                "Election candidate count error: " + e.getMessage()
            );
        }

        return 0;
    }

    private int getElectionParticipantCount(int electionID) {

        String sql =
            "SELECT COUNT(DISTINCT voter_id) " +
            "FROM voter_election_status WHERE election_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, electionID);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (Exception e) {
            System.out.println(
                "Election participant count error: " + e.getMessage()
            );
        }

        return 0;
    }

    private void createElectionCard(
        JPanel parent,
        String electionName,
        String status,
        int eligibleVoters,
        int votesCast,
        int candidates,
        double participation,
        int x,
        int y
    ) {

        JPanel card = new JPanel();
        card.setLayout(null);
        card.setBackground(Color.WHITE);
        card.setBounds(x, y, 320, 190);
        card.setBorder(new LineBorder(new Color(220, 228, 238), 1));
        parent.add(card);

        JLabel nameLabel = new JLabel(electionName);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        nameLabel.setForeground(darkBlue);
        nameLabel.setBounds(12, 10, 200, 25);
        card.add(nameLabel);

        String displayStatus;
        Color statusColor;

        if ("ONGOING".equalsIgnoreCase(status)) {

            displayStatus = "ONGOING";
            statusColor = green;

        } else if ("ENDED".equalsIgnoreCase(status)) {

            displayStatus = "CLOSED";
            statusColor = Color.GRAY;

        } else {

            displayStatus = "UPCOMING";
            statusColor = orange;
        }

        JLabel statusLabel = new JLabel(displayStatus);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 10));
        statusLabel.setForeground(statusColor);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setBorder(
            new LineBorder(statusColor, 1)
        );
        statusLabel.setBounds(215, 10, 95, 23);
        card.add(statusLabel);

        card.add(createMetric(
            "Eligible Voters",
            eligibleVoters,
            12
        ));

        card.add(createMetric(
            "Votes Cast",
            votesCast,
            115
        ));

        card.add(createMetric(
            "Candidates",
            candidates,
            218
        ));

        JSeparator separator = new JSeparator();
        separator.setBounds(12, 115, 296, 1);
        card.add(separator);

        JLabel participationLabel = new JLabel("Voter Participation");
        participationLabel.setFont(new Font("Arial", Font.BOLD, 11));
        participationLabel.setForeground(darkBlue);
        participationLabel.setBounds(12, 125, 170, 20);
        card.add(participationLabel);

        String percentage = String.format(
            "%.1f%%",
            participation
        );

        JLabel percentageLabel = new JLabel(percentage);
        percentageLabel.setFont(new Font("Arial", Font.BOLD, 12));
        percentageLabel.setForeground(blue);
        percentageLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        percentageLabel.setBounds(220, 125, 88, 20);
        card.add(percentageLabel);

        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setValue(
            Math.min(100, (int) Math.round(participation))
        );
        progressBar.setStringPainted(false);
        progressBar.setForeground(blue);
        progressBar.setBackground(new Color(230, 236, 243));
        progressBar.setBorderPainted(false);
        progressBar.setBounds(12, 153, 296, 10);
        card.add(progressBar);
    }

    private JLabel createMetric(
        String title,
        int value,
        int x
    ) {

        JLabel label = new JLabel(
            "<html><div style='text-align:center;'>" +
            "<span style='font-size:16px; font-weight:bold;'>" +
            value +
            "</span><br>" +
            "<span style='font-size:9px;'>" +
            title +
            "</span></div></html>"
        );

        label.setForeground(darkBlue);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setBounds(x, 47, 90, 62);

        return label;
    }

    private void displayPanel(JPanel panel) {

        contentPanel.removeAll();

        panel.setBounds(0, 0, 710, 600);
        contentPanel.add(panel);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == btnDashboard) {

            showDashboard();

        } else if (e.getSource() == btnVoters) {

            displayPanel(new VoterManagementPanel());

        } else if (e.getSource() == btnCandidates) {

            displayPanel(new CandidatePanel());

        } else if (e.getSource() == btnElection) {

            displayPanel(new ElectionManagementPanel());

        } else if (e.getSource() == btnRecords) {

            displayPanel(new VoteRecordsPanel());

        } else if (e.getSource() == btnResults) {

            displayPanel(new ResultAnalyticsPanels());

        } else if (e.getSource() == btnLogout) {

            int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to log out?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {

                LoginPanel login = new LoginPanel();
                login.setVisible(true);
                this.dispose();
            }
        }
    }

    private static class DashboardIcon implements Icon {

        private String type;
        private Color color;
        private int size;

        public DashboardIcon(String type, Color color, int size) {
            this.type = type;
            this.color = color;
            this.size = size;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(
            java.awt.Component component,
            Graphics g,
            int x,
            int y
        ) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.translate(x, y);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(
                1.8f,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
            ));

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int w = size;
            int h = size;

            switch (type) {

                case "user":
                    g2.drawOval(w / 3, 2, w / 3, h / 3);
                    g2.drawArc(w / 6, h / 2, 2 * w / 3,
                        h / 2, 0, 180);
                    break;

                case "users":
                    g2.drawOval(w / 4, 2, w / 4, w / 4);
                    g2.drawOval(w / 2, 5, w / 4, w / 4);
                    g2.drawArc(0, h / 2, w / 2, h / 2, 0, 180);
                    g2.drawArc(w / 3, h / 2, w / 2, h / 2, 0, 180);
                    break;

                case "home":
                    int[] hx = {2, w / 2, w - 2};
                    int[] hy = {h / 2, 2, h / 2};
                    g2.drawPolyline(hx, hy, 3);
                    g2.drawRect(w / 5, h / 2, 3 * w / 5, h / 2 - 2);
                    g2.drawRect(2 * w / 5, 2 * h / 3, w / 5, h / 3);
                    break;

                case "calendar":
                    g2.drawRoundRect(2, 5, w - 4, h - 7, 4, 4);
                    g2.drawLine(2, h / 3, w - 2, h / 3);
                    g2.drawLine(w / 4, 2, w / 4, h / 4);
                    g2.drawLine(3 * w / 4, 2, 3 * w / 4, h / 4);
                    g2.drawLine(w / 3, h / 2, w / 3, h / 2);
                    g2.drawLine(2 * w / 3, h / 2, 2 * w / 3, h / 2);
                    break;

                case "clipboard":
                    g2.drawRoundRect(w / 5, h / 6, 3 * w / 5, 4 * h / 5, 3, 3);
                    g2.drawRoundRect(w / 3, 1, w / 3, h / 4, 3, 3);
                    g2.drawLine(w / 3, h / 2, 2 * w / 3, h / 2);
                    g2.drawLine(w / 3, 2 * h / 3, 2 * w / 3, 2 * h / 3);
                    break;

                case "chart":
                    g2.drawLine(2, h - 2, 2, 2);
                    g2.drawLine(2, h - 2, w - 2, h - 2);
                    g2.drawRect(w / 5, h / 2, w / 6, h / 3);
                    g2.drawRect(w / 2, h / 3, w / 6, h / 2);
                    g2.drawRect(4 * w / 5 - 3, h / 5, w / 6, 4 * h / 5 - 2);
                    break;

                case "vote":
                    g2.drawRoundRect(2, 2, w - 4, h - 4, 4, 4);
                    g2.drawLine(w / 5, h / 2, 2 * w / 5, 2 * h / 3);
                    g2.drawLine(2 * w / 5, 2 * h / 3, 4 * w / 5, h / 3);
                    break;

                case "logout":
                    g2.drawRoundRect(w / 2, 2, w / 2 - 2, h - 4, 3, 3);
                    g2.drawLine(2, h / 2, 3 * w / 4, h / 2);
                    g2.drawLine(w / 2, h / 4, 3 * w / 4, h / 2);
                    g2.drawLine(w / 2, 3 * h / 4, 3 * w / 4, h / 2);
                    break;
            }

            g2.dispose();
        }
    }
}