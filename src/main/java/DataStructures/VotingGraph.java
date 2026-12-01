package DataStructures;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VotingGraph {

    private Map<String, List<String>> adjacencyList;

    public VotingGraph() {
        adjacencyList = new HashMap<>();
    }

    public void addVoter(String voterId) {

        if (voterId != null && !voterId.trim().isEmpty()) {
            adjacencyList.putIfAbsent(
                    voterId.trim(), new ArrayList<>()
            );
        }
    }

    public void addCandidateConnection(
            String voterId, String candidateId) {

        if (voterId == null || voterId.trim().isEmpty()
                || candidateId == null
                || candidateId.trim().isEmpty()) {
            return;
        }

        voterId = voterId.trim();
        candidateId = candidateId.trim();

        addVoter(voterId);

        List<String> candidates = adjacencyList.get(voterId);

        if (!candidates.contains(candidateId)) {
            candidates.add(candidateId);
        }
    }

    public List<String> getCandidates(String voterId) {

        if (voterId == null
                || !adjacencyList.containsKey(voterId.trim())) {
            return new ArrayList<>();
        }

        return new ArrayList<>(
                adjacencyList.get(voterId.trim())
        );
    }

    public boolean hasConnection(
            String voterId, String candidateId) {

        if (voterId == null || candidateId == null
                || !adjacencyList.containsKey(voterId.trim())) {
            return false;
        }

        return adjacencyList.get(voterId.trim())
                .contains(candidateId.trim());
    }

    public void clearCandidates(String voterId) {

        if (voterId != null
                && adjacencyList.containsKey(voterId.trim())) {

            adjacencyList.put(
                    voterId.trim(), new ArrayList<>()
            );
        }
    }

    public void removeVoter(String voterId) {

        if (voterId != null) {
            adjacencyList.remove(voterId.trim());
        }
    }

    public int getVoterCount() {
        return adjacencyList.size();
    }

    public void displayGraph() {

        for (String voterId : adjacencyList.keySet()) {

            System.out.println(
                    voterId + " -> "
                    + adjacencyList.get(voterId)
            );
        }
    }

    public void clearGraph() {
        adjacencyList.clear();
    }
}
