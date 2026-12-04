package domain;

/** Defines a replaceable pricing strategy for a movie rental. */
public abstract class RentalPolicy {
    private final String name;
    private final double dailyRate;
    private final double lateFeePerDay;

    /** Creates a policy with validated, non-negative prices. */
    protected RentalPolicy(String name, double dailyRate, double lateFeePerDay) {
        if (name == null || name.isBlank() || dailyRate < 0 || lateFeePerDay < 0) {
            throw new IllegalArgumentException("Policy name and non-negative rates are required.");
        }
        this.name = name.trim();
        this.dailyRate = dailyRate;
        this.lateFeePerDay = lateFeePerDay;
    }

    /** Returns the display name for this pricing policy. */
    public String getName() { return name; }

    /** Calculates the charge for the planned rental and any late days. */
    public abstract double calculateTotal(int rentalDays, int lateDays);

    /** Returns the late charge per day captured for a rental. */
    public double getLateFeePerDay() { return lateFeePerDay; }

    /** Calculates the standard rental portion for a given number of days. */
    protected double calculateBase(int rentalDays) {
        if (rentalDays < 1) throw new IllegalArgumentException("Rental duration must be at least one day.");
        return rentalDays * dailyRate;
    }
}
