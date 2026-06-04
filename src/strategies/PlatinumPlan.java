package strategies;

public class PlatinumPlan implements DiscountPlan {

    @Override
    public double applyDiscount(double price) {
        return price * 0.7;
    }

    @Override
    public double applyDeliveryDiscount(double deliveryFee) {
        return 0.0;
    }

    @Override
    public double getAnnualFee() {
        return 200.0;
    }

    @Override
    public String getLabel() {
        return "platinum";
    }
}
