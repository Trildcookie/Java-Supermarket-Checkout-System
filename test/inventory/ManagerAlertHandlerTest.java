package inventory;

import core.UserRegistery;
import domain.Category;
import domain.Item;
import domain.Manager;
import exceptions.UsernameTakenException;
import strategies.NoDiscountPolicy;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class ManagerAlertHandlerTest {

    private UserRegistery registry;
    private ManagerAlertHandler handler;
    private Category perishable;

    @BeforeEach
    void setUp() {
        try {
            registry = new UserRegistery();
            registry.registerManager("Manager1", "Manager1","mgr1", "hash1");
            registry.registerManager("Manager2", "Manager2","mgr2", "hash2");
            handler = new ManagerAlertHandler(registry);
            perishable = new Category("dairy", new NoDiscountPolicy(), true);
        } catch (UsernameTakenException e) {
            fail("Unexpected exception: " + e.getMessage());
        }
    }

    @Test
    void onLowStockAddsAlertToAllManagers() {
        Item item = new Item("milk", 2.0, perishable, 1.0);
        handler.onLowStock(item, 2, 5);
        for (Object user : registry.getAllManagers()) {
            Manager manager = (Manager) user;
            assertEquals(1, manager.getLowStockAlerts().size());
        }
    }

    @Test
    void alertContainsCorrectItem() {
        Item item = new Item("milk", 2.0, perishable, 1.0);
        handler.onLowStock(item, 2, 5);
        Manager manager = (Manager) registry.getAllManagers().get(0);
        assertEquals(item, manager.getLowStockAlerts().get(0).getItem());
    }
}
