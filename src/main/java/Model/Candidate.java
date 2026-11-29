package Model;

public class Candidate {

    private String candidateId;
    private String name;
    private String party;
    private int positionId;
    private String positionName;
    private int votesReceived;

    public Candidate(String candidateId, String name,
                     String party, int positionId,
                     String positionName) {

        this.candidateId = candidateId;
        this.name = name;
        this.party = party;
        this.positionId = positionId;
        this.positionName = positionName;
        this.votesReceived = 0;
    }

    public String getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(String candidateId) {
        this.candidateId = candidateId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getParty() {
        return party;
    }

    public void setParty(String party) {
        this.party = party;
    }

    public int getPositionId() {
        return positionId;
    }

    public void setPositionId(int positionId) {
        this.positionId = positionId;
    }

    public String getPositionName() {
        return positionName;
    }

    public void setPositionName(String positionName) {
        this.positionName = positionName;
    }

    public int getVotesReceived() {
        return votesReceived;
    }

    public void setVotesReceived(int votesReceived) {
        this.votesReceived = votesReceived;
    }

    @Override
    public String toString() {
        return candidateId + " - " + name + " (" + party + ")";
    }
}