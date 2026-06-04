package payement;

import exceptions.PayementResult;
import exceptions.UnjoinableException;

public interface TAS {
    boolean openConnection();
    void closeConnection();
    double getShopBalance();
    BankCard createAccount(double initialBalance, String pin);
    PayementResult authorize(String cardNumber, String pin, double amount) throws UnjoinableException;
}
