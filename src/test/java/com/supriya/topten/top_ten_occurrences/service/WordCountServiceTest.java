package com.supriya.topten.top_ten_occurrences.service;

import com.supriya.topten.top_ten_occurrences.model.WordCountResult;
import com.supriya.topten.top_ten_occurrences.service.impl.WordCountServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordCountServiceTest {
    private final WordCountService service = new WordCountServiceImpl();

    @Test
    void testServiceReturnsTopWordsForTxtFile(@TempDir Path tempDir) throws Exception {
        File file = File.createTempFile("sample", ".txt");
        Files.writeString(file.toPath(), "hello world\nhello again\nworld of code");
        file.deleteOnExit();

        Path progressPath = tempDir.resolve("progress_test.log");
        String progressFile = progressPath.toString();

        List<WordCountResult> result = service.getTopWords(
                file.getAbsolutePath(), 10, 2, progressFile);
        assertFalse(result.isEmpty());

        List<String> words = result.stream().map(WordCountResult::getWord).toList();
        assertTrue(words.contains("hello"));
        assertTrue(words.contains("world"));

        WordCountResult hello = result.stream().filter(w -> w.getWord().equals("hello")).findFirst().orElse(null);
        WordCountResult world = result.stream().filter(w -> w.getWord().equals("world")).findFirst().orElse(null);

        assertNotNull(hello);
        assertEquals(2, hello.getCount());

        assertNotNull(world);
        assertEquals(2, world.getCount());
    }
}
