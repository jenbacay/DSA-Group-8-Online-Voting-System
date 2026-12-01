package GUI;

import Database.DBConnection;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.*;
import javax.swing.border.LineBorder;

public class VotingConfirmation extends JFrame implements ActionListener {

    private String voterName;
    private String voterID;
    private int electionID;
    private String electionName;

    private List<String> candidateIDs;
    private List<String> selectedCandidates;

    private Runnable completionAction;

    private JPanel mainPanel;
    private JPanel headerPanel;
    private JPanel candidatePanel;

    private JLabel titleLabel;
    private JLabel electionLabel;
    private JLabel voterLabel;
    private JLabel instructionLabel;
    private JLabel dateLabel;

    private JButton confirmButton;
    private JButton cancelButton;

    private boolean voteSubmitted = false;

    private Color darkBlue = new Color(15, 61, 120);
    private Color blue = new Color(18, 130, 220);
    private Color backgroundColor = new Color(240, 246, 252);

    public VotingConfirmation(
            String voterName,
            String voterID,
            int electionID,
            String electionName,
            List<String> candidateIDs,
            List<String> selectedCandidates,
            Runnable completionAction) {

        this.voterName = voterName;
        this.voterID = voterID;
        this.electionID = electionID;
        this.electionName = electionName;
        this.candidateIDs = candidateIDs;
        this.selectedCandidates = selectedCandidates;
        this.completionAction = completionAction;

        setTitle("Confirm Your Vote");
        setSize(670, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        mainPanel = new JPanel(null);
        mainPanel.setBackground(backgroundColor);

        headerPanel = new JPanel(null);
        headerPanel.setBackground(darkBlue);
        headerPanel.setBounds(0, 0, 670, 115);

        titleLabel = new JLabel("VOTING CONFIRMATION");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(30, 20, 600, 35);
        headerPanel.add(titleLabel);

        electionLabel = new JLabel("Election: " + electionName);
        electionLabel.setFont(new Font("Arial", Font.PLAIN, 15));
        electionLabel.setForeground(Color.WHITE);
        electionLabel.setBounds(30, 62, 600, 25);
        headerPanel.add(electionLabel);

        voterLabel = new JLabel(
                "Voter: " + voterName + " | Voter ID: " + voterID
        );
        voterLabel.setFont(new Font("Arial", Font.BOLD, 14));
        voterLabel.setForeground(darkBlue);
        voterLabel.setBounds(30, 130, 600, 25);

        instructionLabel = new JLabel(
                "Please review your selected candidates before confirming."
        );
        instructionLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        instructionLabel.setForeground(new Color(80, 80, 80));
        instructionLabel.setBounds(30, 165, 600, 25);

        candidatePanel = new JPanel(null);
        candidatePanel.setBackground(Color.WHITE);
        candidatePanel.setBorder(
                new LineBorder(new Color(210, 220, 230), 1)
        );

        int y = 15;

        for (int i = 0; i < selectedCandidates.size(); i++) {

            JLabel candidateLabel = new JLabel(
                    (i + 1) + ". " + selectedCandidates.get(i)
            );

            candidateLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            candidateLabel.setForeground(darkBlue);
            candidateLabel.setBounds(20, y, 570, 30);

            candidatePanel.add(candidateLabel);
            y += 40;
        }

        candidatePanel.setPreferredSize(
                new java.awt.Dimension(590, Math.max(y + 15, 80))
        );

        JScrollPane scrollPane = new JScrollPane(candidatePanel);
        scrollPane.setBounds(30, 205, 595, 300);
        scrollPane.setBorder(
                new LineBorder(new Color(210, 220, 230), 1)
        );
        scrollPane.getVerticalScrollBar().setUnitIncrement(15);

        dateLabel = new JLabel(
                "Date & Time: Will be recorded after confirmation."
        );
        dateLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        dateLabel.setForeground(Color.GRAY);
        dateLabel.setBounds(30, 520, 595, 25);

        confirmButton = new JButton("CONFIRM VOTE");
        confirmButton.setBounds(335, 560, 145, 40);
        confirmButton.setBackground(blue);
        confirmButton.setForeground(Color.WHITE);
        confirmButton.setFont(new Font("Arial", Font.BOLD, 13));
        confirmButton.setFocusPainted(false);
        confirmButton.setBorderPainted(false);
        confirmButton.setCursor(
                new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR)
        );
        confirmButton.addActionListener(this);

        cancelButton = new JButton("CANCEL");
        cancelButton.setBounds(490, 560, 135, 40);
        cancelButton.setBackground(new Color(230, 235, 240));
        cancelButton.setForeground(darkBlue);
        cancelButton.setFont(new Font("Arial", Font.BOLD, 13));
        cancelButton.setFocusPainted(false);
        cancelButton.setBorderPainted(false);
        cancelButton.setCursor(
                new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR)
        );
        cancelButton.addActionListener(this);

        mainPanel.add(headerPanel);
        mainPanel.add(voterLabel);
        mainPanel.add(instructionLabel);
        mainPanel.add(scrollPane);
        mainPanel.add(dateLabel);
        mainPanel.add(confirmButton);
        mainPanel.add(cancelButton);

