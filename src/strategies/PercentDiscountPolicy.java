package strategies;

public class PercentDiscountPolicy implements PricingPolicy {
    private double percentage;

    // Constructor
    public PercentDiscountPolicy(double percentage) {
        this.percentage = percentage;
    }

    // Getters and setters
    public double getPercentage() {
        return percentage;
    }

    public void setPercentage(double percentage) {
        this.percentage = percentage;
    }

    // Apply the policy to the price
    @Override
    public double applyPolicy(double price) {
        return price * (1 - percentage / 100);
    }

    // Policy name
    @Override
    public String getLabel() {
        return "Percent Discount (" + percentage + "%)";
    }
    
}
