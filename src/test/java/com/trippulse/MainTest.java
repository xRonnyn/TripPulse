package com.trippulse;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private final ByteArrayOutputStream error = new ByteArrayOutputStream();

    private PrintStream originalOut;
    private PrintStream originalErr;

    @BeforeEach
    void setUp() {
        originalOut = System.out;
        originalErr = System.err;

        System.setOut(new PrintStream(output));
        System.setErr(new PrintStream(error));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
        System.setErr(originalErr);
    }

    @Test
    void shouldRunHelpCommand() {
        Main.main(new String[]{"help"});

        assertTrue(output.toString().contains("poll"));
    }

    @Test
    void shouldPrintErrorForUnknownCommand() {
        Main.main(new String[]{"unknown"});

        assertTrue(error.toString().contains("TripPulse error:"));
        assertTrue(error.toString().contains("Unknown command"));
    }
}
