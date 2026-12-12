package app.model;

import java.time.LocalDate;

/**
 * Entry or exit of a quantity of an {@link InventoryItem} at a given date.
 */
public class StockMovement {

    public LocalDate date;

    public MovementType type;

    public int quantity;

    /**
     * Default constructor
     */
    public StockMovement() {
    }
}
