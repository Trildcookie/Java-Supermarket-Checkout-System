package strategies;

import exceptions.ExceededWeightLimitException;

public class StandardDeliveryFee implements DeliveryFee {

    @Override
    public double calculateDeliveryFee(double weight, double distance) throws ExceededWeightLimitException {
        if (weight > 50) {
            throw new ExceededWeightLimitException("Weight exceeds the maximum limit of 50 kg.");
        } else if (weight > 10) {
            return 15 + (weight * distance * 0.05);
        } else {
            return 15;
        }
    }

    @Override
    public String getLabel() {
        return "Standard Delivery";
    }

}