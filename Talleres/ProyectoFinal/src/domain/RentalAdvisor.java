package domain;

import java.util.ArrayList;

/** Recommends available movies using the system's observed rental popularity. */
public class RentalAdvisor {
    /** Ranks active titles with available copies by historical rental count. */
    public ArrayList<Movie> recommend(MovieRentalSystem system, int limit) {
        if (system == null || limit < 1) throw new IllegalArgumentException("System and positive limit required.");
        ArrayList<Movie> candidates = new ArrayList<>();
        for (Movie movie : system.getMovies()) {
            if (movie.isActive() && system.getAvailableCopyCount(movie.getId()) > 0) candidates.add(movie);
        }
        candidates.sort((first, second) ->
                Integer.compare(system.getRentalCountForMovie(second.getId()),
                        system.getRentalCountForMovie(first.getId())));
        if (candidates.size() > limit) {
            return new ArrayList<>(candidates.subList(0, limit));
        }
        return candidates;
    }
}
