package Services;

import Database.DBConnection;
import DataStructures.VotingGraph;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.LinkedHashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class VotingService {

    private VoterService voterService;

    private static final VotingGraph votingGraph =
            new VotingGraph();

    public VotingService() {
        voterService = new VoterService();
    }

    public VotingGraph getVotingGraph() {
        return votingGraph;
    }

    public boolean hasAlreadyVoted(
            String voterId, int electionId) throws SQLException {

        String sql =
                "SELECT COUNT(*) FROM voter_election_status "
                + "WHERE voter_id = ? AND election_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setString(1, voterId);
                pst.setInt(2, electionId);

                try (ResultSet rs = pst.executeQuery()) {
                    return rs.next() && rs.getInt(1) > 0;
                }
            }
        }
    }

    public boolean isVotingOpen(int electionId) throws SQLException {

        String sql =
                "SELECT status, start_datetime, end_datetime "
                + "FROM elections WHERE election_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setInt(1, electionId);

                try (ResultSet rs = pst.executeQuery()) {

                    if (rs.next()) {

                        String status = rs.getString("status");
                        Timestamp start = rs.getTimestamp("start_datetime");
                        Timestamp end = rs.getTimestamp("end_datetime");

                        LocalDateTime now = LocalDateTime.now();

                        return status != null
                                && status.equalsIgnoreCase("ONGOING")
                                && start != null
                                && end != null
                                && !now.isBefore(start.toLocalDateTime())
                                && now.isBefore(end.toLocalDateTime());
                    }
                }
            }
        }

        return false;
    }

    public String getVotingEligibilityError(
            String voterId, int electionId) throws SQLException {

        if (voterId == null || voterId.trim().isEmpty()) {
            return "Invalid voter ID.";
        }

        String sql =
                "SELECT v.birthdate, v.registered, e.election_type, "
                + "e.start_datetime "
                + "FROM voters v "
                + "CROSS JOIN elections e "
                + "WHERE v.voter_id = ? AND e.election_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setString(1, voterId.trim());
                pst.setInt(2, electionId);

                try (ResultSet rs = pst.executeQuery()) {

                    if (!rs.next()) {
                        return "Voter or election record could not be found.";
                    }

                    if (!rs.getBoolean("registered")) {
                        return "Your voter registration is not active.";
                    }

                    java.sql.Date birthdate = rs.getDate("birthdate");
                    String electionType = rs.getString("election_type");
                    Timestamp start = rs.getTimestamp("start_datetime");

                    if (birthdate == null || start == null
                            || electionType == null) {
                        return "Election eligibility information is incomplete.";
                    }

                    LocalDate birthDate = birthdate.toLocalDate();
                    LocalDate electionDate =
                            start.toLocalDateTime().toLocalDate();

                    if (birthDate.isAfter(electionDate)) {
                        return "Your registered birthdate is invalid.";
                    }

                    int age = Period.between(
                            birthDate, electionDate
                    ).getYears();

                    String type = electionType.trim().toUpperCase();

                    if (type.contains("SK")) {

                        if (age < 15 || age > 30) {
                            return "You are not eligible for this SK election. "
                                    + "The required age is 15 to 30 years old "
                                    + "on the election start date.";
                        }

                    } else if (type.contains("BARANGAY")
                            || type.contains("LOCAL")
                            || type.contains("NATIONAL")) {

                        if (age < 18) {
                            return "You are not eligible for this election. "
                                    + "You must be at least 18 years old "
                                    + "on the election start date.";
                        }

                    } else {
                        return "The election type could not be verified. "
                                + "Please contact the administrator.";
                    }
                }
            }
        }

        return null;
    }

    public Timestamp submitVotes(
            String voterId,
            int electionId,
            List<String> candidateIds) throws SQLException {

        System.out.println("submitVotes() was called.");

        if (voterId == null || voterId.trim().isEmpty()) {
            throw new SQLException("Invalid voter ID.");
        }

        voterId = voterId.trim();

        if (electionId <= 0) {
            throw new SQLException("Invalid election ID.");
        }

        if (candidateIds == null || candidateIds.isEmpty()) {
            throw new SQLException("No candidates selected.");
        }

        if (!voterService.verifyVoter(voterId)) {
            throw new SQLException(
                    "Voter is not registered or does not exist."
            );
        }

        Connection con = DBConnection.getConnection();

        if (con == null) {
            throw new SQLException("Database connection failed.");
        }

        try {
            con.setAutoCommit(false);

            String electionSQL =
                    "SELECT status, election_type, start_datetime, end_datetime "
                    + "FROM elections WHERE election_id = ? FOR UPDATE";

            String electionType;
            Timestamp start;
            Timestamp end;

            try (PreparedStatement pst =
                    con.prepareStatement(electionSQL)) {

                pst.setInt(1, electionId);

                try (ResultSet rs = pst.executeQuery()) {

                    if (!rs.next()) {
                        throw new SQLException("Election not found.");
                    }

                    String status = rs.getString("status");
                    electionType = rs.getString("election_type");
                    start = rs.getTimestamp("start_datetime");
                    end = rs.getTimestamp("end_datetime");

                    LocalDateTime now = LocalDateTime.now();

                    boolean open =
                            "ONGOING".equalsIgnoreCase(status)
                            && start != null
                            && end != null
                            && !now.isBefore(start.toLocalDateTime())
                            && now.isBefore(end.toLocalDateTime());

                    if (!open) {
                        throw new SQLException(
                                "This election is no longer open for voting."
                        );
                    }
                }
            }

            if (electionType == null || start == null) {
                throw new SQLException(
                        "Election eligibility information is incomplete."
                );
            }

            String voterSQL =
                    "SELECT birthdate FROM voters "
                    + "WHERE voter_id = ? AND registered = 1 FOR UPDATE";

            try (PreparedStatement pst =
                    con.prepareStatement(voterSQL)) {

                pst.setString(1, voterId);

                try (ResultSet rs = pst.executeQuery()) {

                    if (!rs.next()) {
                        throw new SQLException(
                                "Voter is not registered."
                        );
                    }

                    java.sql.Date birthdate = rs.getDate("birthdate");

                    if (birthdate == null) {
                        throw new SQLException(
                                "Your birthdate is not registered."
                        );
                    }

                    LocalDate birthDate = birthdate.toLocalDate();
                    LocalDate electionDate =
                            start.toLocalDateTime().toLocalDate();

                    if (birthDate.isAfter(electionDate)) {
                        throw new SQLException(
                                "Your registered birthdate is invalid."
                        );
                    }

                    int age = Period.between(
                            birthDate, electionDate
                    ).getYears();

                    String type = electionType.trim().toUpperCase();

                    if (type.contains("SK")) {

                        if (age < 15 || age > 30) {
                            throw new SQLException(
                                    "You are not eligible for this SK election. "
                                    + "The required age is 15 to 30 years old "
                                    + "on the election start date."
                            );
                        }

                    } else if (type.contains("BARANGAY")
                            || type.contains("LOCAL")
                            || type.contains("NATIONAL")) {

                        if (age < 18) {
                            throw new SQLException(
                                    "You must be at least 18 years old "
                                    + "on the election start date."
                            );
                        }

                    } else {
                        throw new SQLException(
                                "The election type could not be verified."
                        );
                    }
                }
            }

            String duplicateSQL =
                    "SELECT COUNT(*) FROM voter_election_status "
                    + "WHERE voter_id = ? AND election_id = ?";

            try (PreparedStatement pst =
                    con.prepareStatement(duplicateSQL)) {

                pst.setString(1, voterId);
                pst.setInt(2, electionId);

                try (ResultSet rs = pst.executeQuery()) {

                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new SQLException(
                                "You have already voted in this election."
                        );
                    }
                }
            }

            Set<String> uniqueCandidates = new LinkedHashSet<>();
            Map<Integer, Integer> positionCounts = new HashMap<>();

            String candidateSQL =
                    "SELECT ep.position_id, ep.max_selections "
                    + "FROM candidates c "
                    + "INNER JOIN election_positions ep "
                    + "ON c.position_id = ep.position_id "
                    + "WHERE c.candidate_id = ? "
                    + "AND ep.election_id = ?";

            for (String candidateId : candidateIds) {

                if (candidateId == null || candidateId.trim().isEmpty()) {
                    throw new SQLException(
                            "Duplicate or invalid candidate selection."
                    );
                }

                String cleanCandidateId = candidateId.trim();

                if (!uniqueCandidates.add(cleanCandidateId)) {
                    throw new SQLException(
                            "Duplicate or invalid candidate selection."
                    );
                }

                try (PreparedStatement pst =
                        con.prepareStatement(candidateSQL)) {

                    pst.setString(1, cleanCandidateId);
                    pst.setInt(2, electionId);

                    try (ResultSet rs = pst.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "Candidate does not belong "
                                    + "to the selected election."
                            );
                        }

                        int positionId = rs.getInt("position_id");
                        int maxSelections = rs.getInt("max_selections");

                        int count =
                                positionCounts.getOrDefault(positionId, 0) + 1;

                        if (count > maxSelections) {
                            throw new SQLException(
                                    "Maximum selections exceeded "
                                    + "for a position."
                            );
                        }

                        positionCounts.put(positionId, count);
                    }
                }
            }

            Timestamp voteTimestamp;

            try (PreparedStatement pst =
                    con.prepareStatement("SELECT CURRENT_TIMESTAMP")) {

                try (ResultSet rs = pst.executeQuery()) {

                    if (!rs.next()) {
                        throw new SQLException(
                                "Unable to retrieve vote timestamp."
                        );
                    }

                    voteTimestamp = rs.getTimestamp(1);
                }
            }

            String insertVoteSQL =
                    "INSERT INTO votes "
                    + "(voter_id, election_id, candidate_id, `timestamp`) "
                    + "VALUES (?, ?, ?, ?)";

            try (PreparedStatement pst =
                    con.prepareStatement(insertVoteSQL)) {

                for (String candidateId : uniqueCandidates) {

                    pst.setString(1, voterId);
                    pst.setInt(2, electionId);
                    pst.setString(3, candidateId);
                    pst.setTimestamp(4, voteTimestamp);

                    pst.addBatch();
                }

                pst.executeBatch();
            }

            String insertStatusSQL =
                    "INSERT INTO voter_election_status "
                    + "(voter_id, election_id, voted_at) "
                    + "VALUES (?, ?, ?)";

            try (PreparedStatement pst =
                    con.prepareStatement(insertStatusSQL)) {

                pst.setString(1, voterId);
                pst.setInt(2, electionId);
                pst.setTimestamp(3, voteTimestamp);
                pst.executeUpdate();
            }

            con.commit();

            System.out.println("Database vote committed successfully!");

            return voteTimestamp;

        } catch (SQLException ex) {

            try {
                con.rollback();
            } catch (SQLException rollbackEx) {
                ex.addSuppressed(rollbackEx);
            }

            throw ex;

        } finally {

            try {
                con.setAutoCommit(true);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }

            try {
                con.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }
}
