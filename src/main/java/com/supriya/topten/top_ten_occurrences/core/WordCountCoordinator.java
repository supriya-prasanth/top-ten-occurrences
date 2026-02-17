package com.supriya.topten.top_ten_occurrences.core;

import com.supriya.topten.top_ten_occurrences.filetype.FileReaderFactory;
import com.supriya.topten.top_ten_occurrences.filetype.LineReader;
import com.supriya.topten.top_ten_occurrences.util.ChunkProcessor;
import com.supriya.topten.top_ten_occurrences.util.ChunkProgressManager;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.IntStream;

@Slf4j
public class WordCountCoordinator {

    private final File inputFile;
    private final int linesPerChunk;
    private final String progressFilepath;

    public WordCountCoordinator(File file, int linesPerChunk, int threadPoolSize, String progressFilepath) {
        this.inputFile = file;
        this.linesPerChunk = linesPerChunk;
        this.progressFilepath = progressFilepath;
    }

    public Map<String, Integer> processFile() throws IOException {
        log.info("Starting word count process for file: {}", inputFile.getName());
        LineReader reader = FileReaderFactory.getReader(inputFile, linesPerChunk);

        // load existing progress if any - supports break and resume
        ChunkProgressManager chunkProgressManager = new ChunkProgressManager(progressFilepath);
        Set<Integer> completedChunks = chunkProgressManager.getCompletedChunks();
        int totalChunks = reader.getTotalChunks();
        log.info("Total chunks to process: {}", totalChunks);

        // shared concurrent map — all chunks write directly into this
        ConcurrentMap<String, Integer> wordCounts = new ConcurrentHashMap<>();

        // read all chunk data upfront (readers now hold lines in memory, so this is fast)
        Map<Integer, List<String>> chunkData = new HashMap<>();
        for (int i = 0; i < totalChunks; i++) {
            if (!completedChunks.contains(i)) {
                chunkData.put(i, reader.readChunk(i));
            } else {
                log.debug("Skipping already completed chunk: {}", i);
            }
        }

        // process chunks in parallel using parallelStream
        chunkData.entrySet().parallelStream().forEach(entry -> {
            int chunkIndex = entry.getKey();
            new ChunkProcessor(entry.getValue(), wordCounts).process();
            try {
                chunkProgressManager.markChunkCompleted(chunkIndex);
            } catch (IOException e) {
                log.error("Failed to mark chunk {} as completed", chunkIndex, e);
            }
        });

        log.info("Word count completed. Total unique words: {}", wordCounts.size());
        return wordCounts;
    }
}
