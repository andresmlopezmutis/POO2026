package ui;

import data.CsvExporter;
import data.SerializedDataStore;
import domain.Customer;
import domain.Movie;
import domain.MovieCategory;
import domain.MovieCopy;
import domain.MovieRentalSystem;
import domain.PremiumRentalPolicy;
import domain.Rental;
import domain.RentalAdvisor;
import domain.RentalPolicy;
import domain.RentalReport;
import domain.RentalStatus;
import domain.StandardRentalPolicy;

import java.io.IOException;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;

/** Presents staff operations and collects console input without owning business rules. */
public class ConsoleApp {
    private final MovieRentalSystem system;
    private final SerializedDataStore store;
    private final Scanner scanner = new Scanner(System.in);
    private final RentalAdvisor advisor = new RentalAdvisor();

    /** Creates the console interface for the loaded application state. */
    public ConsoleApp(MovieRentalSystem system, SerializedDataStore store) {
        this.system = system;
        this.store = store;
    }

    /** Runs the staff menu until the user chooses to save and exit. */
    public void run() {
        boolean running = true;
        while (running) {
            showMenu();
            String choice = prompt("Select an option: ");
            try {
                switch (choice) {
                    case "1" -> manageMovies();
                    case "2" -> manageCopies();
                    case "3" -> manageCustomers();
                    case "4" -> rentCopy();
                    case "5" -> returnCopy();
                    case "6" -> listOrSearchRentals();
                    case "7" -> showReport();
                    case "8" -> showRecommendations();
                    case "9" -> exportCsv();
                    case "0" -> {
                        store.save(system);
                        System.out.println("Data saved. Goodbye.");
                        running = false;
                    }
                    default -> System.out.println("Select a listed option.");
                }
            } catch (IllegalArgumentException | IllegalStateException exception) {
                System.out.println("Operation failed: " + exception.getMessage());
            } catch (DateTimeException exception) {
                System.out.println("Invalid date. Use yyyy-mm-dd.");
            } catch (IOException exception) {
                System.out.println("File operation failed: " + exception.getMessage());
            }
        }
    }

    /** Prints the available staff operations. */
    private void showMenu() {
        System.out.println("\n1. Manage movie catalog");
        System.out.println("2. Manage physical copies");
        System.out.println("3. Manage customers");
        System.out.println("4. Register rental");
        System.out.println("5. Register return");
        System.out.println("6. Search and list rentals");
        System.out.println("7. Period report");
        System.out.println("8. Movie recommendations");
        System.out.println("9. Export all data to CSV");
        System.out.println("0. Save and exit");
    }

    /** Handles catalog listing, registration, updates, and archival actions. */
    private void manageMovies() {
        System.out.println("1. List/search  2. Add  3. Update  4. Deactivate  5. Delete");
        switch (prompt("Movie action: ")) {
            case "1" -> searchMovies();
            case "2" -> {
                Movie movie = system.addMovie(prompt("Title: "), readCategory(),
                        readInt("Release year: "));
                System.out.println("Created movie " + movie.getId());
            }
            case "3" -> {
                String id = prompt("Movie ID: ");
                system.updateMovie(id, prompt("New title: "), readCategory(), readInt("Release year: "));
                System.out.println("Movie updated.");
            }
            case "4" -> {
                system.deactivateMovie(prompt("Movie ID to deactivate: "));
                System.out.println("Movie and its copies deactivated.");
            }
            case "5" -> {
                system.removeMovie(prompt("Movie ID to delete: "));
                System.out.println("Movie deleted.");
            }
            default -> System.out.println("Select a listed movie action.");
        }
    }

    /** Collects filters and displays matching catalog titles. */
    private void searchMovies() {
        String title = prompt("Title contains (blank for all): ");
        MovieCategory category = readOptionalCategory();
        boolean availableOnly = yesNo("Available copies only? (y/n): ");
        ArrayList<Movie> matches = system.searchMovies(title, category, availableOnly);
        if (matches.isEmpty()) System.out.println("No movies matched.");
        for (Movie movie : matches) {
            System.out.printf("%s | %s | %s | %d | available copies: %d%n",
                    movie.getId(), movie.getTitle(), movie.getCategory(), movie.getReleaseYear(),
                    system.getAvailableCopyCount(movie.getId()));
        }
    }

