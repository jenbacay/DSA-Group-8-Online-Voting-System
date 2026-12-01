package Services;

import Database.DBConnection;
import DataStructures.VoteSorting;
import Model.Candidate;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ResultsService {

    public List<Candidate> getResults(
            int electionId, String positionName)
            throws SQLException {

        List<Candidate> results = new ArrayList<>();

        String sql =
            "SELECT c.candidate_id, c.name, c.party, "
            + "ep.position_id, ep.position_name, "
            + "COUNT(v.vote_id) AS total_votes "
            + "FROM election_positions ep "
            + "INNER JOIN candidates c "
            + "ON ep.position_id = c.position_id "
            + "LEFT JOIN votes v "
            + "ON c.candidate_id = v.candidate_id "
            + "AND v.election_id = ep.election_id "
            + "WHERE ep.election_id = ? "
            + "AND ep.position_name = ? "
            + "GROUP BY c.candidate_id, c.name, c.party, "
            + "ep.position_id, ep.position_name";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, electionId);
            pst.setString(2, positionName);

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    Candidate candidate = new Candidate(
                        rs.getString("candidate_id"),
                        rs.getString("name"),
                        rs.getString("party"),
                        rs.getInt("position_id"),
                        rs.getString("position_name")
                    );

                    candidate.setVotesReceived(
                        rs.getInt("total_votes")
                    );

                    results.add(candidate);
                }
            }
        }

        VoteSorting.bubbleSort(results);

        return results;
    }

    public int getTotalVotes(int electionId)
            throws SQLException {

        String sql =
            "SELECT COUNT(*) FROM votes "
            + "WHERE election_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, electionId);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    public int getTotalParticipants(int electionId)
            throws SQLException {

        String sql =
            "SELECT COUNT(DISTINCT voter_id) "
            + "FROM voter_election_status "
            + "WHERE election_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, electionId);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }
}
