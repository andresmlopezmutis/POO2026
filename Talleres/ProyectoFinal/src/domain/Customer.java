package domain;

import java.io.Serializable;

/** Represents a customer record maintained by rental staff. */
public final class Customer implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String name;
    private String phone;
    private boolean active;

    /** Creates an active customer record. */
    public Customer(String id, String name, String phone) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Customer ID is required.");
        this.id = id.trim();
        setName(name);
        setPhone(phone);
        active = true;
    }

    /** Returns the customer's stable identifier. */
    public String getId() { return id; }

    /** Returns the customer's name. */
    public String getName() { return name; }

    /** Returns the customer's phone number. */
    public String getPhone() { return phone; }

    /** Indicates whether the customer may create new rentals. */
    public boolean isActive() { return active; }

    /** Updates the name after validating it. */
    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Customer name is required.");
        this.name = name.trim();
    }

    /** Updates the contact phone after validating it. */
    public void setPhone(String phone) {
        if (phone == null || phone.isBlank()) throw new IllegalArgumentException("Customer phone is required.");
        this.phone = phone.trim();
    }

    /** Deactivates the customer without removing historical rentals. */
    public void deactivate() { active = false; }
}
