package Services;

import Database.DBConnection;
import DataStructures.VoterHashTable;
import Model.Voter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VoterService {

    public Voter getVoterById(String voterId)
            throws SQLException {

        String sql =
            "SELECT voter_id, first_name, last_name, "
            + "birthdate, registered "
            + "FROM voters WHERE voter_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, voterId);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {

                    java.sql.Date date = rs.getDate("birthdate");

                    return new Voter(
                        rs.getString("voter_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        date == null ? null : date.toLocalDate(),
                        rs.getBoolean("registered")
                    );
                }
            }
        }

        return null;
    }

    public List<Voter> getAllVoters()
            throws SQLException {

        List<Voter> voters = new ArrayList<>();

        String sql =
            "SELECT voter_id, first_name, last_name, "
            + "birthdate, registered FROM voters "
            + "ORDER BY voter_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                java.sql.Date date = rs.getDate("birthdate");

                Voter voter = new Voter(
                    rs.getString("voter_id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    date == null ? null : date.toLocalDate(),
                    rs.getBoolean("registered")
                );

                voters.add(voter);
            }
        }

        return voters;
    }

    public VoterHashTable loadVoterHashTable()
            throws SQLException {

        VoterHashTable hashTable = new VoterHashTable();

        List<Voter> voters = getAllVoters();

        for (Voter voter : voters) {
            hashTable.insert(voter);
        }

        return hashTable;
    }

    public boolean verifyVoter(String voterId)
            throws SQLException {

        if (voterId == null || voterId.trim().isEmpty()) {
            return false;
        }

        VoterHashTable hashTable = loadVoterHashTable();

        return hashTable.isRegistered(voterId.trim());
    }
}
