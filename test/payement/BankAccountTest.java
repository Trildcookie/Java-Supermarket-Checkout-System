package payement;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BankAccountTest {

    @Test
    void initialBalanceStored() {
        BankAccount account = new BankAccount(100.0);
        assertEquals(100.0, account.getBalance(), 0.001);
    }

    @Test
    void depositIncreasesBalance() {
        BankAccount account = new BankAccount(100.0);
        account.deposit(50.0);
        assertEquals(150.0, account.getBalance(), 0.001);
    }

    @Test
    void depositIgnoresNegativeAmount() {
        BankAccount account = new BankAccount(100.0);
        account.deposit(-20.0);
        assertEquals(100.0, account.getBalance(), 0.001);
    }

    @Test
    void withdrawReturnsTrueAndDeductsBalance() {
        BankAccount account = new BankAccount(100.0);
        assertTrue(account.withdraw(40.0));
        assertEquals(60.0, account.getBalance(), 0.001);
    }

    @Test
    void withdrawReturnsFalseWhenInsufficientFunds() {
        BankAccount account = new BankAccount(30.0);
        assertFalse(account.withdraw(50.0));
        assertEquals(30.0, account.getBalance(), 0.001);
    }

    @Test
    void withdrawExactBalanceSucceeds() {
        BankAccount account = new BankAccount(50.0);
        assertTrue(account.withdraw(50.0));
        assertEquals(0.0, account.getBalance(), 0.001);
    }

    @Test
    void withdrawIgnoresNegativeAmount() {
        BankAccount account = new BankAccount(100.0);
        assertFalse(account.withdraw(-10.0));
        assertEquals(100.0, account.getBalance(), 0.001);
    }
}
