package strategies;

public class PrimePlan implements DiscountPlan {
    @Override
    public double applyDiscount(double price) {
        if (price >= 50) {
            return price * 0.8;
        } else {
            return price;
        }
    }

    @Override
    public double applyDeliveryDiscount(double deliveryFee) {
        return deliveryFee * 0.5;
    }

    @Override
    public double getAnnualFee() {
        return 50.0;
    }

    @Override
    public String getLabel() {
        return "prime";
    }
    
}
