package Services;

import Database.DBConnection;
import Model.Candidate;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CandidateService {

    public List<Candidate> getCandidatesByElection(
            int electionId) throws SQLException {

        List<Candidate> candidates = new ArrayList<>();

        String sql =
            "SELECT c.candidate_id, c.name, c.party, "
            + "ep.position_id, ep.position_name, ep.max_selections "
            + "FROM candidates c "
            + "INNER JOIN election_positions ep "
            + "ON c.position_id = ep.position_id "
            + "WHERE ep.election_id = ? "
            + "ORDER BY ep.position_id, c.party, c.name";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setInt(1, electionId);

                try (ResultSet rs = pst.executeQuery()) {

                    while (rs.next()) {

                        Candidate candidate = new Candidate(
                            rs.getString("candidate_id"),
                            rs.getString("name"),
                            rs.getString("party"),
                            rs.getInt("position_id"),
                            rs.getString("position_name"),
                            rs.getInt("max_selections")
                        );

                        candidates.add(candidate);
                    }
                }
            }
        }

        return candidates;
    }

    public Candidate getCandidateById(
            String candidateId) throws SQLException {

        String sql =
            "SELECT c.candidate_id, c.name, c.party, "
            + "ep.position_id, ep.position_name, ep.max_selections "
            + "FROM candidates c "
            + "INNER JOIN election_positions ep "
            + "ON c.position_id = ep.position_id "
            + "WHERE c.candidate_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setString(1, candidateId);

                try (ResultSet rs = pst.executeQuery()) {

                    if (rs.next()) {

                        return new Candidate(
                            rs.getString("candidate_id"),
                            rs.getString("name"),
                            rs.getString("party"),
                            rs.getInt("position_id"),
                            rs.getString("position_name"),
                            rs.getInt("max_selections")
                        );
                    }
                }
            }
        }

        return null;
    }
}
