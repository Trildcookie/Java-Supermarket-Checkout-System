package utils;

public class CardNumberGenerator {
    private static int currentCardNumber = 0;
    
    public static int generateCardNumber() {
        return ++currentCardNumber;
    }
}

