package com.supriya.topten.top_ten_occurrences.filetype;

import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

@Slf4j
public class TextFileReader implements LineReader{

    private final List<String> lines;
    private final int linesPerChunk;

    public TextFileReader(File file, int linesPerChunk) throws IOException {
        this.linesPerChunk = linesPerChunk;

        log.info("Reading from: {}", file.getAbsolutePath());
        log.info("File exists: {}", file.exists());

        this.lines = Files.readAllLines(file.toPath());
        log.info("Loaded {} lines from text file. Total chunks: {}", lines.size(), getTotalChunks());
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
