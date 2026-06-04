package domain;

public class CartEntry {
    private Item item;
    private int quantity;

    // Constructor
    public CartEntry(Item item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    // Getters and setters
    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    // Overrides
    @Override
    public String toString() {
        return item.getName() + " x " + quantity + "  (" + String.format("%.2f", getPrice()) + "$)";
    }

    // Total price of the entry
    public double getPrice() {
        return item.getPolicyPrice() * quantity;
    }

    // Total weight of the entry
    public double getWeight() {
        return item.getWeight() * quantity;
    }
}
