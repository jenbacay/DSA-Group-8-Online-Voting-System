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

    private static VoterHashTable voterHashTable = new VoterHashTable();
    private static boolean loaded = false;

    public VoterService() {
    }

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

    public void loadVoterHashTable()
            throws SQLException {

        synchronized (VoterService.class) {

            loaded = false;
            voterHashTable.clear();

            List<Voter> voters = getAllVoters();

            for (Voter voter : voters) {
                voterHashTable.insert(voter);
            }

            loaded = true;
        }
    }

    public boolean verifyVoter(String voterId)
            throws SQLException {

        if (voterId == null || voterId.trim().isEmpty()) {
            return false;
        }

        synchronized (VoterService.class) {

            if (!loaded) {
                loadVoterHashTable();
            }

            return voterHashTable.isRegistered(voterId.trim());
        }
    }

    public void addVoter(Voter voter) {

        if (voter != null) {

            synchronized (VoterService.class) {

                if (loaded) {
                    voterHashTable.insert(voter);
                }
            }
        }
    }

    public void removeVoter(String voterId) {

        if (voterId != null && !voterId.trim().isEmpty()) {

            synchronized (VoterService.class) {

                if (loaded) {
                    voterHashTable.remove(voterId.trim());
                }
            }
        }
    }

    public void refreshVoters()
            throws SQLException {

        loadVoterHashTable();
    }

    public int getVoterCount() {

        synchronized (VoterService.class) {
            return voterHashTable.size();
        }
    }
}
