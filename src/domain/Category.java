package domain;
import strategies.PricingPolicy;

public class Category {
    private String name;
    private PricingPolicy pricingPolicy;
    private boolean isPerishable;

    // Constructor
    public Category(String name, PricingPolicy pricingPolicy, boolean isPerishable) {
        this.name = name;
        this.pricingPolicy = pricingPolicy;
        this.isPerishable = isPerishable;
    }

    // Getters and setters
    public boolean isPerishable() {
        return isPerishable;
    }

    public void setPerishable(boolean perishable) {
        isPerishable = perishable;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public PricingPolicy getPricingPolicy() {
        return pricingPolicy;
    }

    public void setPricingPolicy(PricingPolicy pricingPolicy) {
        this.pricingPolicy = pricingPolicy;
    }

    // Overrides 
    @Override
    public String toString() {
        return "Category : " + name;
    }

    // Apply the policy to a given price
    public double applyPolicy(double price) {
        return pricingPolicy.applyPolicy(price);
    }
}
