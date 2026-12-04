package data;

import domain.MovieRentalSystem;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/** Loads and saves the complete application state using Java object serialization. */
public class SerializedDataStore {
    private final Path file;

    /** Creates a store that uses the supplied serialized file path. */
    public SerializedDataStore(Path file) {
        if (file == null) throw new IllegalArgumentException("Data file path is required.");
        this.file = file;
    }

    /** Loads persisted state or returns a new system when no file exists yet. */
    public MovieRentalSystem load() throws IOException, ClassNotFoundException {
        if (!Files.exists(file)) return new MovieRentalSystem();
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(file))) {
            Object stored = input.readObject();
            if (!(stored instanceof MovieRentalSystem system)) {
                throw new IOException("The serialized file does not contain a Movie Rental System.");
            }
            return system;
        }
    }

    /** Saves the complete application state to the configured file. */
    public void save(MovieRentalSystem system) throws IOException {
        if (system == null) throw new IllegalArgumentException("System state is required.");
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(file))) {
            output.writeObject(system);
        }
    }
}
