package payement;

import java.util.Scanner;
import exceptions.PayementResult;
import exceptions.UnjoinableException;
import domain.Cart;


public class POSDevice {
    private TAS paymentSystem;

    public POSDevice(TAS paymentSystem) {
        this.paymentSystem = paymentSystem;
    }

    public void setTAS(TAS paymentSystem) {
        this.paymentSystem = paymentSystem;
    }

    public TAS getTAS() {
        return paymentSystem;
    }

    public PayementResult processPayment(String cardNumber, String pin, double amount, Cart cart) {

        while (!paymentSystem.openConnection()) {
        }

        try {
            PayementResult result = paymentSystem.authorize(cardNumber, pin, amount);
            if (result != PayementResult.SUCCESS) {
                return result;
            } else {
                // Ask client if he wants bill and print it
                billing(amount, cart);
                return PayementResult.SUCCESS;
            }
        } catch (UnjoinableException e) {
            return PayementResult.AUTH_DENIED;
        }
    }


    public PayementResult processPayment(String cardNumber, String pin, double amount) {

        while (!paymentSystem.openConnection()) {
        }

        try {
            PayementResult result = paymentSystem.authorize(cardNumber, pin, amount);
            if (result != PayementResult.SUCCESS) {
                return result;
            } else {
                return PayementResult.SUCCESS;
            }
        } catch (UnjoinableException e) {
            return PayementResult.AUTH_DENIED;
        }
    }

    public void billing(double amount, Cart cart) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Do you want a bill? (Y/N)");
        String response = scanner.nextLine();

        if (response.equalsIgnoreCase("Y")) {
            // Print bill
            billPrint(amount, cart);
        } else if (!response.equalsIgnoreCase("N")) {
            // Invalid input reask
            System.out.println("Invalid input. Please enter Y or N.");
            scanner.close();
            billing(amount, cart);
        }
    }

    public void billPrint(double amount, Cart cart) {
        System.out.println("----- BILL -----");
        System.out.println(cart);
        System.out.println("Total accounting for customer plan and delivery fee : " + String.format("%.2f", amount) + "$");
        System.out.println("----------------");
    }
}