
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class ChatbotEngine {

    private static class FAQEntry {
        String[] patterns;
        String answer;

        FAQEntry(String[] patterns, String answer) {
            this.patterns = patterns;
            this.answer = answer;
        }
    }

    private final ArrayList<FAQEntry> knowledgeBase =
            new ArrayList<>();

    private final Set<String> stopWords = Set.of(
            "is", "the", "a", "an", "are", "am",
            "what", "how", "who", "where", "when",
            "do", "does", "can", "could", "i",
            "you", "your", "me", "my", "to",
            "of", "for", "in", "on", "and"
    );

    public ChatbotEngine() {
        loadKnowledgeBase();
    }

    private void loadKnowledgeBase() {

        Path file = Paths.get("faq.txt");

        if (!Files.exists(file)) {
            System.out.println("faq.txt not found.");
            return;
        }

        try {
            List<String> lines = Files.readAllLines(file);

            for (String line : lines) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\|", 2);

                if (parts.length != 2) {
                    continue;
                }

                String[] patterns = parts[0].split(";");

                String answer = parts[1].trim();

                knowledgeBase.add(
                        new FAQEntry(patterns, answer)
                );
            }

            System.out.println("FAQ knowledge base loaded: "
                    + knowledgeBase.size() + " entries.");

        } catch (IOException e) {
            System.out.println("Error loading FAQ: "
                    + e.getMessage());
        }
    }

    // Text normalization and tokenization
    private Set<String> processText(String text) {

        String normalized = text.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", " ")
                .trim();

        Set<String> words = new HashSet<>();

        for (String word : normalized.split("\\s+")) {

            if (!word.isEmpty() && !stopWords.contains(word)) {
                words.add(word);
            }
        }

        return words;
    }

    // Calculate similarity between two sentences
    private double calculateSimilarity(
            String userQuestion, String storedQuestion) {

        String userNormalized = userQuestion.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", " ")
                .trim()
                .replaceAll("\\s+", " ");

        String storedNormalized = storedQuestion.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", " ")
                .trim()
                .replaceAll("\\s+", " ");

        if (userNormalized.equals(storedNormalized)) {
            return 1.0;
        }

        Set<String> userWords = processText(userQuestion);
        Set<String> storedWords = processText(storedQuestion);

        if (userWords.isEmpty() || storedWords.isEmpty()) {
            return 0.0;
        }

        Set<String> commonWords = new HashSet<>(userWords);
        commonWords.retainAll(storedWords);

        // Dice similarity score
        return (2.0 * commonWords.size())
                / (userWords.size() + storedWords.size());
    }

    // Find the most relevant answer
    public String getResponse(String question) {

        if (question == null || question.trim().isEmpty()) {
            return "Please enter a question.";
        }

        double bestScore = 0.0;
        String bestAnswer = null;

        for (FAQEntry entry : knowledgeBase) {

            for (String pattern : entry.patterns) {

                double score = calculateSimilarity(
                        question, pattern.trim());

                if (score > bestScore) {
                    bestScore = score;
                    bestAnswer = entry.answer;
                }
            }
        }

        // Minimum matching threshold
        if (bestScore >= 0.40 && bestAnswer != null) {
            return bestAnswer;
        }

        return "I'm sorry, I don't understand that question yet. "
                + "Please try asking in a different way.";
    }
}
