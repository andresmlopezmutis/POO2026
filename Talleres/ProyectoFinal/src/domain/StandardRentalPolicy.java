package domain;

/** Applies the regular daily rental rate and late-return fee. */
public class StandardRentalPolicy extends RentalPolicy {
    /** Creates the standard pricing option. */
    public StandardRentalPolicy() { super("Standard", 3.00, 2.00); }

    /** Calculates the regular rental charge plus late fees. */
    @Override
    public double calculateTotal(int rentalDays, int lateDays) {
        if (lateDays < 0) throw new IllegalArgumentException("Late days cannot be negative.");
        return calculateBase(rentalDays) + lateDays * getLateFeePerDay();
    }
}
