package com.supriya.topten.top_ten_occurrences.filetype;

import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.IOException;

@Slf4j
public class FileReaderFactory {
    public static LineReader getReader(File file, int linesPerChunk) throws IOException {
        String name = file.getName().toLowerCase();

        if (name.endsWith(".csv")) {
            log.info("Detected CSV format for file: {}", name);
            return new CsvFileReader(file, linesPerChunk);
        } else if (name.endsWith(".json")) {
            log.info("Detected JSON format for file: {}", name);
            return new JsonFileReader(file, linesPerChunk);
        } else if (name.endsWith(".txt")) {
            log.info("Detected TXT format for file: {}", name);
            return new TextFileReader(file, linesPerChunk);
        } else {
            log.error("Unsupported file format: {}", name);
            throw new IllegalArgumentException("Unsupported file format: " + name);
        }
    }
}