    /** Handles physical-copy inventory operations. */
    private void manageCopies() {
        System.out.println("1. List all  2. Add copy  3. Find exact code  4. Retire  5. Delete");
        switch (prompt("Copy action: ")) {
            case "1" -> {
                if (system.getCopies().isEmpty()) System.out.println("No copies registered.");
                for (MovieCopy copy : system.getCopies()) {
                    System.out.printf("%s | movie %s | %s%n", copy.getCode(), copy.getMovieId(),
                            copy.isActive() ? (copy.isAvailable() ? "AVAILABLE" : "RENTED") : "INACTIVE");
                }
            }
            case "2" -> {
                MovieCopy copy = system.addCopy(prompt("Movie ID: "));
                System.out.println("Created copy " + copy.getCode());
            }
            case "3" -> {
                MovieCopy copy = system.findCopy(prompt("Exact copy code: "));
                if (copy == null) System.out.println("Copy not found.");
                else System.out.printf("%s | movie %s | active: %s | available: %s%n",
                        copy.getCode(), copy.getMovieId(), copy.isActive(), copy.isAvailable());
            }
            case "4" -> {
                system.deactivateCopy(prompt("Copy code to retire: "));
                System.out.println("Copy retired.");
            }
            case "5" -> {
                system.removeCopy(prompt("Copy code to delete: "));
                System.out.println("Copy deleted.");
            }
            default -> System.out.println("Select a listed copy action.");
        }
    }

    /** Handles customer lookup and customer-record administration. */
    private void manageCustomers() {
        System.out.println("1. List  2. Add  3. Update  4. Deactivate  5. Delete  6. Find by ID");
        switch (prompt("Customer action: ")) {
            case "1" -> {
                if (system.getCustomers().isEmpty()) System.out.println("No customers registered.");
                for (Customer customer : system.getCustomers()) {
                    System.out.printf("%s | %s | %s | %s%n", customer.getId(), customer.getName(),
                            customer.getPhone(), customer.isActive() ? "ACTIVE" : "INACTIVE");
                }
            }
            case "2" -> {
                Customer customer = system.addCustomer(prompt("Name: "), prompt("Phone: "));
                System.out.println("Created customer " + customer.getId());
            }
            case "3" -> {
                system.updateCustomer(prompt("Customer ID: "), prompt("New name: "), prompt("New phone: "));
                System.out.println("Customer updated.");
            }
            case "4" -> {
                system.deactivateCustomer(prompt("Customer ID to deactivate: "));
                System.out.println("Customer deactivated.");
            }
            case "5" -> {
                system.removeCustomer(prompt("Customer ID to delete: "));
                System.out.println("Customer deleted.");
            }
            case "6" -> {
                Customer customer = system.findCustomer(prompt("Exact customer ID: "));
                if (customer == null) System.out.println("Customer not found.");
                else System.out.printf("%s | %s | %s | %s%n", customer.getId(), customer.getName(),
                        customer.getPhone(), customer.isActive() ? "ACTIVE" : "INACTIVE");
            }
            default -> System.out.println("Select a listed customer action.");
        }
    }

    /** Collects checkout details and registers a rental through the domain service. */
    private void rentCopy() {
        String copyCode = prompt("Available copy code: ");
        String customerId = prompt("Customer ID: ");
        LocalDate rentedOn = readDate("Rental date (yyyy-mm-dd): ");
        LocalDate dueDate = readDate("Due date (yyyy-mm-dd): ");
        RentalPolicy policy = readPolicy();
        Rental rental = system.rentCopy(copyCode, customerId, rentedOn, dueDate, policy);
        System.out.printf(Locale.US, "Rental %s registered. Planned charge: $%.2f%n",
                rental.getId(), rental.getRentalFee());
    }

    /** Collects return details and displays the resulting charge. */
    private void returnCopy() {
        String rentalId = prompt("Rental ID: ");
        double total = system.returnRental(rentalId, readDate("Return date (yyyy-mm-dd): "));
        System.out.printf(Locale.US, "Return registered. Final charge: $%.2f%n", total);
    }

    /** Collects optional rental filters and displays matching transactions. */
    private void listOrSearchRentals() {
        String rentalId = prompt("Exact rental ID (blank to filter): ");
        if (!rentalId.isBlank()) {
            Rental rental = system.findRental(rentalId);
            if (rental == null) System.out.println("Rental not found.");
            else printRental(rental);
            return;
        }
        String customerId = prompt("Customer ID (blank for all): ");
        RentalStatus status = readOptionalStatus();
        LocalDate dueFrom = optionalDate("Due date from (blank to skip): ");
        LocalDate dueTo = optionalDate("Due date to (blank to skip): ");
        ArrayList<Rental> matches = system.searchRentals(customerId, status, dueFrom, dueTo, LocalDate.now());
        if (matches.isEmpty()) System.out.println("No rentals matched.");
        for (Rental rental : matches) printRental(rental);
    }

