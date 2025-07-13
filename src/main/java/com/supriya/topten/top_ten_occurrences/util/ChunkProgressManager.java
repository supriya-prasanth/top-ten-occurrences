package com.supriya.topten.top_ten_occurrences.util;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
public class ChunkProgressManager {

    private final Path progressFilePath;

    public ChunkProgressManager(String filePath) throws IOException {
        this.progressFilePath = Paths.get(filePath);
        if (Files.notExists(progressFilePath)) {
            Files.createFile(progressFilePath);
            log.info("Progress log created: {}", filePath);
        } else {
            log.info("Using existing progress log: {}", filePath);
        }
    }

    public Set<Integer> getCompletedChunks() throws IOException {
        if (!Files.exists(progressFilePath)) return new HashSet<>();

        List<String> lines = Files.readAllLines(progressFilePath);
        Set<Integer> chunkIds = new HashSet<>();

        for (String line : lines) {
            line = line.trim();
            if (!line.isEmpty()) {
                try {
                    chunkIds.add(Integer.parseInt(line));
                } catch (NumberFormatException e) {
                    log.warn("Skipping invalid line in progress log: '{}'", line);
                }
            }
        }
        return chunkIds;
    }

    public synchronized void markChunkCompleted(int chunkIndex) throws IOException {
        try {
            Files.writeString(
                    progressFilePath,
                    chunkIndex + System.lineSeparator(),
                    StandardOpenOption.APPEND
            );
            log.debug("Chunk {} marked as completed.", chunkIndex);
        } catch (IOException e) {
            log.error("Failed to write chunk {} to progress log.", chunkIndex, e);
        }
    }

    public void reset() throws IOException {
        Files.deleteIfExists(progressFilePath);
    }

}
