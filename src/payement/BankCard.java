package payement;

public class BankCard {
    private String cardNumber;
    private String pinHash;

    public BankCard(String cardNumber, String pinHash) {
        this.cardNumber = cardNumber;
        this.pinHash = pinHash;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public boolean checkPin(String pinHash) {
        return this.pinHash.equals(pinHash);
    }
    
}
