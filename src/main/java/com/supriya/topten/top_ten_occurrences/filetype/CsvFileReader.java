package com.supriya.topten.top_ten_occurrences.filetype;

import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class CsvFileReader implements LineReader {

    private final List<String> lines;
    private final int linesPerChunk;

    public CsvFileReader(File file, int linesPerChunk) throws IOException {
        this(file, linesPerChunk, 0);
    }

    public CsvFileReader(File file, int linesPerChunk, int columnIndex) throws IOException {
        this.linesPerChunk = linesPerChunk;
        this.lines = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length > columnIndex) {
                    lines.add(parts[columnIndex]);
                }
            }
        }

        log.info("Loaded {} lines from CSV file (column {}). Total chunks: {}", lines.size(), columnIndex, getTotalChunks());
    }

    @Override
    public int getTotalChunks() {
        return (int) Math.ceil((double) lines.size() / linesPerChunk);
    }

    @Override
    public List<String> readChunk(int chunkIndex) {
        int start = chunkIndex * linesPerChunk;
        int end = Math.min(start + linesPerChunk, lines.size());
        return lines.subList(start, end);
    }
}
