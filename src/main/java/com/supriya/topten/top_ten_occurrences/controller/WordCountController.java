package com.supriya.topten.top_ten_occurrences.controller;

import com.supriya.topten.top_ten_occurrences.model.WordCountResult;
import com.supriya.topten.top_ten_occurrences.service.WordCountService;
import com.supriya.topten.top_ten_occurrences.util.ChunkProgressManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/wordcount")
public class WordCountController {

    private final WordCountService wordCountService;

    public WordCountController(WordCountService wordCountService) {
        this.wordCountService = wordCountService;
    }

    @GetMapping
    public ResponseEntity<List<WordCountResult>> getTopWords(
            @RequestParam(defaultValue = "tempest.txt") String fileName,
            @RequestParam(defaultValue = "500") int linesPerChunk,
            @RequestParam(defaultValue = "4") int threadPoolSize,
            @RequestParam(defaultValue = "true") boolean fresh) {
        try {
            String progressFile = "progress_" + new File(fileName).getName() + ".log";
            log.info("API request: file={}, progressLog={}, fresh={}", fileName, progressFile, fresh);

            if (fresh) {
                Files.deleteIfExists(Path.of(progressFile));
                log.info("Deleted existing progress log: {}", progressFile);
            }
            List<WordCountResult> results = wordCountService.getTopWords(
                    fileName, linesPerChunk, threadPoolSize, progressFile
            );
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            log.error("Failed to process file: {}", fileName, e);
            return ResponseEntity.internalServerError().body(List.of(
                    new WordCountResult("Error", -1)
            ));
        }
    }

    @DeleteMapping("/reset")
    public ResponseEntity<String> resetProgress(@RequestParam(defaultValue = "progress.log") String file) {
        try {
            new ChunkProgressManager(file).reset();
            return ResponseEntity.ok("Progress file cleared.");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Failed to reset: " + e.getMessage());
        }
    }

}
