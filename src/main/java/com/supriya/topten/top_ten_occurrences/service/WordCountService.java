package com.supriya.topten.top_ten_occurrences.service;

import com.supriya.topten.top_ten_occurrences.model.WordCountResult;

import java.util.List;

public interface WordCountService {
    List<WordCountResult> getTopWords(String fileName, int linesPerChunk,
                                      int threadCount, String progressFile);
}
