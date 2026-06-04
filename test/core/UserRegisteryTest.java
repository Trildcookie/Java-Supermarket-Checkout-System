package core;

import domain.User;
import domain.Manager;
import exceptions.UserNotFoundException;
import exceptions.UsernameTakenException;
import exceptions.IncorrectPasswordException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UserRegisteryTest {

    private UserRegistery registry;

    @BeforeEach
    void setUp() {
        registry = new UserRegistery();
    }

    @Test
    void registerAndRetrieveCashier() throws UsernameTakenException, UserNotFoundException {
        registry.registerCashier("Alice", "Smith", "alice", "hash123");
        User user = registry.getUser("alice");
        assertNotNull(user);
        assertEquals("alice", user.getUsername());
    }

    @Test
    void registerAndRetrieveCustomer() throws UsernameTakenException, UserNotFoundException {
        registry.registerCustomer("Bob", "Jones", "bob", "hash456");
        User user = registry.getUser("bob");
        assertNotNull(user);
        assertEquals("bob", user.getUsername());
    }

    @Test
    void registerAndFailRetrieveCustomer() throws UsernameTakenException, UserNotFoundException {
        registry.registerCustomer("Bob", "Jones", "bob", "hash456");
        assertThrows(UserNotFoundException.class, () ->
            registry.getUser("alice")
        );
    }

    @Test
    void registerDuplicateUsernameThrows() throws UsernameTakenException {
        registry.registerCashier("Alice", "Smith", "alice", "hash123");
        assertThrows(UsernameTakenException.class, () ->
            registry.registerCashier("Alice", "Smith", "alice", "hash999")
        );
    }

    @Test
    void loginReturnsCorrectUser() throws UsernameTakenException, UserNotFoundException, IncorrectPasswordException {
        registry.registerCashier("Alice", "Smith", "alice", "hash123");
        User user = registry.login("alice", "hash123");
        assertEquals("alice", user.getUsername());
    }

    @Test
    void loginWrongPasswordThrows() throws UsernameTakenException {
        registry.registerCashier("Alice", "Smith", "alice", "hash123");
        assertThrows(IncorrectPasswordException.class, () ->
            registry.login("alice", "wronghash")
        );
    }

    @Test
    void loginUnknownUserThrows() {
        assertThrows(UserNotFoundException.class, () ->
            registry.login("nobody", "hash")
        );
    }

    @Test
    void getAllManagersReturnsOnlyManagers() throws UsernameTakenException {
        registry.registerManager("Manager", "One", "mgr1", "hash1");
        registry.registerCashier("Alice", "Smith", "alice", "hash2");
        assertEquals(1, registry.getAllManagers().size());
        assertInstanceOf(Manager.class, registry.getAllManagers().get(0));
    }
}
