package domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    @Test
    void usernameAndPasswordHashStored() {
        Cashier cashier = new Cashier("Alice", "Smith", "alice", "hash123");
        assertEquals("alice", cashier.getUsername());
        assertEquals("hash123", cashier.getPasswordHash());
    }

    @Test
    void idIsPositive() {
        Cashier cashier = new Cashier("Bob", "Jones", "bob", "hash456");
        assertTrue(cashier.getId() > 0);
    }

    @Test
    void eachUserGetsUniqueId() {
        Cashier c1 = new Cashier("User", "One", "user1", "hash1");
        Cashier c2 = new Cashier("User", "Two", "user2", "hash2");
        assertNotEquals(c1.getId(), c2.getId());
    }
}
