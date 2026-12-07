package app.model;

import java.time.LocalDate;

/**
 * Item kept in the shelter stock (food, medicine, supplies). An alert is expected
 * when {@code quantity} falls below {@code threshold}.
 */
public class InventoryItem {

    public int id;

    public String name;

    public ItemCategory category;

    public String unit;

    public int quantity;

    public int threshold;

    public LocalDate expiryDate;

    /**
     * Default constructor
     */
    public InventoryItem() {
    }
}
