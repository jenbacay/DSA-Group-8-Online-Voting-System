package GUI;

import Services.VotingService;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.List;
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

    private VotingService votingService;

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

        votingService = new VotingService();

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

            if (!confirmButton.isEnabled()) {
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

        confirmButton.setEnabled(false);
        cancelButton.setEnabled(false);

        try {

            Timestamp voteTimestamp = votingService.submitVotes(
                    voterID,
                    electionID,
                    candidateIDs
            );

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

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to submit your vote:\n" + ex.getMessage(),
                    "Voting Error",
                    JOptionPane.ERROR_MESSAGE
            );

            confirmButton.setEnabled(true);
            cancelButton.setEnabled(true);

            ex.printStackTrace();
        }
    }
}
