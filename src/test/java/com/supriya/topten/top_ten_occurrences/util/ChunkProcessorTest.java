package com.supriya.topten.top_ten_occurrences.util;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ChunkProcessorTest {

    @Test
    void testBasicWordCount() throws Exception {
        List<String> lines = List.of(
                "This is test line.",
                "This is a web application that count the top ten words in a txt, json or csv file.",
                "The application can be run from cli as well"
        );

        ChunkProcessor processor = new ChunkProcessor(lines);
        Map<String, Integer> result = processor.call();

        assertEquals(2, result.getOrDefault("this", 0));
        assertEquals(2, result.getOrDefault("is", 0));
        assertEquals(2, result.getOrDefault("application", 0));
        assertEquals(1, result.getOrDefault("json", 0));
        assertEquals(1, result.getOrDefault("cli", 0));
        assertTrue(result.size() > 0);
    }

    @Test
    void testEmptyInput() throws Exception {
        ChunkProcessor processor = new ChunkProcessor(List.of());
        Map<String, Integer> result = processor.call();
        assertTrue(result.isEmpty());
    }
}
