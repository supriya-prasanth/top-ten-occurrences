package com.supriya.topten.top_ten_occurrences.filetype;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class JsonFileReader implements LineReader{

    private final List<String> lines = new ArrayList<>();
    private final int linesPerChunk;
    private static final String JSON_LINES_KEY = "lines";

    public JsonFileReader(File file, int linesPerChunk) throws IOException {
        this.linesPerChunk = linesPerChunk;
        ObjectMapper mapper = new ObjectMapper();

        JsonNode root = mapper.readTree(file);

        if (root.isArray()) {
            for (JsonNode node : root) {
                lines.add(node.asText());
            }
        } else if (root.has(JSON_LINES_KEY) && root.get(JSON_LINES_KEY).isArray()) {
            for (JsonNode node : root.get(JSON_LINES_KEY)) {
                lines.add(node.asText());
            }
        } else {
            throw new IOException("Unsupported JSON format. Expected array or {\"lines\": [...] }");
        }

        log.info("Loaded {} lines from JSON file.", lines.size());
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
