package com.trippulse.runner;

import com.trippulse.cli.CommandLineApp;
import com.trippulse.exception.TripPulseException;
import org.springframework.boot.CommandLineRunner;

import org.springframework.stereotype.Component;

@Component
public class TripPulseCommandLineRunner implements CommandLineRunner {

    private final CommandLineApp commandLineApp;

    public TripPulseCommandLineRunner(CommandLineApp commandLineApp) {
        this.commandLineApp = commandLineApp;
    }

    @Override
    public void run(String... args) {
        try {
            commandLineApp.run(args);
        } catch (TripPulseException e) {
            System.err.println("TripPulse error: " + e.getMessage());
        }
    }
}
