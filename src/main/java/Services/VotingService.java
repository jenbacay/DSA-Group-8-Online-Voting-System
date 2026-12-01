package Services;

import Database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class VotingService {

    private VoterService voterService;

    public VotingService() {
        voterService = new VoterService();
    }

    public boolean hasAlreadyVoted(
            String voterId, int electionId)
            throws SQLException {

        String sql =
            "SELECT COUNT(*) FROM voter_election_status "
            + "WHERE voter_id = ? AND election_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, voterId);
            pst.setInt(2, electionId);

            try (ResultSet rs = pst.executeQuery()) {

                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void submitVotes(
            String voterId,
            int electionId,
            List<String> candidateIds)
            throws SQLException {

        if (voterId == null || voterId.trim().isEmpty()) {
            throw new SQLException("Invalid voter ID.");
        }

        if (electionId <= 0) {
            throw new SQLException("Invalid election ID.");
        }

        if (candidateIds == null || candidateIds.isEmpty()) {
            throw new SQLException("No candidates selected.");
        }

        if (!voterService.verifyVoter(voterId.trim())) {
            throw new SQLException(
                "Voter is not registered or does not exist."
            );
        }

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException(
                    "Database connection failed."
                );
            }

            con.setAutoCommit(false);

            try {

                String electionSQL =
                    "SELECT status, start_datetime, end_datetime "
                    + "FROM elections "
                    + "WHERE election_id = ? FOR UPDATE";

                try (PreparedStatement pst =
                        con.prepareStatement(electionSQL)) {

                    pst.setInt(1, electionId);

                    try (ResultSet rs = pst.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                "Election not found."
                            );
                        }

                        String status = rs.getString("status");

                        Timestamp start =
                            rs.getTimestamp("start_datetime");

                        Timestamp end =
                            rs.getTimestamp("end_datetime");

                        LocalDateTime now =
                            LocalDateTime.now();

                        boolean open =
                            "ONGOING".equalsIgnoreCase(status)
                            && start != null
                            && end != null
                            && !now.isBefore(
                                start.toLocalDateTime()
                            )
                            && now.isBefore(
                                end.toLocalDateTime()
                            );

                        if (!open) {
                            throw new SQLException(
                                "This election is not open for voting."
                            );
                        }
                    }
                }

                String voterSQL =
                    "SELECT voter_id FROM voters "
                    + "WHERE voter_id = ? AND registered = 1 "
                    + "FOR UPDATE";

                try (PreparedStatement pst =
                        con.prepareStatement(voterSQL)) {

                    pst.setString(1, voterId.trim());

                    try (ResultSet rs = pst.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                "Voter is not registered."
                            );
                        }
                    }
                }

                String duplicateSQL =
                    "SELECT COUNT(*) FROM voter_election_status "
                    + "WHERE voter_id = ? AND election_id = ?";

                try (PreparedStatement pst =
                        con.prepareStatement(duplicateSQL)) {

                    pst.setString(1, voterId.trim());
                    pst.setInt(2, electionId);

                    try (ResultSet rs = pst.executeQuery()) {

                        if (rs.next() && rs.getInt(1) > 0) {
                            throw new SQLException(
                                "You have already voted in this election."
                            );
                        }
                    }
                }

                Set<String> uniqueCandidates =
                    new HashSet<>();

                Map<Integer, Integer> positionCounts =
                    new HashMap<>();

                String candidateSQL =
                    "SELECT ep.position_id, ep.max_selections "
                    + "FROM candidates c "
                    + "INNER JOIN election_positions ep "
                    + "ON c.position_id = ep.position_id "
                    + "WHERE c.candidate_id = ? "
                    + "AND ep.election_id = ?";

                for (String candidateId : candidateIds) {

                    if (candidateId == null
                            || candidateId.trim().isEmpty()
                            || !uniqueCandidates.add(candidateId)) {

                        throw new SQLException(
                            "Duplicate or invalid candidate selection."
                        );
                    }

                    try (PreparedStatement pst =
                            con.prepareStatement(candidateSQL)) {

                        pst.setString(1, candidateId);
                        pst.setInt(2, electionId);

                        try (ResultSet rs = pst.executeQuery()) {

                            if (!rs.next()) {
                                throw new SQLException(
                                    "Candidate does not belong "
                                    + "to the selected election."
                                );
                            }

                            int positionId =
                                rs.getInt("position_id");

                            int maxSelections =
                                rs.getInt("max_selections");

                            int count =
                                positionCounts.getOrDefault(
                                    positionId, 0
                                ) + 1;

                            if (count > maxSelections) {
                                throw new SQLException(
                                    "Maximum selections exceeded "
                                    + "for a position."
                                );
                            }

                            positionCounts.put(
                                positionId, count
                            );
                        }
                    }
                }

                String insertVoteSQL =
                    "INSERT INTO votes "
                    + "(voter_id, election_id, candidate_id, timestamp) "
                    + "VALUES (?, ?, ?, CURRENT_TIMESTAMP)";

                try (PreparedStatement pst =
                        con.prepareStatement(insertVoteSQL)) {

                    for (String candidateId : candidateIds) {

                        pst.setString(1, voterId.trim());
                        pst.setInt(2, electionId);
                        pst.setString(3, candidateId);

                        pst.addBatch();
                    }

                    pst.executeBatch();
                }

                String insertStatusSQL =
                    "INSERT INTO voter_election_status "
                    + "(voter_id, election_id, voted_at) "
                    + "VALUES (?, ?, CURRENT_TIMESTAMP)";

                try (PreparedStatement pst =
                        con.prepareStatement(insertStatusSQL)) {

                    pst.setString(1, voterId.trim());
                    pst.setInt(2, electionId);

                    pst.executeUpdate();
                }

                con.commit();

            } catch (SQLException ex) {

                con.rollback();
                throw ex;

            } finally {

                con.setAutoCommit(true);
            }
        }
    }
}
