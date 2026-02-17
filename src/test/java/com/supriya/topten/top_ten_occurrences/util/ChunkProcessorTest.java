package com.supriya.topten.top_ten_occurrences.util;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.junit.jupiter.api.Assertions.*;

class ChunkProcessorTest {

    @Test
    void testBasicWordCount() {
        List<String> lines = List.of(
                "This is test line.",
                "This is a web application that count the top ten words in a txt, json or csv file.",
                "The application can be run from cli as well"
        );

        ConcurrentMap<String, Integer> result = new ConcurrentHashMap<>();
        new ChunkProcessor(lines, result).process();

        assertEquals(2, result.getOrDefault("this", 0));
        assertEquals(2, result.getOrDefault("is", 0));
        assertEquals(2, result.getOrDefault("application", 0));
        assertEquals(1, result.getOrDefault("json", 0));
        assertEquals(1, result.getOrDefault("cli", 0));
        assertTrue(result.size() > 0);
    }

    @Test
    void testEmptyInput() {
        ConcurrentMap<String, Integer> result = new ConcurrentHashMap<>();
        new ChunkProcessor(List.of(), result).process();
        assertTrue(result.isEmpty());
    }

    @Test
    void testBoundaryPunctuationIsStripped() {
        List<String> lines = List.of("'hello' world- -test-word");

        ConcurrentMap<String, Integer> result = new ConcurrentHashMap<>();
        new ChunkProcessor(lines, result).process();

        assertTrue(result.containsKey("hello"), "Leading/trailing apostrophes should be stripped");
        assertFalse(result.containsKey("'hello'"), "Word should not include boundary apostrophes");
        assertTrue(result.containsKey("test-word"), "Hyphenated words should be preserved");
    }

    @Test
    void testDigitsAreExcluded() {
        List<String> lines = List.of("hello 123 world456 test");

        ConcurrentMap<String, Integer> result = new ConcurrentHashMap<>();
        new ChunkProcessor(lines, result).process();

        assertFalse(result.containsKey("123"), "Standalone numbers should be excluded");
        assertTrue(result.containsKey("hello"));
        assertTrue(result.containsKey("test"));
    }
}
