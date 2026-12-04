package domain;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Locale;

/** Coordinates catalog, inventory, customer, and rental business operations. */
public class MovieRentalSystem implements Serializable {
    private static final long serialVersionUID = 1L;

    private final ArrayList<Movie> movies = new ArrayList<>();
    private final ArrayList<MovieCopy> copies = new ArrayList<>();
    private final ArrayList<Customer> customers = new ArrayList<>();
    private final ArrayList<Rental> rentals = new ArrayList<>();
    private int nextMovieId = 1;
    private int nextCopyId = 1;
    private int nextCustomerId = 1;
    private int nextRentalId = 1;

    /** Creates an empty rental system. */
    public MovieRentalSystem() { }

    /** Returns a defensive copy of the movie catalog. */
    public ArrayList<Movie> getMovies() { return new ArrayList<>(movies); }

    /** Returns a defensive copy of the physical inventory. */
    public ArrayList<MovieCopy> getCopies() { return new ArrayList<>(copies); }

    /** Returns a defensive copy of customer records. */
    public ArrayList<Customer> getCustomers() { return new ArrayList<>(customers); }

    /** Returns a defensive copy of rental history. */
    public ArrayList<Rental> getRentals() { return new ArrayList<>(rentals); }

    /** Registers a new movie title in the catalog. */
    public Movie addMovie(String title, MovieCategory category, int releaseYear) {
        Movie movie = new Movie(nextId("MOV-", nextMovieId++), title, category, releaseYear);
        movies.add(movie);
        return movie;
    }

    /** Updates editable movie details without changing its identity or history. */
    public void updateMovie(String id, String title, MovieCategory category, int releaseYear) {
        Movie movie = requireMovie(id);
        if (!movie.isActive()) throw new IllegalStateException("Inactive movies cannot be edited.");
        movie.setTitle(title);
        movie.setCategory(category);
        movie.setReleaseYear(releaseYear);
    }

    /** Removes a movie only when none of its copies have rental history. */
    public void removeMovie(String id) {
        Movie movie = requireMovie(id);
        for (MovieCopy copy : copies) {
            if (copy.getMovieId().equals(movie.getId()) && hasRentalForCopy(copy.getCode())) {
                throw new IllegalStateException("Movie has rental history; deactivate it instead of deleting it.");
            }
        }
        copies.removeIf(copy -> copy.getMovieId().equals(movie.getId()));
        movies.remove(movie);
    }

    /** Deactivates a movie and all of its copies when no copy is currently rented. */
    public void deactivateMovie(String id) {
        Movie movie = requireMovie(id);
        for (MovieCopy copy : copies) {
            if (copy.getMovieId().equals(movie.getId()) && copy.isRented()) {
                throw new IllegalStateException("Return active rentals before deactivating the movie.");
            }
        }
        movie.deactivate();
        for (MovieCopy copy : copies) {
            if (copy.getMovieId().equals(movie.getId()) && copy.isActive()) copy.deactivate();
        }
    }

    /** Adds one physical copy to an active movie's inventory. */
    public MovieCopy addCopy(String movieId) {
        Movie movie = requireMovie(movieId);
        if (!movie.isActive()) throw new IllegalStateException("Cannot add a copy to an inactive movie.");
        MovieCopy copy = new MovieCopy(nextId("CPY-", nextCopyId++), movie.getId());
        copies.add(copy);
        return copy;
    }

    /** Finds a physical copy by its exact inventory code. */
    public MovieCopy findCopy(String code) {
        for (MovieCopy copy : copies) if (copy.getCode().equalsIgnoreCase(code)) return copy;
        return null;
    }

    /** Deletes a copy only when it has never appeared in rental history. */
    public void removeCopy(String code) {
        MovieCopy copy = requireCopy(code);
        if (hasRentalForCopy(copy.getCode())) {
            throw new IllegalStateException("Copy has rental history; retire it instead of deleting it.");
        }
        if (copy.isRented()) throw new IllegalStateException("Return a rented copy before deleting it.");
        copies.remove(copy);
    }

    /** Retires a copy while retaining its rental history. */
    public void deactivateCopy(String code) {
        requireCopy(code).deactivate();
    }

    /** Registers a new customer. */
    public Customer addCustomer(String name, String phone) {
        Customer customer = new Customer(nextId("CUS-", nextCustomerId++), name, phone);
        customers.add(customer);
        return customer;
    }

    /** Updates an active customer's contact details. */
    public void updateCustomer(String id, String name, String phone) {
        Customer customer = requireCustomer(id);
        if (!customer.isActive()) throw new IllegalStateException("Inactive customers cannot be edited.");
        customer.setName(name);
        customer.setPhone(phone);
    }

    /** Deletes a customer only when the customer has no rental history. */
    public void removeCustomer(String id) {
        Customer customer = requireCustomer(id);
        for (Rental rental : rentals) {
            if (rental.getCustomerId().equals(customer.getId())) {
                throw new IllegalStateException("Customer has rental history; deactivate the customer instead.");
            }
        }
        customers.remove(customer);
    }

    /** Deactivates a customer without erasing historical transactions. */
    public void deactivateCustomer(String id) {
        Customer customer = requireCustomer(id);
        for (Rental rental : rentals) {
            if (rental.getCustomerId().equals(customer.getId()) && rental.getReturnedOn() == null) {
                throw new IllegalStateException("Customer has an active rental.");
            }
        }
        customer.deactivate();
    }

    /** Finds a customer by exact identifier. */
    public Customer findCustomer(String id) {
        for (Customer customer : customers) if (customer.getId().equalsIgnoreCase(id)) return customer;
        return null;
    }

