package payement;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import exceptions.PayementResult;
import domain.Cart;
import java.io.ByteArrayInputStream;
import static org.junit.jupiter.api.Assertions.*;

public class POSDeviceTest {

    private TASimpl tas;
    private POSDevice pos;
    private BankCard card;
    private Cart cart;

    @BeforeEach
    void setup() {
        tas = new TASimpl();
        pos = new POSDevice(tas);
        card = tas.createAccount(200.0, "1234");
        cart = new Cart();
    }

    @Test
    void processPaymentSuccessNoBill() {
        System.setIn(new ByteArrayInputStream("N\n".getBytes()));
        PayementResult result = pos.processPayment(card.getCardNumber(), "1234", 50.0, cart);
        assertEquals(PayementResult.SUCCESS, result);
    }

    @Test
    void processPaymentSuccessWithBill() {
        System.setIn(new ByteArrayInputStream("Y\n".getBytes()));
        PayementResult result = pos.processPayment(card.getCardNumber(), "1234", 50.0, cart);
        assertEquals(PayementResult.SUCCESS, result);
    }

    @Test
    void processPaymentInvalidPin() {
        PayementResult result = pos.processPayment(card.getCardNumber(), "wrong", 50.0, cart);
        assertEquals(PayementResult.INVALID_PIN, result);
    }

    @Test
    void processPaymentInsufficientFunds() {
        PayementResult result = pos.processPayment(card.getCardNumber(), "1234", 9999.0, cart);
        assertEquals(PayementResult.INSUFFICIENT_FUNDS, result);
    }

    @Test
    void processPaymentCardNotFound() {
        PayementResult result = pos.processPayment("nonexistent", "1234", 50.0, cart);
        assertEquals(PayementResult.CARD_NOT_FOUND, result);
    }
}
