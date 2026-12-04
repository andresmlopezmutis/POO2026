package domain;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Stores an immutable rental transaction and its eventual return details. */
public class Rental implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String copyCode;
    private final String customerId;
    private final LocalDate rentedOn;
    private final LocalDate dueDate;
    private final String pricingPolicy;
    private final double lateFeePerDay;
    private final double rentalFee;
    private LocalDate returnedOn;
    private double finalCharge;

    /** Creates a rental while preserving the pricing terms in effect at checkout. */
    public Rental(String id, String copyCode, String customerId, LocalDate rentedOn,
                  LocalDate dueDate, RentalPolicy policy, double rentalFee) {
        if (id == null || id.isBlank() || copyCode == null || customerId == null
                || rentedOn == null || dueDate == null || policy == null || rentalFee < 0) {
            throw new IllegalArgumentException("Rental details are incomplete or invalid.");
        }
        if (!dueDate.isAfter(rentedOn)) throw new IllegalArgumentException("Due date must follow rental date.");
        this.id = id;
        this.copyCode = copyCode;
        this.customerId = customerId;
        this.rentedOn = rentedOn;
        this.dueDate = dueDate;
        this.pricingPolicy = policy.getName();
        this.lateFeePerDay = policy.getLateFeePerDay();
        this.rentalFee = rentalFee;
        this.finalCharge = rentalFee;
    }

    /** Returns the rental identifier. */
    public String getId() { return id; }

    /** Returns the rented copy code. */
    public String getCopyCode() { return copyCode; }

    /** Returns the associated customer ID. */
    public String getCustomerId() { return customerId; }

    /** Returns the checkout date. */
    public LocalDate getRentedOn() { return rentedOn; }

    /** Returns the expected return date. */
    public LocalDate getDueDate() { return dueDate; }

    /** Returns the date the copy was actually returned, or null while active. */
    public LocalDate getReturnedOn() { return returnedOn; }

    /** Returns the pricing policy name captured at checkout. */
    public String getPricingPolicy() { return pricingPolicy; }

    /** Returns the planned rental charge. */
    public double getRentalFee() { return rentalFee; }

    /** Returns the final charge, including any late fee when returned. */
    public double getFinalCharge() { return finalCharge; }

    /** Determines the rental state relative to the supplied date. */
    public RentalStatus getStatus(LocalDate date) {
        if (returnedOn != null) return RentalStatus.RETURNED;
        return date.isAfter(dueDate) ? RentalStatus.OVERDUE : RentalStatus.ACTIVE;
    }

    /** Records a valid return and computes late fees using the saved checkout terms. */
    public double recordReturn(LocalDate returnDate) {
        if (returnedOn != null) throw new IllegalStateException("Rental has already been returned.");
        if (returnDate == null || returnDate.isBefore(rentedOn)) {
            throw new IllegalArgumentException("Return date cannot precede the rental date.");
        }
        returnedOn = returnDate;
        long daysLate = Math.max(0, ChronoUnit.DAYS.between(dueDate, returnDate));
        finalCharge = rentalFee + daysLate * lateFeePerDay;
        return finalCharge;
    }

    /** Returns the total charge currently recorded for this transaction. */
    public double getTotalCharge() { return finalCharge; }
}