    /** Checks out one available copy using the selected pricing policy. */
    public Rental rentCopy(String copyCode, String customerId, LocalDate rentedOn,
                           LocalDate dueDate, RentalPolicy policy) {
        MovieCopy copy = requireCopy(copyCode);
        Customer customer = requireCustomer(customerId);
        if (!copy.isAvailable()) throw new IllegalStateException("Copy is not available.");
        Movie movie = requireMovie(copy.getMovieId());
        if (!movie.isActive() || !customer.isActive()) {
            throw new IllegalStateException("Movie and customer must both be active.");
        }
        if (policy == null || rentedOn == null || dueDate == null || !dueDate.isAfter(rentedOn)) {
            throw new IllegalArgumentException("Due date must be after the rental date.");
        }
        int days = Math.toIntExact(java.time.temporal.ChronoUnit.DAYS.between(rentedOn, dueDate));
        double charge = policy.calculateTotal(days, 0);
        Rental rental = new Rental(nextId("RNT-", nextRentalId++), copy.getCode(),
                customer.getId(), rentedOn, dueDate, policy, charge);
        copy.checkOut();
        rentals.add(rental);
        return rental;
    }

    /** Records a rental return and makes the physical copy available again. */
    public double returnRental(String rentalId, LocalDate returnDate) {
        Rental rental = requireRental(rentalId);
        double total = rental.recordReturn(returnDate);
        requireCopy(rental.getCopyCode()).checkIn();
        return total;
    }

    /** Returns movies matching title, category, and optional availability filters. */
    public ArrayList<Movie> searchMovies(String titlePart, MovieCategory category, boolean availableOnly) {
        ArrayList<Movie> matches = new ArrayList<>();
        String query = titlePart == null ? "" : titlePart.trim().toLowerCase(Locale.ROOT);
        for (Movie movie : movies) {
            if (!movie.isActive()) continue;
            if (!movie.getTitle().toLowerCase(Locale.ROOT).contains(query)) continue;
            if (category != null && movie.getCategory() != category) continue;
            if (availableOnly && getAvailableCopyCount(movie.getId()) == 0) continue;
            matches.add(movie);
        }
        return matches;
    }

    /** Returns active and available copies for a movie. */
    public ArrayList<MovieCopy> getAvailableCopies(String movieId) {
        ArrayList<MovieCopy> available = new ArrayList<>();
        for (MovieCopy copy : copies) {
            if (copy.getMovieId().equals(movieId) && copy.isAvailable()) available.add(copy);
        }
        return available;
    }

    /** Counts available copies belonging to a movie. */
    public int getAvailableCopyCount(String movieId) { return getAvailableCopies(movieId).size(); }

    /** Returns rentals matching an optional customer ID, status, and due-date range. */
    public ArrayList<Rental> searchRentals(String customerId, RentalStatus status,
                                           LocalDate dueFrom, LocalDate dueTo, LocalDate asOf) {
        if (status != null && asOf == null) throw new IllegalArgumentException("Status date is required.");
        ArrayList<Rental> matches = new ArrayList<>();
        for (Rental rental : rentals) {
            if (customerId != null && !customerId.isBlank()
                    && !rental.getCustomerId().equalsIgnoreCase(customerId.trim())) continue;
            if (status != null && rental.getStatus(asOf) != status) continue;
            if (dueFrom != null && rental.getDueDate().isBefore(dueFrom)) continue;
            if (dueTo != null && rental.getDueDate().isAfter(dueTo)) continue;
            matches.add(rental);
        }
        return matches;
    }

    /** Finds a rental by exact identifier. */
    public Rental findRental(String id) {
        for (Rental rental : rentals) if (rental.getId().equalsIgnoreCase(id)) return rental;
        return null;
    }

    /** Counts all historical rentals made for a movie's copies. */
    public int getRentalCountForMovie(String movieId) {
        int count = 0;
        for (MovieCopy copy : copies) {
            if (copy.getMovieId().equals(movieId)) {
                for (Rental rental : rentals) if (rental.getCopyCode().equals(copy.getCode())) count++;
            }
        }
        return count;
    }

    /** Resolves a movie identifier or reports a missing catalog record. */
    private Movie requireMovie(String id) {
        for (Movie movie : movies) if (movie.getId().equalsIgnoreCase(id)) return movie;
        throw new IllegalArgumentException("Movie not found: " + id);
    }

    /** Resolves an exact copy code or reports a missing inventory record. */
    private MovieCopy requireCopy(String code) {
        MovieCopy copy = findCopy(code);
        if (copy == null) throw new IllegalArgumentException("Copy not found: " + code);
        return copy;
    }

    /** Resolves a customer identifier or reports a missing customer record. */
    private Customer requireCustomer(String id) {
        Customer customer = findCustomer(id);
        if (customer == null) throw new IllegalArgumentException("Customer not found: " + id);
        return customer;
    }

    /** Resolves a rental identifier or reports a missing transaction. */
    private Rental requireRental(String id) {
        Rental rental = findRental(id);
        if (rental == null) throw new IllegalArgumentException("Rental not found: " + id);
        return rental;
    }

    /** Checks whether a copy must be retained for historical traceability. */
    private boolean hasRentalForCopy(String code) {
        for (Rental rental : rentals) if (rental.getCopyCode().equals(code)) return true;
        return false;
    }

    /** Formats a sequence value as a stable, zero-padded identifier. */
    private static String nextId(String prefix, int value) { return prefix + String.format("%05d", value); }
}
