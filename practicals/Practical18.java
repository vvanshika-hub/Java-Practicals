import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Practical18 {
    public static void main(String[] args) throws Exception {
        List<Integer> scores = new ArrayList<>(Arrays.asList(72, 98, 34, 85, 72, 61, 85));
        Stream<Integer> passingScores = scores.stream()
                .filter(score -> score >= 40)
                .distinct()
                .sorted(Comparator.reverseOrder());

        // The stream starts reading the list at collect(), so the late score counts.
        scores.add(92);
        List<String> nextThree = passingScores.skip(1).limit(3)
                .map(score -> score + "%")
                .collect(Collectors.toList());

        System.out.println("Scores: " + scores);
        System.out.println("Next three passing scores after the highest: " + nextThree);
        System.out.println("Count: " + scores.stream().count());
        System.out.println("Minimum: " + scores.stream().min(Integer::compareTo).orElseThrow());
        System.out.println("Maximum: " + scores.stream().max(Integer::compareTo).orElseThrow());
        System.out.println("First score: " + scores.stream().findFirst().orElseThrow());
        System.out.println("Any failures? " + scores.stream().anyMatch(score -> score < 40));

        int loopSum = 0;
        for (int score : scores) {
            loopSum += score;
        }
        int streamSum = scores.stream().reduce(0, Integer::sum);
        System.out.println("Loop sum: " + loopSum);
        System.out.println("Stream sum: " + streamSum);
        String summary = "Next three scores: " + nextThree + ", total marks: " + streamSum;
        LabDb.saveResult(18, summary);
    }
}
