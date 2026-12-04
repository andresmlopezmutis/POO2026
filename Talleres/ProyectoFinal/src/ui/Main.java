package ui;

import data.SerializedDataStore;
import domain.MovieRentalSystem;

import java.io.IOException;
import java.nio.file.Path;

/** Starts the internal movie-rental staff application. */
public final class Main {
    /** Prevents instances of the application entry-point class. */
    private Main() { }

    /** Loads saved data, starts the console interface, and saves on exit. */
    public static void main(String[] args) {
        Path dataFile = Path.of("data", "movie-rental-system.ser");
        SerializedDataStore store = new SerializedDataStore(dataFile);
        try {
            MovieRentalSystem system = store.load();
            System.out.println("Movie Rental System | Staff console");
            new ConsoleApp(system, store).run();
        } catch (IOException | ClassNotFoundException exception) {
            System.err.println("Could not load application data: " + exception.getMessage());
        }
    }
}
