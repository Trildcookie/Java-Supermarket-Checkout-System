package core;

import domain.*;
import inventory.InventoryManager;
import payement.POSDevice;
import payement.TASimpl;
import payement.BankCard;
import strategies.*;
import exceptions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import static org.junit.jupiter.api.Assertions.*;

public class CashRegisterTest {

    private CashRegister register;
    private InventoryManager inventory;
    private Customer customer;
    private TASimpl tas;
    private BankCard card;
    private Item apple;

    @BeforeEach
    void setup() throws CategoryNotFoundException {
        tas = new TASimpl();
        POSDevice pos = new POSDevice(tas);
        inventory = new InventoryManager();
        inventory.addCategory(new Category("fruit-and-vegetables", new NoDiscountPolicy(), false));
        apple = new Item("apple", 5.0, inventory.getCategory("fruit-and-vegetables"), 1.0);
        inventory.addItem(apple, 10);

        customer = new Customer("Alice", "Smith", "alice", "hash");
        register = new CashRegister(pos, inventory, new StandardDeliveryFee());
        card = tas.createAccount(500.0, "1234");
    }

    // --- open / close ---

    @Test
    void openCreatesCartAndSetsCustomer() {
        register.open(customer);
        assertNotNull(register.getCart());
    }

    @Test
    void closeNullsCart() {
        register.open(customer);
        register.close();
        assertNull(register.getCart());
    }

    // --- scanItem ---

    @Test
    void scanItemAddsEntryToCart() throws ItemNotFoundException, CheckoutNotStarted {
        register.open(customer);
        register.scanItem("apple", 3);
        assertEquals(3, register.getCart().getEntries().get(0).getQuantity());
    }

    @Test
    void scanItemThrowsForUnknownItem() {
        register.open(customer);
        assertThrows(ItemNotFoundException.class, () -> register.scanItem("unknown", 1));
    }

    // --- computeBill ---

    @Test
    void computeBillNoDeliveryNoPlan() throws ItemNotFoundException, ExceededWeightLimitException, CheckoutNotStarted {
        register.open(customer);
        register.scanItem("apple", 2); // 2 * 5.0 = 10.0
        assertEquals(10.0, register.computeBill(), 0.001);
    }

    @Test
    void computeBillWithPrimePlanAboveThreshold() throws ItemNotFoundException, ExceededWeightLimitException, CheckoutNotStarted {
        customer.setDiscountPlan(new PrimePlan());
        register.open(customer);
        register.scanItem("apple", 12); // 12 * 5.0 = 60.0 → 20% off = 48.0
        assertEquals(48.0, register.computeBill(), 0.001);
    }

    @Test
    void computeBillWithDelivery() throws ItemNotFoundException, ExceededWeightLimitException, CheckoutNotStarted {
        customer.setRequestDelivery(true);
        customer.setDistance(10.0); // weight=2kg < 10kg → flat fee 15.0, no plan reduction
        register.open(customer);
        register.scanItem("apple", 2); // 10.0 + 15.0 = 25.0
        assertEquals(25.0, register.computeBill(), 0.001);
    }

    @Test
    void computeBillThrowsWhenWeightExceeds50kg() throws ItemNotFoundException, CategoryNotFoundException, CheckoutNotStarted {
        Item heavy = new Item("stone", 1.0, inventory.getCategory("fruit-and-vegetables"), 10.0);
        inventory.addItem(heavy, 20);
        customer.setRequestDelivery(true);
        customer.setDistance(5.0);
        register.open(customer);
        register.scanItem("stone", 6); // 60kg > 50kg
        assertThrows(ExceededWeightLimitException.class, () -> register.computeBill());
    }

    // --- processPayment ---

    @Test
    void processPaymentSuccessClosesRegister() throws ExceededWeightLimitException, UnavailableItemInStockException, ItemNotFoundException, CheckoutNotStarted {
        System.setIn(new ByteArrayInputStream("N\n".getBytes()));
        register.open(customer);
        register.scanItem("apple", 1);
        PayementResult result = register.processPayment(card.getCardNumber(), "1234");
        assertEquals(PayementResult.SUCCESS, result);
        assertNull(register.getCart());
    }

    @Test
    void processPaymentFailsWhenStockInsufficient() throws ItemNotFoundException, ExceededWeightLimitException, CheckoutNotStarted {
        register.open(customer);
        register.scanItem("apple", 1);
        inventory.restock("apple", -10); // drain stock via restock trick won't work, set directly
        // Instead: scan more than available stock
        register.scanItem("apple", 9); // total 10, but we only have 10 — should pass checkCart
        // Let's exceed it
        register.scanItem("apple", 1); // now 11 > 10
        assertThrows(UnavailableItemInStockException.class,
            () -> register.processPayment(card.getCardNumber(), "1234"));
    }

    @Test
    void processPaymentInvalidPin() throws ExceededWeightLimitException, UnavailableItemInStockException, ItemNotFoundException, CheckoutNotStarted {
        System.setIn(new ByteArrayInputStream("N\n".getBytes()));
        register.open(customer);
        register.scanItem("apple", 1);
        PayementResult result = register.processPayment(card.getCardNumber(), "wrong");
        assertEquals(PayementResult.INVALID_PIN, result);
    }
}
