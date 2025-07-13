package com.supriya.topten.top_ten_occurrences.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class WordCountResult {

    private String word;
    private int count;
}
