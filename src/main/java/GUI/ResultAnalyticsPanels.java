package GUI;

import Database.DBConnection;
import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ResultAnalyticsPanels extends JPanel implements ActionListener {

    private CardLayout cardLayout;
    private JPanel resultsPanel, analyticsPanel, barChartPanel,
            pieChartPanel, summaryPanel, rankingPanel;

    private JComboBox<ElectionOption> electionComboBox;
    private JComboBox<String> positionComboBox;

    private JLabel summaryVotesLabel, leadingCandidateLabel,
            analyticsVotersLabel, analyticsVotesLabel,
            analyticsTurnoutLabel, rankingTitleLabel,
            selectedElectionLabel;

    private JTable rankingTable;
    private DefaultTableModel rankingModel;

    private JButton showAnalyticsButton, backButton,
            refreshResultsButton, refreshAnalyticsButton;

    private Color darkBlue = new Color(25, 75, 125);
    private Color blue = new Color(40, 125, 220);
    private Color green = new Color(35, 165, 100);
    private Color lightBlue = new Color(240, 246, 252);
    private Color borderBlue = new Color(190, 215, 240);

    private List<String[]> candidateResults = new ArrayList<>();
    private List<String> positions = new ArrayList<>();

    private int totalRegisteredVoters = 0;
    private int totalVotersWhoVoted = 0;

    private boolean updatingElectionCombo = false;
    private boolean updatingPositionCombo = false;

    public ResultAnalyticsPanels() {

        setLayout(new CardLayout());
        setBackground(lightBlue);
        setPreferredSize(new Dimension(690, 510));

        cardLayout = (CardLayout) getLayout();

        createResultsPanel();
        createAnalyticsPanel();

        add(resultsPanel, "RESULTS");
        add(analyticsPanel, "ANALYTICS");

        loadElections(false);

        cardLayout.show(this, "RESULTS");
    }

    private static class ElectionOption {

        private int electionID;
        private String electionName;

        public ElectionOption(int electionID, String electionName) {
            this.electionID = electionID;
            this.electionName = electionName;
        }

        public int getElectionID() {
            return electionID;
        }

        @Override
        public String toString() {
            return electionName;
        }
    }

    private int getSelectedElectionID() {

        ElectionOption selected =
                (ElectionOption) electionComboBox.getSelectedItem();

        if (selected == null) {
            return -1;
        }

        return selected.getElectionID();
    }

    private String getSelectedElectionName() {

        ElectionOption selected =
                (ElectionOption) electionComboBox.getSelectedItem();

        return selected == null ? "No election selected"
                : selected.toString();
    }

    private void loadElections(boolean preserveSelection) {

        int previousElectionID = getSelectedElectionID();

        updatingElectionCombo = true;
        electionComboBox.removeAllItems();

        String sql =
                "SELECT election_id, election_name " +
                "FROM elections " +
                "ORDER BY start_datetime DESC";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Could not connect to the database.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            try (PreparedStatement pst = con.prepareStatement(sql);
                 ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    electionComboBox.addItem(
                            new ElectionOption(
                                    rs.getInt("election_id"),
                                    rs.getString("election_name")
                            )
                    );
                }
            }

            if (preserveSelection && previousElectionID != -1) {

                for (int i = 0;
                     i < electionComboBox.getItemCount(); i++) {

                    ElectionOption option =
                            electionComboBox.getItemAt(i);

                    if (option.getElectionID() == previousElectionID) {
                        electionComboBox.setSelectedIndex(i);
                        break;
                    }
                }
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load elections.\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } finally {
            updatingElectionCombo = false;
        }

        if (electionComboBox.getItemCount() == 0) {

            clearResults();
            clearAnalytics();

            updatingPositionCombo = true;
            positionComboBox.removeAllItems();
            updatingPositionCombo = false;

            selectedElectionLabel.setText("Selected Election: None");

            return;
        }

        loadPositions();
        updateSelectedElectionLabel();
        loadResults();
        updateAnalytics();
    }

    private void updateSelectedElectionLabel() {

        selectedElectionLabel.setText(
                "Selected Election: " + getSelectedElectionName()
        );
    }

    private void createResultsPanel() {

        resultsPanel = new JPanel(null);
        resultsPanel.setBackground(lightBlue);

        JLabel titleLabel = new JLabel("ELECTION RESULTS");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(darkBlue);
        titleLabel.setBounds(20, 10, 500, 32);
        resultsPanel.add(titleLabel);

        JLabel subtitleLabel = new JLabel(
                "View results for a specific election"
        );
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitleLabel.setForeground(Color.GRAY);
        subtitleLabel.setBounds(20, 42, 550, 22);
        resultsPanel.add(subtitleLabel);

        JLabel electionLabel = new JLabel("Select Election:");
        electionLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        electionLabel.setBounds(20, 70, 100, 28);
        resultsPanel.add(electionLabel);

        electionComboBox = new JComboBox<>();
        electionComboBox.setFont(new Font("Arial", Font.PLAIN, 12));
        electionComboBox.setBounds(120, 70, 240, 28);
        electionComboBox.addActionListener(this);
        resultsPanel.add(electionComboBox);

        JLabel positionLabel = new JLabel("Position:");
        positionLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        positionLabel.setBounds(375, 70, 65, 28);
        resultsPanel.add(positionLabel);

        positionComboBox = new JComboBox<>();
        positionComboBox.setFont(new Font("Arial", Font.PLAIN, 12));
        positionComboBox.setBounds(440, 70, 230, 28);
        positionComboBox.addActionListener(this);
        resultsPanel.add(positionComboBox);

        summaryPanel = new JPanel(null);
        summaryPanel.setBackground(Color.WHITE);
        summaryPanel.setBorder(new LineBorder(borderBlue, 1));
        summaryPanel.setBounds(20, 108, 650, 65);
        resultsPanel.add(summaryPanel);

        JLabel summaryHeading = new JLabel("RESULTS SUMMARY");
        summaryHeading.setFont(new Font("Arial", Font.BOLD, 12));
        summaryHeading.setForeground(darkBlue);
        summaryHeading.setBounds(10, 5, 200, 20);
        summaryPanel.add(summaryHeading);

        JLabel totalVotesText = new JLabel("Total votes:");
        totalVotesText.setFont(new Font("Arial", Font.PLAIN, 11));
        totalVotesText.setBounds(10, 32, 80, 20);
        summaryPanel.add(totalVotesText);

        summaryVotesLabel = new JLabel("0 votes");
        summaryVotesLabel.setFont(new Font("Arial", Font.BOLD, 13));
        summaryVotesLabel.setForeground(blue);
        summaryVotesLabel.setBounds(85, 32, 100, 20);
        summaryPanel.add(summaryVotesLabel);

        leadingCandidateLabel = new JLabel("Leading candidate: None");
        leadingCandidateLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        leadingCandidateLabel.setBounds(220, 32, 410, 20);
        summaryPanel.add(leadingCandidateLabel);

        barChartPanel = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(darkBlue);
                g2.setFont(new Font("Arial", Font.BOLD, 13));
                g2.drawString("VOTES PER CANDIDATE", 12, 22);

                int chartLeft = 30;
                int chartRight = getWidth() - 12;
                int chartTop = 45;
                int chartBottom = getHeight() - 35;
                int chartHeight = chartBottom - chartTop;

                int maxVotes = 1;

                for (String[] candidate : candidateResults) {
                    int votes = Integer.parseInt(candidate[4]);
                    maxVotes = Math.max(maxVotes, votes);
                }

                for (int i = 0; i <= 4; i++) {

                    int y = chartTop + i * chartHeight / 4;

                    g2.setColor(new Color(225, 235, 245));
                    g2.drawLine(chartLeft, y, chartRight, y);
                }

                if (candidateResults.isEmpty()) {

                    g2.setColor(Color.GRAY);
                    g2.drawString(
                            "No candidate results available.",
                            15, 70
                    );

                    g2.dispose();
                    return;
                }

                int count = candidateResults.size();

                int slotWidth = Math.max(
                        1, (chartRight - chartLeft) / count
                );

                int barWidth = Math.max(
                        5, Math.min(20, slotWidth - 5)
                );

                String firstParty = candidateResults.get(0)[3];

                for (int i = 0; i < count; i++) {

                    String[] candidate = candidateResults.get(i);
                    int votes = Integer.parseInt(candidate[4]);

                    int barHeight = votes * chartHeight / maxVotes;

                    int x = chartLeft + i * slotWidth
                            + (slotWidth - barWidth) / 2;

                    int y = chartBottom - barHeight;

                    if (candidate[3].equalsIgnoreCase(firstParty)) {
                        g2.setColor(blue);
                    } else {
                        g2.setColor(green);
                    }

                    g2.fillRect(x, y, barWidth, barHeight);

                    g2.setColor(darkBlue);
                    g2.setFont(new Font("Arial", Font.BOLD, 9));

                    g2.drawString(
                            String.valueOf(votes),
                            x,
                            Math.max(chartTop + 10, y - 3)
                    );

                    g2.setFont(new Font("Arial", Font.PLAIN, 8));

                    g2.drawString(
                            candidate[0],
                            x - 3,
                            chartBottom + 15
                    );
                }

                g2.dispose();
            }
        };

        barChartPanel.setLayout(null);
        barChartPanel.setBackground(Color.WHITE);
        barChartPanel.setBorder(new LineBorder(borderBlue, 1));
        barChartPanel.setBounds(20, 183, 315, 270);
        resultsPanel.add(barChartPanel);

        rankingPanel = new JPanel(null);
        rankingPanel.setBackground(Color.WHITE);
        rankingPanel.setBorder(new LineBorder(borderBlue, 1));
        rankingPanel.setBounds(345, 183, 325, 270);
        resultsPanel.add(rankingPanel);

        rankingTitleLabel = new JLabel("CANDIDATE RANKINGS");
        rankingTitleLabel.setFont(new Font("Arial", Font.BOLD, 13));
        rankingTitleLabel.setForeground(darkBlue);
        rankingTitleLabel.setBounds(8, 5, 310, 22);
        rankingPanel.add(rankingTitleLabel);

        String[] columns = {
            "Rank", "ID", "Candidate", "Party List", "Votes"
        };

        rankingModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        rankingTable = new JTable(rankingModel);
        rankingTable.setFont(new Font("Arial", Font.PLAIN, 10));
        rankingTable.setRowHeight(22);

        rankingTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 10)
        );

        rankingTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        rankingTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        rankingTable.getColumnModel().getColumn(1).setPreferredWidth(45);
        rankingTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        rankingTable.getColumnModel().getColumn(3).setPreferredWidth(90);
        rankingTable.getColumnModel().getColumn(4).setPreferredWidth(50);

        JScrollPane rankingScrollPane = new JScrollPane(rankingTable);
        rankingScrollPane.setBounds(5, 30, 313, 230);
        rankingPanel.add(rankingScrollPane);

        refreshResultsButton = new JButton("REFRESH RESULTS");
        refreshResultsButton.setFont(new Font("Arial", Font.BOLD, 11));
        refreshResultsButton.setForeground(Color.WHITE);
        refreshResultsButton.setBackground(blue);
        refreshResultsButton.setFocusPainted(false);
        refreshResultsButton.setBounds(20, 465, 180, 32);
        refreshResultsButton.addActionListener(this);
        resultsPanel.add(refreshResultsButton);

        showAnalyticsButton = new JButton("SHOW ANALYTICS");
        showAnalyticsButton.setFont(new Font("Arial", Font.BOLD, 11));
        showAnalyticsButton.setForeground(Color.WHITE);
        showAnalyticsButton.setBackground(green);
        showAnalyticsButton.setFocusPainted(false);
        showAnalyticsButton.setBounds(470, 465, 200, 32);
        showAnalyticsButton.addActionListener(this);
        resultsPanel.add(showAnalyticsButton);
    }

    private void loadPositions() {

        positions.clear();

        updatingPositionCombo = true;
        positionComboBox.removeAllItems();

        int electionID = getSelectedElectionID();

        if (electionID == -1) {
            updatingPositionCombo = false;
            return;
        }

        String sql =
                "SELECT position_name " +
                "FROM election_positions " +
                "WHERE election_id = ? " +
                "ORDER BY position_id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Could not connect to the database.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            try (PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setInt(1, electionID);

                try (ResultSet rs = pst.executeQuery()) {

                    while (rs.next()) {

                        String positionName =
                                rs.getString("position_name");

                        positions.add(positionName);
                        positionComboBox.addItem(positionName);
                    }
                }
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load election positions.\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } finally {
            updatingPositionCombo = false;
        }
    }

    private void loadResults() {

        candidateResults.clear();
        rankingModel.setRowCount(0);

        int electionID = getSelectedElectionID();

        String selectedPosition =
                (String) positionComboBox.getSelectedItem();

        if (electionID == -1 || selectedPosition == null) {

            clearResultSummary();
            barChartPanel.repaint();
            return;
        }

        String sql =
                "SELECT c.candidate_id, c.name, c.party, " +
                "ep.position_name, COUNT(v.vote_id) AS total_votes " +
                "FROM election_positions ep " +
                "INNER JOIN candidates c " +
                "ON ep.position_id = c.position_id " +
                "LEFT JOIN votes v " +
                "ON c.candidate_id = v.candidate_id " +
                "AND v.election_id = ep.election_id " +
                "WHERE ep.election_id = ? " +
                "AND ep.position_name = ? " +
                "GROUP BY c.candidate_id, c.name, c.party, ep.position_name " +
                "ORDER BY total_votes DESC, c.candidate_id ASC";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Could not connect to the database.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            try (PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setInt(1, electionID);
                pst.setString(2, selectedPosition);

                try (ResultSet rs = pst.executeQuery()) {

                    int rank = 1;
                    int totalPositionVotes = 0;
                    String leadingCandidate = "None";
                    int highestVotes = -1;

                    while (rs.next()) {

                        String candidateID =
                                rs.getString("candidate_id");

                        String candidateName =
                                rs.getString("name");

                        String party =
                                rs.getString("party");

                        String position =
                                rs.getString("position_name");

                        int votes = rs.getInt("total_votes");

                        totalPositionVotes += votes;

                        if (votes > highestVotes) {
                            highestVotes = votes;
                            leadingCandidate = candidateName;
                        }

                        candidateResults.add(new String[]{
                            candidateID,
                            candidateName,
                            position,
                            party,
                            String.valueOf(votes)
                        });

                        rankingModel.addRow(new Object[]{
                            rank,
                            candidateID,
                            candidateName,
                            party,
                            votes
                        });

                        rank++;
                    }

                    summaryVotesLabel.setText(
                            totalPositionVotes + " votes"
                    );

                    if (candidateResults.isEmpty()) {

                        leadingCandidateLabel.setText(
                                "Leading candidate: None"
                        );

                    } else if (highestVotes > 0) {

                        leadingCandidateLabel.setText(
                                "Leading: " + leadingCandidate
                        );

                    } else {

                        leadingCandidateLabel.setText(
                                "Leading candidate: No votes yet"
                        );
                    }

                    rankingTitleLabel.setText(
                            "RANKINGS - " + selectedPosition.toUpperCase()
                    );

                    barChartPanel.repaint();
                }
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load election results.\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void clearResultSummary() {

        summaryVotesLabel.setText("0 votes");
        leadingCandidateLabel.setText("Leading candidate: None");
        rankingTitleLabel.setText("CANDIDATE RANKINGS");
    }

    private void clearResults() {

        candidateResults.clear();

        if (rankingModel != null) {
            rankingModel.setRowCount(0);
        }

        if (summaryVotesLabel != null) {
            clearResultSummary();
        }

        if (barChartPanel != null) {
            barChartPanel.repaint();
        }
    }

    private void createAnalyticsPanel() {

        analyticsPanel = new JPanel(null);
        analyticsPanel.setBackground(lightBlue);

        JLabel titleLabel = new JLabel("ELECTION ANALYTICS");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(darkBlue);
        titleLabel.setBounds(20, 10, 500, 32);
        analyticsPanel.add(titleLabel);

        JLabel subtitleLabel = new JLabel(
                "Voter participation for the selected election"
        );
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitleLabel.setForeground(Color.GRAY);
        subtitleLabel.setBounds(20, 42, 550, 22);
        analyticsPanel.add(subtitleLabel);

        selectedElectionLabel = new JLabel("Selected Election: None");
        selectedElectionLabel.setFont(new Font("Arial", Font.BOLD, 12));
        selectedElectionLabel.setForeground(darkBlue);
        selectedElectionLabel.setBounds(20, 70, 630, 25);
        analyticsPanel.add(selectedElectionLabel);

        JPanel analyticsSummaryPanel = new JPanel(null);
        analyticsSummaryPanel.setBackground(Color.WHITE);
        analyticsSummaryPanel.setBorder(
                new LineBorder(borderBlue, 1)
        );
        analyticsSummaryPanel.setBounds(20, 100, 650, 75);
        analyticsPanel.add(analyticsSummaryPanel);

        addAnalyticsValue(
                analyticsSummaryPanel,
                "TOTAL ELIGIBLE VOTERS",
                "0",
                10,
                8
        );

        addAnalyticsValue(
                analyticsSummaryPanel,
                "VOTERS WHO VOTED",
                "0",
                230,
                8
        );

        addAnalyticsValue(
                analyticsSummaryPanel,
                "TURNOUT RATE",
                "0%",
                440,
                8
        );

        pieChartPanel = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(darkBlue);
                g2.setFont(new Font("Arial", Font.BOLD, 14));
                g2.drawString("VOTER TURNOUT", 15, 25);

                int total = totalRegisteredVoters;

                int voted = Math.min(
                        total,
                        Math.max(0, totalVotersWhoVoted)
                );

                int notVoted = Math.max(0, total - voted);

                int x = 45;
                int y = 40;
                int size = Math.min(205, getHeight() - 60);

                if (total > 0) {

                    int votedAngle = (int) Math.round(
                            voted * 360.0 / total
                    );

                    int notVotedAngle = 360 - votedAngle;

                    g2.setColor(green);
                    g2.fillArc(
                            x, y, size, size,
                            90, -votedAngle
                    );

                    g2.setColor(new Color(220, 230, 240));
                    g2.fillArc(
                            x, y, size, size,
                            90 - votedAngle, -notVotedAngle
                    );

                } else {

                    g2.setColor(Color.GRAY);
                    g2.drawString(
                            "No eligible registered voters available.",
                            20, 65
                    );
                }

                int legendX = 290;

                g2.setFont(new Font("Arial", Font.PLAIN, 13));

                g2.setColor(green);
                g2.fillRect(legendX, 75, 16, 16);

                g2.setColor(darkBlue);
                g2.drawString(
                        "Voters who voted: " + totalVotersWhoVoted,
                        legendX + 25, 88
                );

                g2.setColor(new Color(220, 230, 240));
                g2.fillRect(legendX, 115, 16, 16);

                g2.setColor(darkBlue);
                g2.drawString(
                        "Voters who did not vote: " + notVoted,
                        legendX + 25, 128
                );

                double rate = totalRegisteredVoters > 0
                        ? totalVotersWhoVoted * 100.0
                        / totalRegisteredVoters
                        : 0;

                g2.setFont(new Font("Arial", Font.BOLD, 15));

                g2.drawString(
                        String.format("Turnout: %.2f%%", rate),
                        legendX, 170
                );

                g2.dispose();
            }
        };

        pieChartPanel.setLayout(null);
        pieChartPanel.setBackground(Color.WHITE);
        pieChartPanel.setBorder(new LineBorder(borderBlue, 1));
        pieChartPanel.setBounds(20, 190, 650, 260);
        analyticsPanel.add(pieChartPanel);

        backButton = new JButton("BACK TO RESULTS");
        backButton.setFont(new Font("Arial", Font.BOLD, 11));
        backButton.setForeground(darkBlue);
        backButton.setBackground(new Color(207, 229, 252));
        backButton.setFocusPainted(false);
        backButton.setBounds(20, 465, 180, 32);
        backButton.addActionListener(this);
        analyticsPanel.add(backButton);

        refreshAnalyticsButton = new JButton("REFRESH ANALYTICS");
        refreshAnalyticsButton.setFont(new Font("Arial", Font.BOLD, 11));
        refreshAnalyticsButton.setForeground(Color.WHITE);
        refreshAnalyticsButton.setBackground(blue);
        refreshAnalyticsButton.setFocusPainted(false);
        refreshAnalyticsButton.setBounds(450, 465, 220, 32);
        refreshAnalyticsButton.addActionListener(this);
        analyticsPanel.add(refreshAnalyticsButton);
    }

    private void addAnalyticsValue(
            JPanel panel,
            String title,
            String value,
            int x,
            int y
    ) {

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        titleLabel.setForeground(Color.GRAY);
        titleLabel.setBounds(x, y, 200, 18);
        panel.add(titleLabel);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 22));
        valueLabel.setForeground(darkBlue);
        valueLabel.setBounds(x, y + 22, 190, 30);
        panel.add(valueLabel);

        if (title.equals("TOTAL ELIGIBLE VOTERS")) {
            analyticsVotersLabel = valueLabel;
        } else if (title.equals("VOTERS WHO VOTED")) {
            analyticsVotesLabel = valueLabel;
        } else if (title.equals("TURNOUT RATE")) {
            analyticsTurnoutLabel = valueLabel;
        }
    }

    private void updateAnalytics() {

        int electionID = getSelectedElectionID();

        if (electionID == -1) {
            clearAnalytics();
            return;
        }

        totalRegisteredVoters = 0;
        totalVotersWhoVoted = 0;

        String eligibilityCondition =
                "v.registered = 1 " +
                "AND v.birthdate IS NOT NULL " +
                "AND (" +
                "(UPPER(TRIM(e.election_type)) = 'SK' " +
                "AND TIMESTAMPDIFF(YEAR, v.birthdate, " +
                "DATE(e.start_datetime)) BETWEEN 15 AND 30) " +
                "OR " +
                "(UPPER(TRIM(e.election_type)) <> 'SK' " +
                "AND TIMESTAMPDIFF(YEAR, v.birthdate, " +
                "DATE(e.start_datetime)) >= 18)" +
                ")";

        String votersSQL =
                "SELECT COUNT(DISTINCT v.voter_id) AS total " +
                "FROM voters v " +
                "INNER JOIN elections e ON e.election_id = ? " +
                "WHERE " + eligibilityCondition;

        String votedSQL =
                "SELECT COUNT(DISTINCT v.voter_id) AS total " +
                "FROM voters v " +
                "INNER JOIN elections e ON e.election_id = ? " +
                "INNER JOIN votes vt " +
                "ON vt.voter_id = v.voter_id " +
                "AND vt.election_id = e.election_id " +
                "WHERE " + eligibilityCondition;

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Could not connect to the database.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            try (PreparedStatement pst =
                    con.prepareStatement(votersSQL)) {

                pst.setInt(1, electionID);

                try (ResultSet rs = pst.executeQuery()) {

                    if (rs.next()) {
                        totalRegisteredVoters = rs.getInt("total");
                    }
                }
            }

            try (PreparedStatement pst =
                    con.prepareStatement(votedSQL)) {

                pst.setInt(1, electionID);

                try (ResultSet rs = pst.executeQuery()) {

                    if (rs.next()) {
                        totalVotersWhoVoted = rs.getInt("total");
                    }
                }
            }

            double turnout = 0;

            if (totalRegisteredVoters > 0) {

                turnout = totalVotersWhoVoted * 100.0
                        / totalRegisteredVoters;
            }

            analyticsVotersLabel.setText(
                    String.valueOf(totalRegisteredVoters)
            );

            analyticsVotesLabel.setText(
                    String.valueOf(totalVotersWhoVoted)
            );

            analyticsTurnoutLabel.setText(
                    String.format("%.2f%%", turnout)
            );

            selectedElectionLabel.setText(
                    "Selected Election: " + getSelectedElectionName()
            );

            pieChartPanel.repaint();

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load election analytics.\n"
                    + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void clearAnalytics() {

        totalRegisteredVoters = 0;
        totalVotersWhoVoted = 0;

        if (analyticsVotersLabel != null) {
            analyticsVotersLabel.setText("0");
        }

        if (analyticsVotesLabel != null) {
            analyticsVotesLabel.setText("0");
        }

        if (analyticsTurnoutLabel != null) {
            analyticsTurnoutLabel.setText("0%");
        }

        if (selectedElectionLabel != null) {
            selectedElectionLabel.setText("Selected Election: None");
        }

        if (pieChartPanel != null) {
            pieChartPanel.repaint();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == electionComboBox) {

            if (!updatingElectionCombo
                    && electionComboBox.getSelectedItem() != null) {

                loadPositions();
                updateSelectedElectionLabel();
                loadResults();
                updateAnalytics();
            }

        } else if (e.getSource() == positionComboBox) {

            if (!updatingPositionCombo) {
                loadResults();
            }

        } else if (e.getSource() == showAnalyticsButton) {

            updateAnalytics();
            cardLayout.show(this, "ANALYTICS");

        } else if (e.getSource() == backButton) {

            loadResults();
            cardLayout.show(this, "RESULTS");

        } else if (e.getSource() == refreshResultsButton) {

            loadElections(true);

            JOptionPane.showMessageDialog(
                    this,
                    "Election results refreshed."
            );

        } else if (e.getSource() == refreshAnalyticsButton) {

            loadElections(true);

            JOptionPane.showMessageDialog(
                    this,
                    "Election analytics refreshed."
            );
        }
    }
}
