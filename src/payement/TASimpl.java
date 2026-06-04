package payement;

import utils.CardNumberGenerator;
import java.util.Map;
import exceptions.PayementResult;
import exceptions.UnjoinableException;

public class TASimpl implements TAS {
    private Map<String, BankAccount> accounts; // Key is card number
    private Map<String, BankCard> cards; // Key is card number
    private BankAccount storeAccount;
    private boolean isConnected;

    public TASimpl(Map<String, BankAccount> accounts, Map<String, BankCard> cards, BankAccount storeAccount) {
        this.accounts = accounts;
        this.cards = cards;
        this.storeAccount = storeAccount;
    }

    public TASimpl() {
        accounts = new java.util.HashMap<>();
        cards = new java.util.HashMap<>();
        storeAccount = new BankAccount(0);
    }

    private String hash(String pin) {
        return String.valueOf(pin.hashCode());
    }

    public BankCard createAccount(double initialBalance, String pin) {
        BankAccount account = new BankAccount(initialBalance);

        String cardNumber = String.valueOf(CardNumberGenerator.generateCardNumber());
        BankCard card = new BankCard(cardNumber, hash(pin));

        accounts.put(card.getCardNumber(), account);
        cards.put(card.getCardNumber(), card);
        return card;
    }

    public boolean deleteAccount(String cardNumber, String pin) {
        BankCard card = cards.get(cardNumber);
        if (card != null && card.checkPin(hash(pin))) {
            accounts.remove(cardNumber);
            cards.remove(cardNumber);
            return true;
        }
        return false;
    }

    public void creditShopAccount(double amount) {
        storeAccount.deposit(amount);
    }

    public double getShopBalance() {
        return storeAccount.getBalance();
    }

    public void closeConnection() {
        isConnected = false;
    }

    public boolean openConnection() {
        isConnected = true;
        return true;
    }

    public PayementResult authorize(String cardNumber, String pin, double amount) throws UnjoinableException {
        
        if (!isConnected) {
            throw new UnjoinableException("Connection is not open");
        }

        BankCard card = cards.get(cardNumber);
        if (card == null) {
            closeConnection();
            return PayementResult.CARD_NOT_FOUND;
        }
        if (!card.checkPin(hash(pin))) {
            closeConnection();
            return PayementResult.INVALID_PIN;
        }
        BankAccount account = accounts.get(cardNumber);
        if (account.withdraw(amount)) { 
            storeAccount.deposit(amount);
            closeConnection();
            return PayementResult.SUCCESS;
        } else {
            closeConnection();
            return PayementResult.INSUFFICIENT_FUNDS;
        }   
    }
}
