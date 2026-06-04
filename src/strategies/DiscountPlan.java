package strategies;

public interface DiscountPlan {
    double applyDiscount(double price);
    double applyDeliveryDiscount(double deliveryFee);
    double getAnnualFee();
    String getLabel();
}
