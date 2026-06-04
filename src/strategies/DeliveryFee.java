package strategies;
import exceptions.ExceededWeightLimitException;

public interface DeliveryFee {
    double calculateDeliveryFee(double weight, double distance) throws ExceededWeightLimitException;
    String getLabel();
}
