package com.supriya.topten.top_ten_occurrences.filetype;

import java.io.IOException;
import java.util.List;

public interface LineReader {
    int getTotalChunks() throws IOException;
    List<String> readChunk(int chunkIndex) throws IOException;
}
