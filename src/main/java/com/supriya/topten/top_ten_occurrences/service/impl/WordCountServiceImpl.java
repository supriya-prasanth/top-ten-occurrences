package com.supriya.topten.top_ten_occurrences.service.impl;

import com.supriya.topten.top_ten_occurrences.core.WordCountCoordinator;
import com.supriya.topten.top_ten_occurrences.exceptions.WordCountException;
import com.supriya.topten.top_ten_occurrences.model.WordCountResult;
import com.supriya.topten.top_ten_occurrences.service.WordCountService;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

@Service
public class WordCountServiceImpl implements WordCountService {

    @Override
    public List<WordCountResult> getTopWords(String fileName, int linesPerChunk, int threadCount, String progressFile) {
        try{
            File file = new File(fileName);
            WordCountCoordinator coordinator = new WordCountCoordinator(file, linesPerChunk, threadCount, progressFile);
            Map<String, Integer> result = coordinator.processFile();

            return result.entrySet().stream()
                    .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                    .limit(10)
                    .map(entry -> new WordCountResult(entry.getKey(), entry.getValue()))
                    .toList();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new WordCountException("Thread was interrupted while counting words", e);
        } catch (ExecutionException | IOException e) {
            throw new WordCountException("Failed to count words due to processing or I/O error", e);
        }
    }
}
