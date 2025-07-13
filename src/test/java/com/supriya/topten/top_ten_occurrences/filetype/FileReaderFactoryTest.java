package com.supriya.topten.top_ten_occurrences.filetype;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

class FileReaderFactoryTest {

    private File txtFile;
    private File csvFile;
    private File jsonFile;

    @BeforeEach
    void setUp() throws IOException {
        txtFile = File.createTempFile("sample", ".txt");
        Files.writeString(txtFile.toPath(), "line one\nline two");
        txtFile.deleteOnExit();

        csvFile = File.createTempFile("sample", ".csv");
        Files.writeString(csvFile.toPath(), "row1\nrow2");
        csvFile.deleteOnExit();

        jsonFile = File.createTempFile("sample", ".json");
        Files.writeString(jsonFile.toPath(), "[\"line1\", \"line2\"]");
        jsonFile.deleteOnExit();
    }

    @Test
    void testTxtFileReturnsTextFileReader() throws Exception {
        LineReader reader = FileReaderFactory.getReader(txtFile, 100);
        assertInstanceOf(TextFileReader.class, reader);
    }

    @Test
    void testCsvFileReturnsCsvFileReader() throws Exception {
        LineReader reader = FileReaderFactory.getReader(csvFile, 100);
        assertInstanceOf(CsvFileReader.class, reader);
    }

    @Test
    void testJsonFileReturnsJsonFileReader() throws Exception {
        LineReader reader = FileReaderFactory.getReader(jsonFile, 100);
        assertInstanceOf(JsonFileReader.class, reader);
    }

    @Test
    void testUnsupportedFormatThrowsException() {
        File file = new File("sample.docx");
        assertThrows(IllegalArgumentException.class, () -> {
            FileReaderFactory.getReader(file, 100);
        });
    }
}
