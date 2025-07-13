package com.supriya.topten.top_ten_occurrences.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ChunkProgressManagerTest {
    private static final Path testLogPath = Paths.get("test_progress.log");
    private ChunkProgressManager manager;

    @BeforeEach
    void setUp() throws IOException {
        Files.deleteIfExists(testLogPath);
        manager = new ChunkProgressManager(testLogPath.toString());
    }

    @Test
    void testInitialCompletedChunksIsEmpty() throws IOException {
        Set<Integer> chunks = manager.getCompletedChunks();
        assertTrue(chunks.isEmpty());
    }

    @Test
    void testMarkChunkCompletedAndRead() throws IOException {
        manager.markChunkCompleted(1);
        manager.markChunkCompleted(3);
        Set<Integer> chunks = manager.getCompletedChunks();
        assertTrue(chunks.contains(1));
        assertTrue(chunks.contains(3));
        assertEquals(2, chunks.size());
    }

    @Test
    void testIgnoreInvalidLines() throws IOException {
        Files.writeString(testLogPath, "1\nabc\n3\n", StandardOpenOption.APPEND);
        Set<Integer> chunks = manager.getCompletedChunks();
        assertTrue(chunks.contains(1));
        assertTrue(chunks.contains(3));
        assertFalse(chunks.contains(0));
    }

    @AfterEach
    void tearDown() throws IOException {
        Files.deleteIfExists(testLogPath);
    }
}
