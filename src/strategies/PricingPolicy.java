package strategies;

// Policy interface
public interface PricingPolicy {
    // Apply the policy to the price
    double applyPolicy(double price);
    // Policy name
    String getLabel();
}