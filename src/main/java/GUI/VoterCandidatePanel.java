package GUI;

import DataStructures.VotingGraph;
import Model.Candidate;
import Services.CandidateService;
import Services.VotingService;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;

public class VoterCandidatePanel extends JPanel implements ActionListener {

    private JLabel titleLabel, electionLabel, welcomeLabel;

    private JTextField searchField;

    private JButton searchButton, refreshButton, backButton;

    private JTable candidateTable;

    private DefaultTableModel tableModel;

    private TableRowSorter<DefaultTableModel> sorter;

    private String voterName;
    private String voterID;
    private String electionName;

    private int electionID;

    private Runnable backAction;

    private CandidateService candidateService;
    private VotingGraph votingGraph;

    public VoterCandidatePanel(
            String voterName,
            String voterID,
            int electionID,
            String electionName,
            Runnable backAction) {

        this.voterName = voterName;
        this.voterID = voterID;
        this.electionID = electionID;
        this.electionName = electionName;
        this.backAction = backAction;

        candidateService = new CandidateService();

        VotingService votingService = new VotingService();
        votingGraph = votingService.getVotingGraph();

        setLayout(null);
        setBackground(new Color(240, 246, 252));

        createComponents();
        loadCandidates();
    }

    private void createComponents() {

        JPanel mainPanel = new JPanel(null);

        mainPanel.setBounds(20, 20, 845, 520);
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(
                new LineBorder(new Color(190, 215, 240), 1)
        );

        add(mainPanel);

        titleLabel = new JLabel("LIST OF CANDIDATES");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(20, 55, 85));
        titleLabel.setBounds(25, 20, 795, 35);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        mainPanel.add(titleLabel);

        welcomeLabel = new JLabel(
                "Voter: " + voterName + "     |     Voter ID: " + voterID
        );

        welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        welcomeLabel.setForeground(new Color(80, 80, 80));
        welcomeLabel.setBounds(35, 65, 770, 25);

        mainPanel.add(welcomeLabel);

        electionLabel = new JLabel("Election: " + electionName);
        electionLabel.setFont(new Font("Arial", Font.BOLD, 14));
        electionLabel.setForeground(new Color(35, 85, 130));
        electionLabel.setBounds(35, 100, 770, 25);

        mainPanel.add(electionLabel);

        JLabel searchLabel = new JLabel("Search Candidate:");
        searchLabel.setFont(new Font("Arial", Font.BOLD, 12));
        searchLabel.setBounds(35, 145, 130, 25);

        mainPanel.add(searchLabel);

        searchField = new JTextField();
        searchField.setFont(new Font("Arial", Font.PLAIN, 13));
        searchField.setBounds(165, 145, 400, 30);

        mainPanel.add(searchField);

        searchButton = new JButton("SEARCH");
        searchButton.setBounds(580, 145, 100, 30);
        searchButton.setBackground(new Color(35, 125, 225));
        searchButton.setForeground(Color.WHITE);
        searchButton.setFocusPainted(false);
        searchButton.addActionListener(this);

        mainPanel.add(searchButton);

        refreshButton = new JButton("REFRESH");
        refreshButton.setBounds(690, 145, 110, 30);
        refreshButton.setBackground(new Color(20, 170, 105));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.addActionListener(this);

        mainPanel.add(refreshButton);

        String[] columns = {
            "Candidate ID",
            "Candidate Name",
            "Partylist",
            "Position"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        candidateTable = new JTable(tableModel);
        candidateTable.setFont(new Font("Arial", Font.PLAIN, 13));
        candidateTable.setRowHeight(30);
        candidateTable.setSelectionBackground(new Color(210, 230, 250));
        candidateTable.setSelectionForeground(Color.BLACK);
        candidateTable.setGridColor(new Color(220, 225, 230));

        JTableHeader header = candidateTable.getTableHeader();

        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setBackground(new Color(20, 55, 85));
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);

        sorter = new TableRowSorter<>(tableModel);
        candidateTable.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(candidateTable);

        scrollPane.setBounds(35, 195, 770, 250);
        scrollPane.setBorder(
                new LineBorder(new Color(210, 220, 230))
        );

        mainPanel.add(scrollPane);

        backButton = new JButton("BACK TO ELECTION");
        backButton.setBounds(320, 465, 205, 35);
        backButton.setFont(new Font("Arial", Font.BOLD, 13));
        backButton.setBackground(new Color(20, 55, 85));
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.addActionListener(this);

        mainPanel.add(backButton);
    }

    private void loadCandidates() {

        tableModel.setRowCount(0);

        votingGraph.addVoter(voterID);
        votingGraph.clearCandidates(voterID);

        try {

            List<Candidate> candidates =
                    candidateService.getCandidatesByElection(electionID);

            for (Candidate candidate : candidates) {

                tableModel.addRow(new Object[]{
                    candidate.getCandidateId(),
                    candidate.getName(),
                    candidate.getParty(),
                    candidate.getPositionName()
                });

                votingGraph.addCandidateConnection(
                        voterID,
                        candidate.getCandidateId()
                );
            }

            int graphCandidateCount =
                    votingGraph.getCandidates(voterID).size();

            System.out.println("Voting Graph Updated!");
            System.out.println("Voter: " + voterID);
            System.out.println(
                    "Available Candidate Connections: "
                    + graphCandidateCount
            );

            if (candidates.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "There are currently no candidates for "
                        + electionName + ".",
                        "No Candidates",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (Exception ex) {

            votingGraph.clearCandidates(voterID);

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load candidates: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void searchCandidates() {

        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {

            sorter.setRowFilter(null);

        } else {

            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + java.util.regex.Pattern.quote(keyword)
                    )
            );
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == searchButton) {

            searchCandidates();

        } else if (e.getSource() == refreshButton) {

            searchField.setText("");
            sorter.setRowFilter(null);
            loadCandidates();

        } else if (e.getSource() == backButton) {

            if (backAction != null) {
                backAction.run();
            }
        }
    }
}
