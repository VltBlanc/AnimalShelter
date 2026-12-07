package app.model;

import java.util.Date;

public class InventoryItem {

    public int id;

    public String name;

    public ItemCategory category;

    public String unit;

    public int quantity;

    public int threshold;

    public Date expiryDate;

    /**
     * Default constructor
     */
    public InventoryItem() {
    }
}