    /** Displays a single rental with its current status and recorded charge. */
    private void printRental(Rental rental) {
        System.out.printf(Locale.US, "%s | customer %s | copy %s | due %s | %s | $%.2f%n",
                rental.getId(), rental.getCustomerId(), rental.getCopyCode(), rental.getDueDate(),
                rental.getStatus(LocalDate.now()), rental.getTotalCharge());
    }

    /** Collects a date range and presents its rental activity report. */
    private void showReport() {
        LocalDate from = readDate("Period start (yyyy-mm-dd): ");
        LocalDate to = readDate("Period end (yyyy-mm-dd): ");
        RentalReport report = RentalReport.forPeriod(system.getRentals(), from, to);
        System.out.printf(Locale.US, "Rentals started: %d | Returns completed: %d | Charges: $%.2f%n",
                report.getRentalsStarted(), report.getReturnsCompleted(), report.getCollectedAmount());
    }

    /** Displays popularity-based recommendations that currently have stock. */
    private void showRecommendations() {
        ArrayList<Movie> recommendations = advisor.recommend(system, 5);
        if (recommendations.isEmpty()) System.out.println("No available movie can be recommended.");
        for (Movie movie : recommendations) {
            System.out.printf("%s | %s | category %s | historical rentals %d | available copies %d%n",
                    movie.getId(), movie.getTitle(), movie.getCategory(),
                    system.getRentalCountForMovie(movie.getId()),
                    system.getAvailableCopyCount(movie.getId()));
        }
    }

    /** Exports a complete system snapshot to the path entered by staff. */
    private void exportCsv() throws IOException {
        Path file = Path.of(prompt("CSV output path (for example reports\\rental-data.csv): "));
        new CsvExporter().exportAll(system, file);
        System.out.println("CSV exported to " + file.toAbsolutePath());
    }

    /** Reads a required movie category from the numbered console choices. */
    private MovieCategory readCategory() {
        MovieCategory category = readOptionalCategory();
        if (category == null) throw new IllegalArgumentException("A category is required.");
        return category;
    }

    /** Reads a category filter, allowing zero to mean no category constraint. */
    private MovieCategory readOptionalCategory() {
        MovieCategory[] categories = MovieCategory.values();
        System.out.println("Categories: 0. Any/none");
        for (int index = 0; index < categories.length; index++) {
            System.out.printf("%d. %s%n", index + 1, categories[index]);
        }
        int selection = readInt("Category number: ");
        if (selection == 0) return null;
        if (selection < 1 || selection > categories.length) {
            throw new IllegalArgumentException("Unknown category selection.");
        }
        return categories[selection - 1];
    }

    /** Reads an optional rental status filter. */
    private RentalStatus readOptionalStatus() {
        String choice = prompt("Status (blank for all, 1 active, 2 overdue, 3 returned): ");
        return switch (choice) {
            case "1" -> RentalStatus.ACTIVE;
            case "2" -> RentalStatus.OVERDUE;
            case "3" -> RentalStatus.RETURNED;
            case "" -> null;
            default -> throw new IllegalArgumentException("Unknown rental status.");
        };
    }

    /** Builds the selected pricing strategy using a base-type reference. */
    private RentalPolicy readPolicy() {
        return switch (prompt("Pricing: 1. Standard ($3/day)  2. Premium ($5/day): ")) {
            case "1" -> new StandardRentalPolicy();
            case "2" -> new PremiumRentalPolicy();
            default -> throw new IllegalArgumentException("Select pricing option 1 or 2.");
        };
    }

    /** Reads an optional ISO date, returning null when no filter is supplied. */
    private LocalDate optionalDate(String message) {
        String value = prompt(message);
        return value.isBlank() ? null : LocalDate.parse(value);
    }

    /** Reads a required date using the ISO yyyy-mm-dd format. */
    private LocalDate readDate(String message) { return LocalDate.parse(prompt(message)); }

    /** Reads an integer entered at the console. */
    private int readInt(String message) { return Integer.parseInt(prompt(message)); }

    /** Reads and validates a yes-or-no response. */
    private boolean yesNo(String message) {
        String answer = prompt(message);
        if (answer.equalsIgnoreCase("y")) return true;
        if (answer.equalsIgnoreCase("n")) return false;
        throw new IllegalArgumentException("Enter y or n.");
    }

    /** Displays a prompt and returns the trimmed response. */
    private String prompt(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }
}
