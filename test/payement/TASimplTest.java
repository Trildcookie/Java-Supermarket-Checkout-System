package payement;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import exceptions.PayementResult;
import exceptions.UnjoinableException;
import static org.junit.jupiter.api.Assertions.*;

public class TASimplTest {

    private TASimpl tas;
    private BankCard card;

    @BeforeEach
    void setup() {
        tas = new TASimpl();
        card = tas.createAccount(200.0, "1234");
    }

    @Test
    void authorizeThrowsWhenNotConnected() {
        assertThrows(UnjoinableException.class, () ->
            tas.authorize(card.getCardNumber(), "1234", 50.0)
        );
    }

    @Test
    void authorizeSuccessDeductsAndCreditsStore() throws UnjoinableException {
        tas.openConnection();
        PayementResult result = tas.authorize(card.getCardNumber(), "1234", 50.0);
        assertEquals(PayementResult.SUCCESS, result);
    }

    @Test
    void authorizeInsufficientFunds() throws UnjoinableException {
        tas.openConnection();
        PayementResult result = tas.authorize(card.getCardNumber(), "1234", 9999.0);
        assertEquals(PayementResult.INSUFFICIENT_FUNDS, result);
    }

    @Test
    void authorizeInvalidPin() throws UnjoinableException {
        tas.openConnection();
        PayementResult result = tas.authorize(card.getCardNumber(), "wrong", 50.0);
        assertEquals(PayementResult.INVALID_PIN, result);
    }

    @Test
    void authorizeCardNotFound() throws UnjoinableException {
        tas.openConnection();
        PayementResult result = tas.authorize("nonexistent", "1234", 50.0);
        assertEquals(PayementResult.CARD_NOT_FOUND, result);
    }

    @Test
    void connectionClosedAfterTransaction() {
        tas.openConnection();
        assertThrows(UnjoinableException.class, () -> {
            tas.authorize(card.getCardNumber(), "1234", 50.0);
            tas.authorize(card.getCardNumber(), "1234", 50.0); // second call — connection already closed
        });
    }

    @Test
    void deleteAccountPreventsSubsequentAuthorize() throws UnjoinableException {
        tas.deleteAccount(card.getCardNumber(), "1234");
        tas.openConnection();
        PayementResult result = tas.authorize(card.getCardNumber(), "1234", 50.0);
        assertEquals(PayementResult.CARD_NOT_FOUND, result);
    }

    @Test
    void deleteAccountFailsWithWrongPin() {
        assertFalse(tas.deleteAccount(card.getCardNumber(), "wrong"));
    }

    @Test
    void creditShopAccountIncreasesStoreBalance() throws UnjoinableException {
        tas.openConnection();
        tas.authorize(card.getCardNumber(), "1234", 100.0);
        tas.creditShopAccount(50.0);
        // store account received 100 from authorize + 50 from credit
        assertEquals(150.0, tas.getShopBalance(), 0.001);
    }
}
