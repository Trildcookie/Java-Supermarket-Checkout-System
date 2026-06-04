package domain;
import java.util.List;
import java.util.ArrayList;

public class Cart {
    private List<CartEntry> entries;

    // Constructor
    public Cart() {
        this.entries = new ArrayList<>();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (CartEntry entry : entries) {
            sb.append(entry.toString()).append("\n");
        }
        return sb.toString();
    }

    // Getters and setters
    public void addEntry(CartEntry entry) {
        this.entries.add(entry);
    }

    public void addEntry(Item item, int quantity) {
        this.entries.add(new CartEntry(item, quantity));
    }

    public void removeEntry(CartEntry entry) {
        this.entries.remove(entry);
    }

    public void removeEntry(Item item) {
        this.entries.removeIf(entry -> entry.getItem().equals(item));
    }

    public List<CartEntry> getEntries() {
        return new ArrayList<>(entries);
    }

    // Total price and weight of the cart
    public double getTotalPrice() {
        double total = 0.0;
        for (CartEntry entry : entries) {
            total += entry.getPrice();
        }        
        return total;
    }

    public double getTotalWeight() {
        double total = 0.0;
        for (CartEntry entry : entries) {
            total += entry.getWeight();
        }
        return total;
    }

    // Clear the cart
    public void clear() {
        this.entries.clear();
    }
}
