package domain;

/** Applies a premium daily rental rate and a higher late-return fee. */
public class PremiumRentalPolicy extends RentalPolicy {
    /** Creates the premium pricing option. */
    public PremiumRentalPolicy() { super("Premium", 5.00, 3.50); }

    /** Calculates the premium rental charge plus late fees. */
    @Override
    public double calculateTotal(int rentalDays, int lateDays) {
        if (lateDays < 0) throw new IllegalArgumentException("Late days cannot be negative.");
        return calculateBase(rentalDays) + lateDays * getLateFeePerDay();
    }
}
