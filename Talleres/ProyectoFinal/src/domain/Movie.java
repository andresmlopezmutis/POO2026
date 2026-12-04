package domain;

import java.io.Serializable;

/** Represents a catalog title, independently of its physical copies. */
public final class Movie implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String title;
    private MovieCategory category;
    private int releaseYear;
    private boolean active;

    /** Creates a valid catalog entry. */
    public Movie(String id, String title, MovieCategory category, int releaseYear) {
        this.id = requireText(id, "Movie ID");
        setTitle(title);
        setCategory(category);
        setReleaseYear(releaseYear);
        active = true;
    }

    /** Returns the stable catalog identifier. */
    public String getId() { return id; }

    /** Returns the movie title. */
    public String getTitle() { return title; }

    /** Returns the movie category. */
    public MovieCategory getCategory() { return category; }

    /** Returns the release year. */
    public int getReleaseYear() { return releaseYear; }

    /** Indicates whether this title can be rented. */
    public boolean isActive() { return active; }

    /** Changes the title after validating it. */
    public void setTitle(String title) { this.title = requireText(title, "Title"); }

    /** Changes the category after validating it. */
    public void setCategory(MovieCategory category) {
        if (category == null) throw new IllegalArgumentException("Category is required.");
        this.category = category;
    }

    /** Changes the release year after validating it. */
    public void setReleaseYear(int releaseYear) {
        if (releaseYear < 1888 || releaseYear > 2100) {
            throw new IllegalArgumentException("Release year must be between 1888 and 2100.");
        }
        this.releaseYear = releaseYear;
    }

    /** Deactivates the title while preserving its rental history. */
    public void deactivate() { active = false; }

    /** Trims required text and identifies the field when its value is missing. */
    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required.");
        return value.trim();
    }
}
