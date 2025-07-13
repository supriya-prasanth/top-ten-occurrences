package com.supriya.topten.top_ten_occurrences.filetype;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CsvFileReader implements LineReader {

    private final File file;
    private final int linesPerChunk;
    private final int totalChunks;
    private final int columnIndex;

    public CsvFileReader(File file, int linesPerChunk) throws IOException {
        this(file, linesPerChunk, 0);
    }

    public CsvFileReader(File file, int linesPerChunk, int columnIndex) throws IOException {
        this.file = file;
        this.linesPerChunk = linesPerChunk;
        this.columnIndex = columnIndex;
        this.totalChunks = calculateTotalChunks();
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
                    String[] parts = line.split(",");
                    if (parts.length > columnIndex) {
                        chunk.add(parts[columnIndex]);
                    }
                }
                currentLine++;
                if (currentLine >= endLine) break;
            }
        }
        return chunk;
    }
}

