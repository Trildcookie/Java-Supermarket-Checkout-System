package core;

import domain.*;
import exceptions.*;
import payement.BankCard;
import payement.TASimpl;
import strategies.PrimePlan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import static org.junit.jupiter.api.Assertions.*;

public class SupermarketSystemTest {

    private SupermarketSystem system;

    @BeforeEach
    void setup() {
        system = new SupermarketSystem();
        system.setup();
    }

    // --- login ---

    @Test
    void loginWithDefaultManagerSucceeds() throws UserNotFoundException, IncorrectPasswordException {
        String hash = Integer.toString("123456789".hashCode());
        User user = system.login("ceo", hash);
        assertNotNull(user);
        assertTrue(user instanceof Manager);
    }

    @Test
    void loginWithWrongPasswordThrows() {
        assertThrows(IncorrectPasswordException.class, () -> system.login("ceo", "wronghash"));
    }

    @Test
    void loginWithUnknownUserThrows() {
        assertThrows(UserNotFoundException.class, () -> system.login("nobody", "hash"));
    }

    // --- register + login ---

    @Test
    void registerAndLoginCashier() throws UsernameTakenException, UserNotFoundException, IncorrectPasswordException {
        system.registerCashier("Bob", "Smith", "bob", "hash1");
        User user = system.login("bob", "hash1");
        assertTrue(user instanceof Cashier);
    }

    @Test
    void registerDuplicateUsernameThrows() throws UsernameTakenException {
        system.registerCashier("Bob", "Smith", "bob", "hash1");
        assertThrows(UsernameTakenException.class, () ->
            system.registerCashier("Bob", "Jones", "bob", "hash2")
        );
    }

    // --- catalogue management ---

    @Test
    void addItemAndScanInCheckout() throws Exception {
        system.addItem("apple", "Fruits and vegetables", 5, 1, 20);
        system.registerCustomer("Alice", "D", "alice", "hash");
        system.startCheckout("alice");
        system.scanItem("apple", 3);
        assertEquals(15.0, system.computeBill(), 0.001);
    }

    @Test
    void setCategoryDiscountAffectsBill() throws Exception {
        system.addItem("milk", "Dairy", 10, 1, 20);
        system.setCategoryDiscount("Dairy", 50.0); // 50% off
        system.registerCustomer("Alice", "D", "alice", "hash");
        system.startCheckout("alice");
        system.scanItem("milk", 2); // 2 * 10 * 0.5 = 10.0
        assertEquals(10.0, system.computeBill(), 0.001);
    }

    // --- full checkout flow ---

    @Test
    void fullCheckoutReducesStock() throws Exception {
        System.setIn(new ByteArrayInputStream("N\n".getBytes()));
        system.addItem("apple", "Fruits and vegetables", 5, 1, 10);
        system.registerCustomer("Alice", "D", "alice", "hash");
        system.startCheckout("alice");
        system.scanItem("apple", 2);

        TASimpl tas = (TASimpl) system.getTAS();
        BankCard card = tas.createAccount(100.0, "9999");

        system.pay(card.getCardNumber(), "9999");
        assertEquals(8, system.getStockLevels().get("apple"));
    }

    @Test
    void scanUnknownItemThrows() throws Exception {
        system.registerCustomer("Alice", "D", "alice", "hash");
        system.startCheckout("alice");
        assertThrows(ItemNotFoundException.class, () -> system.scanItem("ghost", 1));
    }
}
