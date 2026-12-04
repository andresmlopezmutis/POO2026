package domain;

import java.time.LocalDate;
import java.util.ArrayList;

/** Builds period summaries from preserved rental transactions. */
public class RentalReport {
    private final int rentalsStarted;
    private final int returnsCompleted;
    private final double collectedAmount;

    /** Creates a report from already aggregated transaction totals. */
    private RentalReport(int rentalsStarted, int returnsCompleted, double collectedAmount) {
        this.rentalsStarted = rentalsStarted;
        this.returnsCompleted = returnsCompleted;
        this.collectedAmount = collectedAmount;
    }

    /** Returns the number of rentals started during the selected period. */
    public int getRentalsStarted() { return rentalsStarted; }

    /** Returns the number of copies returned during the selected period. */
    public int getReturnsCompleted() { return returnsCompleted; }

    /** Returns charges associated with rentals started during the selected period. */
    public double getCollectedAmount() { return collectedAmount; }

    /** Builds a report from rental and return dates within the inclusive range. */
    public static RentalReport forPeriod(ArrayList<Rental> rentals, LocalDate from, LocalDate to) {
        if (rentals == null || from == null || to == null || to.isBefore(from)) {
            throw new IllegalArgumentException("A valid report period is required.");
        }
        int started = 0;
        int returned = 0;
        double total = 0;
        for (Rental rental : rentals) {
            if (inPeriod(rental.getRentedOn(), from, to)) {
                started++;
                total += rental.getTotalCharge();
            }
            if (rental.getReturnedOn() != null && inPeriod(rental.getReturnedOn(), from, to)) returned++;
        }
        return new RentalReport(started, returned, total);
    }

    /** Tests whether a date is inside an inclusive report period. */
    private static boolean inPeriod(LocalDate date, LocalDate from, LocalDate to) {
        return !date.isBefore(from) && !date.isAfter(to);
    }
}
