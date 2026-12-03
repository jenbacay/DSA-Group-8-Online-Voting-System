
package GUI;

import Model.Candidate;
import Services.CandidateService;
import Services.VotingService;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class CastVotePanel extends JPanel implements ActionListener {

    private JLabel titleLabel, voterIDLabel, electionLabel;
    private JPanel mainPanel, headerPanel, candidatePanel;
    private JScrollPane scrollPane;
    private JButton submitButton, backButton;

    private Map<String, List<AbstractButton>> positionControls;
    private Map<AbstractButton, Candidate> candidateSelections;
    private Map<String, Integer> positionLimits;

    private final Color darkBlue = new Color(15, 61, 120);
    private final Color blue = new Color(18, 130, 220);
    private final Color lightBlue = new Color(225, 242, 255);
    private final Color borderColor = new Color(220, 225, 230);

    private String voterName;
    private String voterID;
    private String electionName;
    private String electionStatus;
    private int electionID;

    private Runnable backAction;
    private Runnable completionAction;

    private CandidateService candidateService;
    private VotingService votingService;

    public CastVotePanel(
            String voterName,
            String voterID,
            int electionID,
            String electionName,
            String electionStatus,
            Runnable backAction,
            Runnable completionAction) {

        this.voterName = voterName;
        this.voterID = voterID;
        this.electionID = electionID;
        this.electionName = electionName;
        this.electionStatus = electionStatus;
        this.backAction = backAction;
        this.completionAction = completionAction;

        candidateService = new CandidateService();
        votingService = new VotingService();

        setLayout(null);
        setBackground(lightBlue);
        setBounds(0, 0, 900, 650);

        mainPanel = new JPanel(null);
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        add(mainPanel);

        headerPanel = new JPanel(null);
        headerPanel.setBackground(Color.WHITE);
        mainPanel.add(headerPanel);

        titleLabel = new JLabel("Welcome, " + voterName + "!");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 23));
        titleLabel.setForeground(darkBlue);
        titleLabel.setBounds(0, 0, 600, 30);
        headerPanel.add(titleLabel);

        voterIDLabel = new JLabel("Voter ID: " + voterID);
        voterIDLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        voterIDLabel.setForeground(new Color(50, 90, 140));
        voterIDLabel.setBounds(0, 32, 600, 22);
        headerPanel.add(voterIDLabel);

        electionLabel = new JLabel("Election: " + electionName);
        electionLabel.setFont(new Font("Arial", Font.BOLD, 13));
        electionLabel.setForeground(new Color(35, 85, 130));
        electionLabel.setBounds(0, 55, 600, 22);
        headerPanel.add(electionLabel);

        JLabel instructionLabel = new JLabel(
                "Select candidates for each position."
        );
        instructionLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        instructionLabel.setForeground(Color.DARK_GRAY);
        instructionLabel.setBounds(0, 78, 600, 20);
        headerPanel.add(instructionLabel);

        candidatePanel = new JPanel(null);
        candidatePanel.setBackground(Color.WHITE);
        candidatePanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        positionControls = new LinkedHashMap<>();
        candidateSelections = new LinkedHashMap<>();
        positionLimits = new LinkedHashMap<>();

        scrollPane = new JScrollPane(candidatePanel);
        scrollPane.setBorder(new LineBorder(borderColor, 1));
        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );
        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        mainPanel.add(scrollPane);

        JPanel buttonPanel = new JPanel(null);
        buttonPanel.setBackground(Color.WHITE);
        mainPanel.add(buttonPanel);

        backButton = new JButton("Back to Election");
        backButton.setFont(new Font("Arial", Font.PLAIN, 12));
        backButton.setForeground(darkBlue);
        backButton.setBackground(lightBlue);
        backButton.setFocusPainted(false);
        backButton.addActionListener(this);
        buttonPanel.add(backButton);

        submitButton = new JButton("Submit Vote");
        submitButton.setFont(new Font("Arial", Font.BOLD, 14));
        submitButton.setForeground(Color.WHITE);
        submitButton.setBackground(blue);
        submitButton.setFocusPainted(false);
        submitButton.setBorderPainted(false);
        submitButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submitButton.addActionListener(this);
        buttonPanel.add(submitButton);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                layoutComponents();
                resizeCandidateComponents();
            }
        });

        layoutComponents();
        loadCandidates();

        SwingUtilities.invokeLater(() -> {
            layoutComponents();
            resizeCandidateComponents();
        });
    }

    private void layoutComponents() {

        int panelWidth = getWidth();
        int panelHeight = getHeight();

        if (panelWidth <= 0) {
            panelWidth = 920;
        }

        if (panelHeight <= 0) {
            panelHeight = 650;
        }

        int mainWidth = Math.max(300, panelWidth - 30);
        int mainHeight = Math.max(300, panelHeight - 30);

        mainPanel.setBounds(15, 15, mainWidth, mainHeight);

        int innerWidth = mainWidth - 30;

        headerPanel.setBounds(15, 10, innerWidth, 100);

        scrollPane.setBounds(
                15,
                120,
                innerWidth,
                Math.max(150, mainHeight - 200)
        );

        Component buttonPanel = mainPanel.getComponent(2);

        int buttonPanelWidth = innerWidth;
        int buttonPanelY = mainHeight - 70;

        buttonPanel.setBounds(
                15,
                buttonPanelY,
                buttonPanelWidth,
                45
        );

        int submitX = buttonPanelWidth - 155;
        int backX = submitX - 165;

        backButton.setBounds(backX, 3, 155, 38);
        submitButton.setBounds(submitX, 3, 145, 38);

        mainPanel.revalidate();
        mainPanel.repaint();
    }

    private void resizeCandidateComponents() {

        if (candidatePanel == null || scrollPane == null) {
            return;
        }

        int contentWidth = scrollPane.getViewport().getExtentSize().width;

        if (contentWidth <= 0) {
            contentWidth = Math.max(600, getWidth() - 100);
        }

        contentWidth = Math.max(600, contentWidth);

        int positionWidth = contentWidth - 20;

        for (Component component : candidatePanel.getComponents()) {

            if (component instanceof JPanel) {

                JPanel positionPanel = (JPanel) component;

                Rectangle bounds = positionPanel.getBounds();

                positionPanel.setBounds(
                        bounds.x,
                        bounds.y,
                        positionWidth,
                        bounds.height
                );

                for (Component child : positionPanel.getComponents()) {

                    Rectangle childBounds = child.getBounds();

                    child.setBounds(
                            childBounds.x,
                            childBounds.y,
                            Math.max(100, positionWidth - 30),
                            childBounds.height
                    );
                }

            } else {

                Rectangle bounds = component.getBounds();

                component.setBounds(
                        bounds.x,
                        bounds.y,
                        positionWidth,
                        bounds.height
                );
            }
        }

        Dimension currentSize = candidatePanel.getPreferredSize();

        candidatePanel.setPreferredSize(
                new Dimension(contentWidth, currentSize.height)
        );

        candidatePanel.revalidate();
        candidatePanel.repaint();
    }

    private void loadCandidates() {

        candidatePanel.removeAll();
        positionControls.clear();
        candidateSelections.clear();
        positionLimits.clear();

        submitButton.setEnabled(true);

        try {

            String eligibilityError =
                    votingService.getVotingEligibilityError(
                            voterID, electionID
                    );

            if (eligibilityError != null) {
                showNoCandidatesMessage(eligibilityError);
                return;
            }

            if (!votingService.isVotingOpen(electionID)) {
                showNoCandidatesMessage(
                        "This election is not open for voting."
                );
                return;
            }

            if (votingService.hasAlreadyVoted(voterID, electionID)) {
                showNoCandidatesMessage(
                        "You have already submitted your vote for this election."
                );
                return;
            }

            List<Candidate> candidates =
                    candidateService.getCandidatesByElection(electionID);

            if (candidates.isEmpty()) {
                showNoCandidatesMessage(
                        "No candidates are available for this election."
                );
                return;
            }

            Map<String, List<Candidate>> candidateList =
                    new LinkedHashMap<>();

            for (Candidate candidate : candidates) {

                String position = candidate.getPositionName();

                if (!candidateList.containsKey(position)) {
                    candidateList.put(position, new ArrayList<>());

                    positionLimits.put(
                            position,
                            Math.max(candidate.getMaxSelections(), 1)
                    );
                }

                candidateList.get(position).add(candidate);
            }

            int y = 5;

            for (String position : candidateList.keySet()) {

                List<Candidate> positionCandidates =
                        candidateList.get(position);

                int maxSelections = positionLimits.get(position);

                JLabel positionLabel = new JLabel(position);
                positionLabel.setFont(new Font("Arial", Font.BOLD, 16));
                positionLabel.setForeground(darkBlue);
                positionLabel.setBounds(5, y, 570, 25);
                candidatePanel.add(positionLabel);

                y += 30;

                int positionHeight =
                        48 + (positionCandidates.size() * 30);

                JPanel positionPanel = new JPanel(null);
                positionPanel.setBackground(Color.WHITE);
                positionPanel.setBorder(
                        BorderFactory.createCompoundBorder(
                                new LineBorder(borderColor, 1),
                                new EmptyBorder(10, 12, 10, 12)
                        )
                );
                positionPanel.setBounds(5, y, 580, positionHeight);
                candidatePanel.add(positionPanel);

                JLabel limitLabel = new JLabel(
                        maxSelections == 1
                                ? "Select 1 candidate"
                                : "Select up to " + maxSelections + " candidates"
                );

                limitLabel.setFont(new Font("Arial", Font.ITALIC, 12));
                limitLabel.setForeground(Color.GRAY);
                limitLabel.setBounds(10, 5, 550, 20);
                positionPanel.add(limitLabel);

                List<AbstractButton> controls = new ArrayList<>();
                positionControls.put(position, controls);

                int controlY = 30;

                if (maxSelections == 1) {

                    ButtonGroup group = new ButtonGroup();

                    for (Candidate candidate : positionCandidates) {

                        JRadioButton radioButton =
                                new JRadioButton(candidate.toString());

                        styleCandidate(radioButton);
                        radioButton.setBounds(
                                10, controlY, 550, 28
                        );

                        group.add(radioButton);
                        controls.add(radioButton);
                        candidateSelections.put(radioButton, candidate);
                        positionPanel.add(radioButton);

                        controlY += 30;
                    }

                } else {

                    for (Candidate candidate : positionCandidates) {

                        JCheckBox checkBox =
                                new JCheckBox(candidate.toString());

                        styleCandidate(checkBox);
                        checkBox.setBounds(
                                10, controlY, 550, 28
                        );

                        checkBox.addActionListener(e -> {

                            int selectedCount = 0;

                            for (AbstractButton button : controls) {
                                if (button.isSelected()) {
                                    selectedCount++;
                                }
                            }

                            if (selectedCount > maxSelections) {

                                checkBox.setSelected(false);

                                JOptionPane.showMessageDialog(
                                        this,
                                        "You can select up to "
                                        + maxSelections + " candidates for "
                                        + position + ".",
                                        "Selection Limit",
                                        JOptionPane.WARNING_MESSAGE
                                );
                            }
                        });

                        controls.add(checkBox);
                        candidateSelections.put(checkBox, candidate);
                        positionPanel.add(checkBox);

                        controlY += 30;
                    }
                }

                y += positionHeight + 15;
            }

            candidatePanel.setPreferredSize(
                    new Dimension(
                            Math.max(600, scrollPane.getViewport().getExtentSize().width),
                            y + 10
                    )
            );

            resizeCandidateComponents();

        } catch (SQLException ex) {

            showNoCandidatesMessage(
                    "Unable to load voting information: " + ex.getMessage()
            );

            ex.printStackTrace();
        }

        candidatePanel.revalidate();
        candidatePanel.repaint();
    }

    private void showNoCandidatesMessage(String message) {

        candidatePanel.removeAll();

        JLabel messageLabel = new JLabel(message);
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        messageLabel.setForeground(Color.GRAY);
        messageLabel.setBounds(10, 10, 570, 30);

        candidatePanel.add(messageLabel);

        candidatePanel.setPreferredSize(
                new Dimension(
                        Math.max(600, scrollPane.getViewport().getExtentSize().width),
                        60
                )
        );

        submitButton.setEnabled(false);

        resizeCandidateComponents();

        candidatePanel.revalidate();
        candidatePanel.repaint();
    }

    private void styleCandidate(AbstractButton button) {

        button.setFont(new Font("Arial", Font.PLAIN, 13));
        button.setForeground(new Color(30, 55, 85));
        button.setBackground(Color.WHITE);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private boolean validateSelections() {

        for (String position : positionControls.keySet()) {

            List<AbstractButton> controls =
                    positionControls.get(position);

            int selectedCount = 0;

            for (AbstractButton button : controls) {
                if (button.isSelected()) {
                    selectedCount++;
                }
            }

            if (selectedCount == 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please select a candidate for " + position + ".",
                        "Incomplete Vote",
                        JOptionPane.WARNING_MESSAGE
                );

                return false;
            }

            if (selectedCount > positionLimits.get(position)) {
                return false;
            }
        }

        return true;
    }

    private List<String> getSelectedCandidateIDs() {

        List<String> selectedIDs = new ArrayList<>();

        for (AbstractButton button : candidateSelections.keySet()) {

            if (button.isSelected()) {

                Candidate candidate = candidateSelections.get(button);

                selectedIDs.add(candidate.getCandidateId().trim());
            }
        }

        return selectedIDs;
    }

    private List<String> getSelectedCandidates() {

        List<String> selectedCandidates = new ArrayList<>();

        for (AbstractButton button : candidateSelections.keySet()) {

            if (button.isSelected()) {

                Candidate candidate = candidateSelections.get(button);

                selectedCandidates.add(
                        candidate.getPositionName() + ": "
                        + candidate.getCandidateId() + " - "
                        + candidate.getName() + " ("
                        + candidate.getParty() + ")"
                );
            }
        }

        return selectedCandidates;
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == backButton) {

            if (backAction != null) {
                backAction.run();
            }

        } else if (e.getSource() == submitButton) {

            if (!validateSelections()) {
                return;
            }

            try {

                String eligibilityError =
                        votingService.getVotingEligibilityError(
                                voterID, electionID
                        );

                if (eligibilityError != null) {

                    JOptionPane.showMessageDialog(
                            this,
                            eligibilityError,
                            "Voting Eligibility",
                            JOptionPane.WARNING_MESSAGE
                    );

                    submitButton.setEnabled(false);
                    return;
                }

                if (!votingService.isVotingOpen(electionID)) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Voting is no longer available for this election.",
                            "Voting Unavailable",
                            JOptionPane.WARNING_MESSAGE
                    );

                    submitButton.setEnabled(false);
                    return;
                }

                if (votingService.hasAlreadyVoted(voterID, electionID)) {

                    JOptionPane.showMessageDialog(
                            this,
                            "You have already submitted your vote for this election.",
                            "Already Voted",
                            JOptionPane.WARNING_MESSAGE
                    );

                    submitButton.setEnabled(false);
                    return;
                }

                int choice = JOptionPane.showConfirmDialog(
                        this,
                        "Are you sure you want to review and confirm your selections?",
                        "Review Votes",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );

                if (choice == JOptionPane.YES_OPTION) {

                    VotingConfirmation confirmation =
                            new VotingConfirmation(
                                    voterName,
                                    voterID,
                                    electionID,
                                    electionName,
                                    getSelectedCandidateIDs(),
                                    getSelectedCandidates(),
                                    () -> {

                                        if (completionAction != null) {
                                            completionAction.run();
                                        }
                                    }
                            );

                    confirmation.setVisible(true);
                }

            } catch (SQLException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Unable to verify voting information: "
                        + ex.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE
                );

                ex.printStackTrace();
            }
        }
    }
}
