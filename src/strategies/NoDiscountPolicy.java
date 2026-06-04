package strategies;

public class NoDiscountPolicy implements PricingPolicy {
    @Override
    public double applyPolicy(double price) {
        return price;
    }

    @Override
    public String getLabel() {
        return "standard";
    }
}
