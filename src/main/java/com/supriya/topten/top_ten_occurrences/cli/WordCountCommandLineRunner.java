package com.supriya.topten.top_ten_occurrences.cli;

import com.supriya.topten.top_ten_occurrences.model.WordCountResult;
import com.supriya.topten.top_ten_occurrences.service.WordCountService;
import com.supriya.topten.top_ten_occurrences.service.impl.WordCountServiceImpl;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Slf4j
public class WordCountCommandLineRunner {

    public static void main(String[] args) {
        try {
            //Parse CLI args with default values
            String fileName = args.length > 0 ? args[0] : "tempest.txt";
            int linesPerChunk = args.length > 1 ? Integer.parseInt(args[1]) : 500;
            int threadCount = args.length > 2 ? Integer.parseInt(args[2]) : 4;

            File file = new File(fileName);
            String progressLog = "progress_" + file.getName() + ".log";
            //To delete the old chunk progress file and to start again
            Files.deleteIfExists(Path.of(progressLog));

            WordCountService service = new WordCountServiceImpl();
            List<WordCountResult> results = service.getTopWords(
                    file.getAbsolutePath(), linesPerChunk, threadCount, progressLog
            );

            log.info("Top 10 Most Frequent Words:");
            results.forEach(entry ->
                    System.out.println(entry.getWord() + " (" + entry.getCount() + ")"));

        } catch (Exception e) {
            log.error("Unexpected error occurred.", e);
        }
    }
}