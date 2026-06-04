package inventory;

import domain.*;
import strategies.*;
import exceptions.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

public class InventoryManagerTest {

    private InventoryManager manager;
    private Category perishable;
    private Category nonPerishable;

    @BeforeEach
    void setUp() {
        manager = new InventoryManager();
        perishable = new Category("dairy", new NoDiscountPolicy(), true);
        nonPerishable = new Category("fruit-and-vegetables", new NoDiscountPolicy(), false);
        manager.addCategory(perishable);
        manager.addCategory(nonPerishable);
    }

    @Test
    void addItemAndGetItem() throws ItemNotFoundException {
        Item item = new Item("milk", 2.0, perishable, 1.0);
        manager.addItem(item, 10);
        assertEquals(item, manager.getItem("milk"));
    }

    @Test
    void getStockReturnsInitialStock() throws ItemNotFoundException {
        Item item = new Item("milk", 2.0, perishable, 1.0);
        manager.addItem(item, 10);
        assertEquals(10, manager.getStock("milk"));
    }

    @Test
    void decrementReducesStock() throws ItemNotFoundException {
        Item item = new Item("milk", 2.0, perishable, 1.0);
        manager.addItem(item, 10);
        manager.decrement("milk", 3);
        assertEquals(7, manager.getStock("milk"));
    }

    @Test
    void decrementNotifiesErrorObserverOnNegativeStock() throws ItemNotFoundException {
        Item item = new Item("milk", 2.0, perishable, 1.0);
        manager.addItem(item, 2);
        boolean[] notified = {false};
        manager.addErrorObserver(error -> notified[0] = true);
        manager.decrement("milk", 5);
        assertTrue(notified[0]);
    }

    @Test
    void decrementClampsStockToZero() throws ItemNotFoundException {
        Item item = new Item("milk", 2.0, perishable, 1.0);
        manager.addItem(item, 2);
        manager.decrement("milk", 5);
        assertEquals(0, manager.getStock("milk"));
    }

    @Test
    void restockIncreasesStock() {
        try {
            Item item = new Item("milk", 2.0, perishable, 1.0);
            manager.addItem(item, 5);
            manager.restock("milk", 10);
            assertEquals(15, manager.getStock("milk"));
        } catch (ItemNotFoundException e) {
            fail("Unexpected exception: " + e.getMessage());
        }
    }

    @Test
    void restockThrowsForUnknownItem() {
        assertThrows(ItemNotFoundException.class, () -> manager.restock("unknown", 5));
    }

    @Test
    void addCategoryByNameAndRetrieve() throws CategoryNotFoundException {
        manager.addCategory("meat", true);
        assertNotNull(manager.getCategory("meat"));
        assertTrue(manager.getCategory("meat").isPerishable());
    }

    @Test
    void setCategoryPolicyUpdatesPolicy() throws CategoryNotFoundException {
        manager.setCategoryPolicy("dairy", new PercentDiscountPolicy(10.0));
        assertEquals(9.0, manager.getCategory("dairy").applyPolicy(10.0), 0.001);
    }

    @Test
    void setCategoryPolicyThrowsForUnknownCategory() {
        assertThrows(CategoryNotFoundException.class, () ->
            manager.setCategoryPolicy("unknown", new NoDiscountPolicy())
        );
    }

    @Test
    void checkCartReturnsEmptyWhenStockSufficient() {
        Item item = new Item("apple", 1.0, nonPerishable, 0.2);
        manager.addItem(item, 10);
        Cart cart = new Cart();
        cart.addEntry(item, 3);
        assertTrue(manager.checkCart(cart).isEmpty());
    }

    @Test
    void checkCartReturnsMissingEntries() {
        Item item = new Item("apple", 1.0, nonPerishable, 0.2);
        manager.addItem(item, 2);
        Cart cart = new Cart();
        cart.addEntry(item, 5);
        List<CartEntry> missing = manager.checkCart(cart);
        assertEquals(1, missing.size());
        assertEquals("apple", missing.get(0).getItem().getName());
    }

    @Test
    void lowStockNotifiesObserverForPerishableItem() throws ItemNotFoundException {
        Item item = new Item("milk", 2.0, perishable, 1.0);
        manager.addItem(item, 5);
        manager.setThreshold("milk", 3);
        boolean[] notified = {false};
        manager.addStockObserver((i, stock, threshold) -> notified[0] = true);
        manager.decrement("milk", 3);
        assertTrue(notified[0]);
    }

    @Test
    void lowStockDoesNotNotifyForNonPerishableItem() throws ItemNotFoundException {
        Item item = new Item("apple", 1.0, nonPerishable, 0.2);
        manager.addItem(item, 5);
        manager.setThreshold("apple", 3);
        boolean[] notified = {false};
        manager.addStockObserver((i, stock, threshold) -> notified[0] = true);
        manager.decrement("apple", 3);
        assertFalse(notified[0]);
    }
}
