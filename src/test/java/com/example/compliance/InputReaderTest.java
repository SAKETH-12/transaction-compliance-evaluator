package com.example.compliance;

import com.example.compliance.io.InputReader;
import org.junit.jupiter.api.Test;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class InputReaderTest {
    @Test void readsProvidedInputFiles() throws Exception {
        var reader = new InputReader();
        assertEquals(8, reader.readTransactions(Path.of("transactions.json")).size());
        assertEquals(8, reader.readRules(Path.of("rules.csv")).size());
    }
}
