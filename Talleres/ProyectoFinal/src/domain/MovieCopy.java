package domain;

import java.io.Serializable;

/** Represents one individually tracked physical copy of a movie. */
public class MovieCopy implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String code;
    private final String movieId;
    private boolean available;
    private boolean active;

    /** Creates an available copy associated with a catalog movie. */
    public MovieCopy(String code, String movieId) {
        if (code == null || code.isBlank() || movieId == null || movieId.isBlank()) {
            throw new IllegalArgumentException("Copy code and movie ID are required.");
        }
        this.code = code.trim();
        this.movieId = movieId.trim();
        available = true;
        active = true;
    }

    /** Returns the exact copy code. */
    public String getCode() { return code; }

    /** Returns the associated movie ID. */
    public String getMovieId() { return movieId; }

    /** Indicates whether the copy is available for a new rental. */
    public boolean isAvailable() { return available && active; }

    /** Indicates whether the copy remains in the managed inventory. */
    public boolean isActive() { return active; }

    /** Indicates whether this copy is currently checked out. */
    public boolean isRented() { return active && !available; }

    /** Marks this copy as rented. */
    public void checkOut() {
        if (!isAvailable()) throw new IllegalStateException("Copy is not available.");
        available = false;
    }

    /** Marks this copy as returned and available. */
    public void checkIn() {
        if (!active || available) throw new IllegalStateException("Copy is not currently rented.");
        available = true;
    }

    /** Retires a copy that is not currently rented. */
    public void deactivate() {
        if (!available) throw new IllegalStateException("An active rental must be returned first.");
        active = false;
    }
}
