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
                voterId, new ArrayList<>()
            );
        }
    }

    public void addCandidateConnection(
            String voterId, String candidateId) {

        if (voterId == null || candidateId == null) {
            return;
        }

        addVoter(voterId);

        List<String> candidates = adjacencyList.get(voterId);

        if (!candidates.contains(candidateId)) {
            candidates.add(candidateId);
        }
    }

    public List<String> getCandidates(String voterId) {

        if (!adjacencyList.containsKey(voterId)) {
            return new ArrayList<>();
        }

        return new ArrayList<>(
            adjacencyList.get(voterId)
        );
    }

    public boolean hasConnection(
            String voterId, String candidateId) {

        if (!adjacencyList.containsKey(voterId)) {
            return false;
        }

        return adjacencyList.get(voterId)
                .contains(candidateId);
    }

    public void removeVoter(String voterId) {
        adjacencyList.remove(voterId);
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
