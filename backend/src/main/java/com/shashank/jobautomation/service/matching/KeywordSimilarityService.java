package com.shashank.jobautomation.service.matching;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class KeywordSimilarityService {

    private static final Pattern WORD_SPLIT_PATTERN = Pattern.compile("[^a-zA-Z0-9+#]+");

    // Comprehensive list of English stop words
    private static final Set<String> STOP_WORDS = Set.of(
        "a", "about", "above", "after", "again", "against", "all", "am", "an", "and", "any", "are", "aren't",
        "as", "at", "be", "because", "been", "before", "being", "below", "between", "both", "but", "by", "can't",
        "cannot", "could", "couldn't", "did", "didn't", "do", "does", "doesn't", "doing", "don't", "down", "during",
        "each", "few", "for", "from", "further", "had", "hadn't", "has", "hasn't", "have", "haven't", "having",
        "he", "he'd", "he'll", "he's", "her", "here", "here's", "hers", "herself", "him", "himself", "his", "how",
        "how's", "i", "i'd", "i'll", "i'm", "i've", "if", "in", "into", "is", "isn't", "it", "it's", "its", "itself",
        "let's", "me", "more", "most", "mustn't", "my", "myself", "no", "nor", "not", "of", "off", "on", "once", "only",
        "or", "other", "ought", "our", "ours", "ourselves", "out", "over", "own", "same", "shan't", "she", "she'd",
        "she'll", "she's", "should", "shouldn't", "so", "some", "such", "than", "that", "that's", "the", "their",
        "theirs", "them", "themselves", "then", "there", "there's", "these", "they", "they'd", "they'll", "they're",
        "they've", "this", "those", "through", "to", "too", "under", "until", "up", "very", "was", "wasn't", "we",
        "we'd", "we'll", "we're", "we've", "were", "weren't", "what", "what's", "when", "when's", "where", "where's",
        "which", "while", "who", "who's", "whom", "why", "why's", "with", "won't", "would", "wouldn't", "you",
        "you'd", "you'll", "you're", "you've", "your", "yours", "yourself", "yourselves", "will", "shall", "must",
        "also", "etc", "e.g", "i.e", "including", "across", "well"
    );

    /**
     * Calculates the Cosine Similarity score (0.0 to 100.0) between two text documents.
     */
    public double calculateCosineSimilarity(String textA, String textB) {
        if (textA == null || textB == null || textA.isBlank() || textB.isBlank()) {
            return 0.0;
        }

        Map<String, Integer> freqA = getTermFrequencies(textA);
        Map<String, Integer> freqB = getTermFrequencies(textB);

        if (freqA.isEmpty() || freqB.isEmpty()) {
            return 0.0;
        }

        Set<String> allTerms = new HashSet<>(freqA.keySet());
        allTerms.addAll(freqB.keySet());

        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (String term : allTerms) {
            int countA = freqA.getOrDefault(term, 0);
            int countB = freqB.getOrDefault(term, 0);

            dotProduct += countA * countB;
            normA += countA * countA;
            normB += countB * countB;
        }

        if (normA == 0.0 || normB == 0.0) {
            return 0.0;
        }

        double cosine = dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
        // Clamp to [0.0, 1.0] and scale to 100.0
        double score = Math.max(0.0, Math.min(1.0, cosine)) * 100.0;
        return Math.round(score * 10.0) / 10.0;
    }

    /**
     * Extracts token frequencies excluding stop words and single-character tokens.
     */
    public Map<String, Integer> getTermFrequencies(String text) {
        Map<String, Integer> frequencies = new HashMap<>();
        String[] tokens = WORD_SPLIT_PATTERN.split(text.toLowerCase());

        for (String token : tokens) {
            String trimmed = token.trim();
            if (trimmed.length() > 1 && !STOP_WORDS.contains(trimmed) && !trimmed.matches("^\\d+$")) {
                frequencies.merge(trimmed, 1, Integer::sum);
            }
        }
        return frequencies;
    }

    /**
     * Identifies the top overlapping contextual keywords between two texts.
     */
    public List<String> getTopOverlappingKeywords(String textA, String textB, int limit) {
        Map<String, Integer> freqA = getTermFrequencies(textA);
        Map<String, Integer> freqB = getTermFrequencies(textB);

        return freqA.keySet().stream()
            .filter(freqB::containsKey)
            .sorted((t1, t2) -> Integer.compare(
                freqA.get(t2) * freqB.get(t2),
                freqA.get(t1) * freqB.get(t1)
            ))
            .limit(limit)
            .collect(Collectors.toList());
    }
}
