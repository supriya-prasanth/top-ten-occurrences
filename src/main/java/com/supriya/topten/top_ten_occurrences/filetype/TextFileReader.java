package com.supriya.topten.top_ten_occurrences.filetype;

import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class TextFileReader implements LineReader{

    private final File file;
    private final int linesPerChunk;
    private final int totalChunks;

    public TextFileReader(File file, int linesPerChunk) throws IOException {
        this.file = file;
        this.linesPerChunk = linesPerChunk;

        log.info("Reading from: {}", file.getAbsolutePath());
        log.info("File exists: {}", file.exists());

        this.totalChunks = calculateTotalChunks();
        log.info("Total chunks calculated: {}", totalChunks);
    }

    private int calculateTotalChunks() throws IOException {
        int lineCount = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            while (reader.readLine() != null) {
                lineCount++;
            }
        }
        return (int) Math.ceil((double) lineCount / linesPerChunk);
    }

    @Override
    public int getTotalChunks() {
        return totalChunks;
    }

    @Override
    public List<String> readChunk(int chunkIndex) throws IOException {
        List<String> chunk = new ArrayList<>();
        int startLine = chunkIndex * linesPerChunk;
        int endLine = startLine + linesPerChunk;
        int currentLine = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (currentLine >= startLine && currentLine < endLine) {
                    chunk.add(line);
                }
                currentLine++;
                if (currentLine >= endLine) break;
            }
        }
        return chunk;
    }
}
