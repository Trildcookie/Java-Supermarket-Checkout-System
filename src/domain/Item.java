package domain;

public class Item {
    private String name;
    private double price;
    private Category category;
    private double weight;

    // Constructor
    public Item(String name, double price, Category category, double weight) {
        this.name = name;
        this.price = price;
        this.category = category;
        this.weight = weight;
    }

    // Getters and setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    // Overrides
    @Override
    public String toString() {
        return "Item : " + name;
    }

    // Get price after policy
    public double getPolicyPrice() {
        return category.applyPolicy(price);
    }
}
