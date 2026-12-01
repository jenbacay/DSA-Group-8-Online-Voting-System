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
import java.sql.Statement;
import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;

public class VoteRecordsPanel extends JPanel implements ActionListener {

    private JLabel titleLabel, electionLabel, searchLabel;
    private JComboBox<ElectionItem> electionComboBox;
    private JTextField searchField;
    private JButton searchButton, clearButton, refreshButton;
    private JTable voteTable;
    private DefaultTableModel tableModel;

    private final Color darkBlue = new Color(20, 55, 85);
    private final Color background = new Color(240, 246, 252);
    private final Color buttonColor = new Color(220, 233, 245);

    public VoteRecordsPanel() {

        setLayout(null);
        setBackground(background);

        titleLabel = new JLabel("VOTE RECORDS");
        titleLabel.setBounds(25, 20, 650, 40);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 23));
        titleLabel.setForeground(darkBlue);
        add(titleLabel);

        electionLabel = new JLabel("Select Election:");
        electionLabel.setBounds(25, 82, 100, 30);
        electionLabel.setFont(new Font("Arial", Font.BOLD, 12));
        electionLabel.setForeground(darkBlue);
        add(electionLabel);

        electionComboBox = new JComboBox<>();
        electionComboBox.setBounds(125, 82, 250, 30);
        electionComboBox.setFont(new Font("Arial", Font.PLAIN, 12));
        electionComboBox.setBackground(Color.WHITE);
        electionComboBox.setBorder(new LineBorder(Color.GRAY));
        add(electionComboBox);

        searchLabel = new JLabel("Search Vote:");
        searchLabel.setBounds(25, 125, 100, 25);
        searchLabel.setFont(new Font("Arial", Font.BOLD, 12));
        searchLabel.setForeground(darkBlue);
        add(searchLabel);

        searchField = new JTextField();
        searchField.setBounds(125, 122, 200, 32);
        searchField.setFont(new Font("Arial", Font.PLAIN, 13));
        searchField.setBorder(new LineBorder(Color.GRAY));
        add(searchField);

        searchButton = createButton("Search", 340);
        clearButton = createButton("Clear", 440);
        refreshButton = createButton("Refresh", 540);

        tableModel = new DefaultTableModel(
                new String[]{
                    "Vote ID",
                    "Voter ID",
                    "Candidate ID",
                    "Election Name",
                    "Election Type",
                    "Timestamp"
                }, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        voteTable = new JTable(tableModel);
        voteTable.setFont(new Font("Arial", Font.PLAIN, 11));
        voteTable.setRowHeight(25);
        voteTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        voteTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 11));
        voteTable.getTableHeader().setReorderingAllowed(false);
        voteTable.getTableHeader().setBackground(darkBlue);
        voteTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(voteTable);
        scrollPane.setBounds(25, 175, 655, 340);
        scrollPane.setBorder(new LineBorder(new Color(125, 145, 165)));
        add(scrollPane);

        searchButton.addActionListener(this);
        clearButton.addActionListener(this);
        refreshButton.addActionListener(this);
        searchField.addActionListener(this);
        electionComboBox.addActionListener(this);

        loadElections();
    }

    private JButton createButton(String text, int x) {

        JButton button = new JButton(text);
        button.setBounds(x, 122, 90, 32);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setForeground(darkBlue);
        button.setBackground(buttonColor);
        button.setFocusPainted(false);
        button.setBorder(new LineBorder(new Color(150, 170, 190)));

        add(button);

        return button;
    }

    private void loadElections() {

        electionComboBox.removeAllItems();

        electionComboBox.addItem(
                new ElectionItem(-1, "All Elections", "")
        );

        String sql = "SELECT election_id, election_name, election_type "
                   + "FROM elections "
                   + "ORDER BY election_id DESC";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Could not connect to the database.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    electionComboBox.addItem(
                            new ElectionItem(
                                    rs.getInt("election_id"),
                                    rs.getString("election_name"),
                                    rs.getString("election_type")
                            )
                    );
                }
            }

            loadVoteRecords(searchField.getText().trim());

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error loading elections: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private int getSelectedElectionId() {

        ElectionItem selected =
                (ElectionItem) electionComboBox.getSelectedItem();

        if (selected == null) {
            return -1;
        }

        return selected.id;
    }

    private void resetVoteIDIfEmpty(Connection con)
            throws SQLException {

        String countSQL = "SELECT COUNT(*) AS total FROM votes";

        try (PreparedStatement ps = con.prepareStatement(countSQL);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next() && rs.getInt("total") == 0) {

                try (Statement st = con.createStatement()) {
                    st.executeUpdate(
                            "ALTER TABLE votes AUTO_INCREMENT = 1"
                    );
                }
            }
        }
    }

    private void loadVoteRecords(String keyword) {

        tableModel.setRowCount(0);

        int electionID = getSelectedElectionId();

        String sql = "SELECT v.vote_id, v.voter_id, "
                   + "v.candidate_id, e.election_name, "
                   + "e.election_type, v.timestamp "
                   + "FROM votes v "
                   + "INNER JOIN elections e "
                   + "ON v.election_id = e.election_id "
                   + "WHERE (? = -1 OR v.election_id = ?) "
                   + "AND (CAST(v.vote_id AS CHAR) LIKE ? "
                   + "OR v.voter_id LIKE ? "
                   + "OR v.candidate_id LIKE ? "
                   + "OR e.election_name LIKE ? "
                   + "OR e.election_type LIKE ?) "
                   + "ORDER BY v.timestamp DESC";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Could not connect to the database.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            resetVoteIDIfEmpty(con);

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                String search = "%" + keyword + "%";

                ps.setInt(1, electionID);
                ps.setInt(2, electionID);
                ps.setString(3, search);
                ps.setString(4, search);
                ps.setString(5, search);
                ps.setString(6, search);
                ps.setString(7, search);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        tableModel.addRow(new Object[]{
                            rs.getInt("vote_id"),
                            rs.getString("voter_id"),
                            rs.getString("candidate_id"),
                            rs.getString("election_name"),
                            rs.getString("election_type"),
                            rs.getTimestamp("timestamp")
                        });
                    }
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error loading vote records: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearSearch() {

        searchField.setText("");
        loadVoteRecords("");
        searchField.requestFocusInWindow();
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == searchButton
                || e.getSource() == searchField) {

            loadVoteRecords(searchField.getText().trim());

        } else if (e.getSource() == clearButton) {

            clearSearch();

        } else if (e.getSource() == refreshButton) {

            loadElections();

        } else if (e.getSource() == electionComboBox) {

            loadVoteRecords(searchField.getText().trim());
        }
    }

    private class ElectionItem {

        int id;
        String name;
        String type;

        public ElectionItem(int id, String name, String type) {
            this.id = id;
            this.name = name;
            this.type = type;
        }

        @Override
        public String toString() {

            if (id == -1) {
                return name;
            }

            return name + " (" + type + ")";
        }
    }
}