        add(mainPanel);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == confirmButton) {

            if (voteSubmitted) {

                dispose();

                if (completionAction != null) {
                    completionAction.run();
                }

                return;
            }

            if (candidateIDs == null || candidateIDs.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "No candidates were selected.",
                        "Invalid Vote",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to submit your vote?\n"
                    + "You cannot change it after confirmation.",
                    "Confirm Vote",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (choice == JOptionPane.YES_OPTION) {
                saveVotes();
            }

        } else if (e.getSource() == cancelButton) {

            dispose();
        }
    }

    private void saveVotes() {

        Connection con = null;

        confirmButton.setEnabled(false);

        try {

            con = DBConnection.getConnection();

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            con.setAutoCommit(false);

            String electionQuery =
                    "SELECT status, election_type, start_datetime, end_datetime "
                    + "FROM elections WHERE election_id = ? FOR UPDATE";

            String electionType;
            Timestamp startTimestamp;
            Timestamp endTimestamp;

            try (PreparedStatement pst =
                    con.prepareStatement(electionQuery)) {

                pst.setInt(1, electionID);

                try (ResultSet rs = pst.executeQuery()) {

                    if (!rs.next()) {

                        con.rollback();

                        JOptionPane.showMessageDialog(
                                this,
                                "The selected election could not be found.",
                                "Election Not Found",
                                JOptionPane.ERROR_MESSAGE
                        );

                        return;
                    }

                    String status = rs.getString("status");

                    electionType = rs.getString("election_type");
                    startTimestamp = rs.getTimestamp("start_datetime");
                    endTimestamp = rs.getTimestamp("end_datetime");

                    LocalDateTime now = LocalDateTime.now();

                    boolean isOpen =
                            "ONGOING".equalsIgnoreCase(status)
                            && startTimestamp != null
                            && endTimestamp != null
                            && !now.isBefore(
                                    startTimestamp.toLocalDateTime()
                            )
                            && now.isBefore(
                                    endTimestamp.toLocalDateTime()
                            );

                    if (!isOpen) {

                        con.rollback();

                        JOptionPane.showMessageDialog(
                                this,
                                "This election is no longer open for voting.",
                                "Voting Closed",
                                JOptionPane.WARNING_MESSAGE
                        );

                        return;
                    }
                }
            }

            if (electionType == null || startTimestamp == null) {

                con.rollback();

                JOptionPane.showMessageDialog(
                        this,
                        "Election eligibility information is incomplete.",
                        "Eligibility Error",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            String voterQuery =
                    "SELECT birthdate FROM voters "
                    + "WHERE voter_id = ? FOR UPDATE";

            try (PreparedStatement pst =
                    con.prepareStatement(voterQuery)) {

                pst.setString(1, voterID);

                try (ResultSet rs = pst.executeQuery()) {

                    if (!rs.next()) {

                        con.rollback();

                        JOptionPane.showMessageDialog(
                                this,
                                "Voter record could not be found.",
                                "Voter Not Found",
                                JOptionPane.ERROR_MESSAGE
                        );

                        return;
                    }

                    java.sql.Date birthdate = rs.getDate("birthdate");

                    if (birthdate == null) {

                        con.rollback();

                        JOptionPane.showMessageDialog(
                                this,
                                "Your birthdate is not registered. "
                                + "Please contact the election administrator.",
                                "Eligibility Error",
                                JOptionPane.WARNING_MESSAGE
                        );

                        return;
                    }

                    LocalDate birthDate = birthdate.toLocalDate();

                    LocalDate electionDate =
                            startTimestamp.toLocalDateTime().toLocalDate();

                    if (birthDate.isAfter(electionDate)) {

                        con.rollback();

                        JOptionPane.showMessageDialog(
                                this,
                                "Your registered birthdate is invalid.",
                                "Eligibility Error",
                                JOptionPane.WARNING_MESSAGE
                        );

                        return;
                    }

                    int age = Period.between(
                            birthDate,
                            electionDate
                    ).getYears();

                    String type = electionType.trim().toUpperCase();

                    boolean eligible = false;

                    if (type.contains("SK")) {

                        eligible = age >= 15 && age <= 30;

                    } else if (type.contains("BARANGAY")
                            || type.contains("LOCAL")
                            || type.contains("NATIONAL")) {

                        eligible = age >= 18;
                    }

                    if (!eligible) {

                        con.rollback();

                        String message;

                        if (type.contains("SK")) {

                            message = "You are not eligible for this SK election. "
                                    + "The required age is 15 to 30 years old "
                                    + "on the election start date.";

                        } else if (type.contains("BARANGAY")
                                || type.contains("LOCAL")
                                || type.contains("NATIONAL")) {

                            message = "You are not eligible for this election. "
                                    + "You must be at least 18 years old "
                                    + "on the election start date.";

                        } else {

                            message = "The election type could not be verified.";
                        }

                        JOptionPane.showMessageDialog(
                                this,
                                message,
                                "Voting Eligibility",
                                JOptionPane.WARNING_MESSAGE
                        );

                        return;
                    }
                }
            }

            String duplicateQuery =
                    "SELECT COUNT(*) FROM voter_election_status "
                    + "WHERE voter_id = ? AND election_id = ?";

            try (PreparedStatement pst =
                    con.prepareStatement(duplicateQuery)) {

                pst.setString(1, voterID);
                pst.setInt(2, electionID);

                try (ResultSet rs = pst.executeQuery()) {

                    if (rs.next() && rs.getInt(1) > 0) {

                        con.rollback();

                        JOptionPane.showMessageDialog(
                                this,
                                "You have already voted in this election.",
                                "Already Voted",
                                JOptionPane.WARNING_MESSAGE
                        );

                        return;
                    }
                }
            }

            Set<String> uniqueCandidates = new HashSet<>();
            Map<Integer, Integer> positionCounts = new HashMap<>();

            String candidateQuery =
                    "SELECT ep.position_id, ep.max_selections "
                    + "FROM candidates c "
                    + "INNER JOIN election_positions ep "
                    + "ON c.position_id = ep.position_id "
                    + "WHERE c.candidate_id = ? AND ep.election_id = ?";

            for (String candidateID : candidateIDs) {

                if (candidateID == null
                        || !uniqueCandidates.add(candidateID)) {

                    con.rollback();

                    JOptionPane.showMessageDialog(
                            this,
                            "Duplicate or invalid candidate selection detected.",
                            "Invalid Vote",
                            JOptionPane.ERROR_MESSAGE
                    );

                    return;
                }

                try (PreparedStatement pst =
                        con.prepareStatement(candidateQuery)) {

                    pst.setString(1, candidateID);
                    pst.setInt(2, electionID);

                    try (ResultSet rs = pst.executeQuery()) {

                        if (!rs.next()) {

                            con.rollback();

                            JOptionPane.showMessageDialog(
                                    this,
                                    "One or more selected candidates "
                                    + "do not belong to this election.",
                                    "Invalid Candidate",
                                    JOptionPane.ERROR_MESSAGE
                            );

                            return;
                        }

                        int positionID = rs.getInt("position_id");
                        int maxSelections = rs.getInt("max_selections");

                        int selectedCount =
                                positionCounts.getOrDefault(positionID, 0) + 1;

                        if (selectedCount > maxSelections) {

                            con.rollback();

                            JOptionPane.showMessageDialog(
                                    this,
                                    "You exceeded the maximum number of "
                                    + "candidates allowed for a position.",
                                    "Selection Limit",
                                    JOptionPane.WARNING_MESSAGE
                            );

                            return;
                        }

                        positionCounts.put(positionID, selectedCount);
                    }
                }
            }

            Timestamp voteTimestamp =
                    Timestamp.valueOf(LocalDateTime.now());

            String insertVote =
                    "INSERT INTO votes "
                    + "(voter_id, election_id, candidate_id, `timestamp`) "
                    + "VALUES (?, ?, ?, ?)";

            try (PreparedStatement pst =
                    con.prepareStatement(insertVote)) {

                for (String candidateID : candidateIDs) {

                    pst.setString(1, voterID);
                    pst.setInt(2, electionID);
                    pst.setString(3, candidateID);
                    pst.setTimestamp(4, voteTimestamp);

                    pst.addBatch();
                }

                pst.executeBatch();
            }

            String insertStatus =
                    "INSERT INTO voter_election_status "
                    + "(voter_id, election_id, voted_at) "
                    + "VALUES (?, ?, ?)";

            try (PreparedStatement pst =
                    con.prepareStatement(insertStatus)) {

                pst.setString(1, voterID);
                pst.setInt(2, electionID);
                pst.setTimestamp(3, voteTimestamp);

                pst.executeUpdate();
            }

            con.commit();

            String dateTime = voteTimestamp.toLocalDateTime().format(
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            );

            dateLabel.setText("Date & Time: " + dateTime);
            dateLabel.setForeground(new Color(20, 140, 90));
            dateLabel.setFont(new Font("Arial", Font.BOLD, 12));

            titleLabel.setText("VOTE SUCCESSFULLY SUBMITTED!");

            instructionLabel.setText(
                    "Your vote has been successfully recorded."
            );

            instructionLabel.setForeground(new Color(20, 140, 90));

            voteSubmitted = true;

            confirmButton.setText("DONE");
            confirmButton.setEnabled(true);
            cancelButton.setVisible(false);

            JOptionPane.showMessageDialog(
                    this,
                    "Your vote has been successfully submitted!\n\n"
                    + "Date & Time: " + dateTime,
                    "Vote Submitted",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (SQLException ex) {

            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                }
            }

            JOptionPane.showMessageDialog(
                    this,
                    "An error occurred while submitting your vote:\n"
                    + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );

            ex.printStackTrace();

            confirmButton.setEnabled(true);

        } finally {

            if (con != null) {

                try {
                    con.setAutoCommit(true);
                    con.close();

                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }
}
