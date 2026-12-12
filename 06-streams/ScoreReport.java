import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ScoreReport {
    public static void main(String[] args) {
        List<Integer> scores = new ArrayList<>(Arrays.asList(72, 98, 34, 85, 72, 61, 85));

        Stream<Integer> passingScores = scores.stream()
                .filter(score -> score >= 40)
                .distinct()
                .sorted(Comparator.reverseOrder());

        // The stream reads the list when collect runs, so the late score counts.
        scores.add(92);
        List<String> nextThree = passingScores
                .skip(1)
                .limit(3)
                .map(score -> score + "%")
                .collect(Collectors.toList());

        System.out.println("Scores: " + scores);
        System.out.println("Next three passing scores after the highest: " + nextThree);
    }
}
