package exceptions;

public class CheckoutNotStarted extends Exception {
    public CheckoutNotStarted(String message){
        super(message);
    }
}
