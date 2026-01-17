import java.util.*;

public class RecommendationEngine {

    static Map<String, Map<String, Integer>> userRatings = new HashMap<>();

    public static void main(String[] args) {

        addSampleData();

        Scanner sc = new Scanner(System.in);
        System.out.println("Enter user name (Vishnu, Varun or Yashas): ");
        String targetUser = sc.nextLine();

        Map<String, Double> similarities = calculateSimilarities(targetUser);

        List<String> recommendations = generateRecommendations(targetUser, similarities);

        System.out.println("\nRecommendations for " + targetUser + ":");

        if (recommendations.isEmpty()) {
            System.out.println(targetUser + " watched all movies");
        } else {
            for (String item : recommendations) {
                System.out.println("- " + item);
            }
        }

        sc.close();
    }

    private static void addSampleData() {

        userRatings.put("Vishnu", new HashMap<>(Map.of(
            "Hi Naana", 5,
            "Bleach", 3,
            "Kirik party", 4
        )));

        userRatings.put("Varun", new HashMap<>(Map.of(
            "Kirik party", 4,
            "Hi Naana", 5
        )));

        userRatings.put("Yashas", new HashMap<>(Map.of(
            "Bleach", 4,
            "Kirik party", 5
        )));
    }

    private static Map<String, Double> calculateSimilarities(String targetUser) {

        Map<String, Double> scores = new HashMap<>();

        for (String otherUser : userRatings.keySet()) {
            if (!otherUser.equals(targetUser)) {
                double sim = cosineSimilarity(
                        userRatings.get(targetUser),
                        userRatings.get(otherUser)
                );
                scores.put(otherUser, sim);
            }
        }

        return scores;
    }

    private static double cosineSimilarity(Map<String, Integer> user1, Map<String, Integer> user2) {

        double dot = 0, mag1 = 0, mag2 = 0;

        for (String item : user1.keySet()) {
            int r1 = user1.get(item);
            int r2 = user2.getOrDefault(item, 0);

            dot += r1 * r2;
            mag1 += r1 * r1;
            mag2 += r2 * r2;
        }

        if (mag1 == 0 || mag2 == 0) return 0;

        return dot / (Math.sqrt(mag1) * Math.sqrt(mag2));
    }

    private static List<String> generateRecommendations(String target, Map<String, Double> sims) {

        Map<String, Integer> targetRatings = userRatings.get(target);
        Map<String, Double> scores = new HashMap<>();

        for (String user : sims.keySet()) {
            double similarity = sims.get(user);

            for (String item : userRatings.get(user).keySet()) {

                if (!targetRatings.containsKey(item)) {
                    scores.put(item, scores.getOrDefault(item, 0.0) + similarity);
                }
            }
        }

        List<String> recs = new ArrayList<>(scores.keySet());
        recs.sort((a, b) -> Double.compare(scores.get(b), scores.get(a)));

        return recs;
    }
}