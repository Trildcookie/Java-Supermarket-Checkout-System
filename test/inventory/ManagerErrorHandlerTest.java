package inventory;

import core.UserRegistery;
import domain.Manager;
import exceptions.ManagerError;
import exceptions.NegativeStockError;
import exceptions.UsernameTakenException;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class ManagerErrorHandlerTest {

    private UserRegistery registry;
    private ManagerErrorHandler handler;

    @BeforeEach
    void setUp() {
        try {
            registry = new UserRegistery();
            registry.registerManager("Manager1", "Manager1", "mgr1", "hash1");
            handler = new ManagerErrorHandler(registry);
        } catch (UsernameTakenException e) {
            fail("Unexpected exception: " + e.getMessage());
        }
    }

    @Test
    void onErrorAddsErrorToAllManagers() {
        ManagerError error = new NegativeStockError("milk", 5, 2);
        handler.onError(error);
        Manager manager = (Manager) registry.getAllManagers().get(0);
        assertEquals(1, manager.getErrors().size());
    }

    @Test
    void errorMessageContainsItemName() {
        ManagerError error = new NegativeStockError("milk", 5, 2);
        handler.onError(error);
        Manager manager = (Manager) registry.getAllManagers().get(0);
        assertTrue(manager.getErrors().get(0).getMessage().contains("milk"));
    }
}
