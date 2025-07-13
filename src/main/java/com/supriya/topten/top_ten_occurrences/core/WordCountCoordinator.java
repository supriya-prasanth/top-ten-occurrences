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

@Slf4j
public class WordCountCoordinator {

    private final File inputFile;
    private final int linesPerChunk;
    private final int threadPoolSize;
    private final String progressFilepath;

    public WordCountCoordinator(File file, int linesPerChunk, int threadPoolSize, String progressFilepath) {
        this.inputFile = file;
        this.linesPerChunk = linesPerChunk;
        this.threadPoolSize = threadPoolSize;
        this.progressFilepath = progressFilepath;
    }

    public Map<String, Integer> processFile() throws IOException, InterruptedException, ExecutionException {
        log.info("Starting word count process for file: {}", inputFile.getName());
        LineReader reader= FileReaderFactory.getReader(inputFile, linesPerChunk);

        //to load existing progress if any- break and resume.
        ChunkProgressManager chunkProgressManager = new ChunkProgressManager(progressFilepath);
        Set<Integer> completedChunks = chunkProgressManager.getCompletedChunks();
        int totalChunks = reader.getTotalChunks();
        log.info("Total chunks to process: {}", totalChunks);

        //fixedThreadPool is chosen to control concurrency.
        ExecutorService executorService = Executors.newFixedThreadPool(threadPoolSize);
        List<Future<Map<String, Integer>>> futures = new ArrayList<>();

        for (int i = 0; i < totalChunks; i++) {
            if (completedChunks.contains(i)){
                log.debug("Skipping already completed chunk: {}", i);
                continue;
            }

            int chunkIndex = i;
            List<String> chunkLines = reader.readChunk(chunkIndex);
            ChunkProcessor chunkProcessor = new ChunkProcessor(chunkLines);

            //submits a Callable task per chunk and tracks the future
            Future<Map<String, Integer>> future = executorService.submit(() -> {
                Map<String, Integer> result = chunkProcessor.call();
                chunkProgressManager.markChunkCompleted(chunkIndex);
                return result;
            });
            futures.add(future);
        }
        executorService.shutdown();
        executorService.awaitTermination(1, TimeUnit.HOURS);

        //collect and merge results from all threads.
        Map<String, Integer> finalWordCounts = new HashMap<>();
        for(Future<Map<String, Integer>> future : futures){
            Map<String , Integer> result = future.get();
            for (Map.Entry<String, Integer> entry : result.entrySet()) {
                finalWordCounts.merge(entry.getKey(), entry.getValue(), Integer::sum);
            }
        }

        log.info("Word count completed. Total unique words: {}", finalWordCounts.size());
        return finalWordCounts;
    }
}
