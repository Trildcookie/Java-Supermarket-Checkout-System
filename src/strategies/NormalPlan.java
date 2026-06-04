package strategies;

public class NormalPlan implements DiscountPlan {
    @Override
    public double applyDiscount(double price) {
        return price;
    }

    @Override
    public double applyDeliveryDiscount(double deliveryFee) {
        return deliveryFee;
    }

    @Override
    public double getAnnualFee() {
        return 0.0;
    }

    @Override
    public String getLabel() {
        return "standard";
    }
    
}
