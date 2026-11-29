
package DataStructures;

import Model.Voter;

public class VoterHashTable {

    private static class Node {

        Voter voter;
        Node next;

        Node(Voter voter) {
            this.voter = voter;
            this.next = null;
        }
    }

    private Node[] table;
    private int size;

    public VoterHashTable() {
        table = new Node[100];
        size = 0;
    }

    private int hash(String voterId) {

        return Math.abs(voterId.hashCode())
                % table.length;
    }

    public void insert(Voter voter) {

        if (voter == null || voter.getVoterId() == null) {
            return;
        }

        int index = hash(voter.getVoterId());

        Node current = table[index];

        while (current != null) {

            if (current.voter.getVoterId()
                    .equals(voter.getVoterId())) {

                current.voter = voter;
                return;
            }

            current = current.next;
        }

        Node newNode = new Node(voter);

        newNode.next = table[index];
        table[index] = newNode;

        size++;
    }

    public Voter search(String voterId) {

        if (voterId == null) {
            return null;
        }

        int index = hash(voterId);

        Node current = table[index];

        while (current != null) {

            if (current.voter.getVoterId()
                    .equals(voterId)) {

                return current.voter;
            }

            current = current.next;
        }

        return null;
    }

    public boolean contains(String voterId) {
        return search(voterId) != null;
    }

    public boolean isRegistered(String voterId) {

        Voter voter = search(voterId);

        return voter != null && voter.isRegistered();
    }

    public void remove(String voterId) {

        if (voterId == null) {
            return;
        }

        int index = hash(voterId);

        Node current = table[index];
        Node previous = null;

        while (current != null) {

            if (current.voter.getVoterId()
                    .equals(voterId)) {

                if (previous == null) {
                    table[index] = current.next;
                } else {
                    previous.next = current.next;
                }

                size--;
                return;
            }

            previous = current;
            current = current.next;
        }
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {

        table = new Node[100];
        size = 0;
    }
}


