package com.supriya.topten.top_ten_occurrences.util;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;
import java.util.regex.Pattern;

public class ChunkProcessor {

    private final List<String> lines;
    private final ConcurrentMap<String, Integer> sharedWordCounts;
    // splits on anything except letters, hyphens, and apostrophes
    private static final Pattern WORD_SPLIT_REGEX = Pattern.compile("[^a-zA-Z'-]+");
    // strips leading/trailing apostrophes and hyphens
    private static final Pattern BOUNDARY_PUNCTUATION = Pattern.compile("^['-]+|['-]+$");

    public ChunkProcessor(List<String> lines, ConcurrentMap<String, Integer> sharedWordCounts) {
        this.lines = lines;
        this.sharedWordCounts = sharedWordCounts;
    }

    public void process() {
        for (String line : lines) {
            String[] words = WORD_SPLIT_REGEX.split(line.toLowerCase(Locale.ENGLISH));
            for (String word : words) {
                String cleaned = BOUNDARY_PUNCTUATION.matcher(word).replaceAll("");
                if (!cleaned.isEmpty()) {
                    sharedWordCounts.merge(cleaned, 1, Integer::sum);
                }
            }
        }
    }
}
