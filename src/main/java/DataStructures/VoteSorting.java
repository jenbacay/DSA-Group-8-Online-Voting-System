package DataStructures;

import Model.Candidate;
import java.util.List;

public class VoteSorting {

    public static void bubbleSort(
            List<Candidate> candidates) {

        if (candidates == null) {
            return;
        }

        int n = candidates.size();

        for (int i = 0; i < n - 1; i++) {

            boolean swapped = false;

            for (int j = 0; j < n - i - 1; j++) {

                Candidate first = candidates.get(j);
                Candidate second = candidates.get(j + 1);

                if (first.getVotesReceived()
                        < second.getVotesReceived()) {

                    candidates.set(j, second);
                    candidates.set(j + 1, first);

                    swapped = true;
                }
            }

            if (!swapped) {
                break;
            }
        }
    }
}
