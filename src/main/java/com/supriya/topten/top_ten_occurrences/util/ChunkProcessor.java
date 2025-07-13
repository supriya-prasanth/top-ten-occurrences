package com.supriya.topten.top_ten_occurrences.util;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.regex.Pattern;

public class ChunkProcessor implements Callable<Map<String, Integer>> {

    private final List<String> lines;
    //this regex splits on anything except letters, numbers, hyphens, and apostrophes
    private static final Pattern WORD_SPLIT_REGEX = Pattern.compile("[^\\w'-]+");

    public ChunkProcessor(List<String> lines) {
        this.lines = lines;
    }

    @Override
    public Map<String, Integer> call() throws Exception {
        Map<String, Integer> wordCount = new HashMap<>();

        for (String line : lines) {
            String[] words = WORD_SPLIT_REGEX.split(line.toLowerCase(Locale.ENGLISH));
            for (String word : words) {
                if (!word.isBlank()) {
                    wordCount.merge(word, 1, Integer::sum);
                }
            }
        }
        return wordCount;
    }
}
