package data;

import domain.Customer;
import domain.Movie;
import domain.MovieCopy;
import domain.MovieRentalSystem;
import domain.Rental;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Exports catalog, inventory, customer, and rental data to a tabular CSV file. */
public class CsvExporter {
    /** Writes a UTF-8 CSV snapshot of all managed records, including column headers. */
    public void exportAll(MovieRentalSystem system, Path file) throws IOException {
        if (system == null || file == null) throw new IllegalArgumentException("System and file are required.");
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write("record_type,id,name_or_title,details,status,rented_on,due_date,returned_on,amount");
            writer.newLine();
            for (Movie movie : system.getMovies()) {
                writeRow(writer, "MOVIE", movie.getId(), movie.getTitle(),
                        movie.getCategory() + " / " + movie.getReleaseYear(),
                        movie.isActive() ? "ACTIVE" : "INACTIVE", "", "", "", "");
            }
            for (MovieCopy copy : system.getCopies()) {
                writeRow(writer, "COPY", copy.getCode(), copy.getMovieId(), "",
                        copy.isActive() ? (copy.isAvailable() ? "AVAILABLE" : "RENTED") : "INACTIVE",
                        "", "", "", "");
            }
            for (Customer customer : system.getCustomers()) {
                writeRow(writer, "CUSTOMER", customer.getId(), customer.getName(), customer.getPhone(),
                        customer.isActive() ? "ACTIVE" : "INACTIVE", "", "", "", "");
            }
            for (Rental rental : system.getRentals()) {
                writeRow(writer, "RENTAL", rental.getId(), rental.getCopyCode(),
                        "Customer " + rental.getCustomerId() + " / " + rental.getPricingPolicy(),
                        rental.getReturnedOn() == null ? "ACTIVE" : "RETURNED",
                        rental.getRentedOn().toString(), rental.getDueDate().toString(),
                        rental.getReturnedOn() == null ? "" : rental.getReturnedOn().toString(),
                        String.format(java.util.Locale.US, "%.2f", rental.getTotalCharge()));
            }
        }
    }

    /** Writes one escaped CSV record and terminates the row. */
    private static void writeRow(BufferedWriter writer, String... values) throws IOException {
        for (int index = 0; index < values.length; index++) {
            if (index > 0) writer.write(',');
            writer.write(escape(values[index]));
        }
        writer.newLine();
    }

    /** Quotes a value and escapes embedded quote characters for CSV. */
    private static String escape(String value) {
        String safe = value == null ? "" : value;
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }
}
