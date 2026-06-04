package domain;

import org.junit.jupiter.api.Test;
import strategies.NoDiscountPolicy;
import static org.junit.jupiter.api.Assertions.*;

public class CartTest {

    private Item makeItem(double price, double weight) {
        Category category = new Category("fruit-and-vegetables", new NoDiscountPolicy(), false);
        return new Item("apple", price, category, weight);
    }

    @Test
    void emptyCartTotalPriceIsZero() {
        Cart cart = new Cart();
        assertEquals(0.0, cart.getTotalPrice(), 0.001);
    }

    @Test
    void emptyCartTotalWeightIsZero() {
        Cart cart = new Cart();
        assertEquals(0.0, cart.getTotalWeight(), 0.001);
    }

    @Test
    void getTotalPriceSumsEntries() {
        Cart cart = new Cart();
        cart.addEntry(makeItem(2.0, 1.0), 3); // 6.0
        cart.addEntry(makeItem(5.0, 0.5), 2); // 10.0
        assertEquals(16.0, cart.getTotalPrice(), 0.001);
    }

    @Test
    void getTotalWeightSumsEntries() {
        Cart cart = new Cart();
        cart.addEntry(makeItem(2.0, 1.0), 3); // 3.0 kg
        cart.addEntry(makeItem(5.0, 2.0), 2); // 4.0 kg
        assertEquals(7.0, cart.getTotalWeight(), 0.001);
    }

    @Test
    void clearEmptiesCart() {
        Cart cart = new Cart();
        cart.addEntry(makeItem(2.0, 1.0), 3);
        cart.clear();
        assertEquals(0.0, cart.getTotalPrice(), 0.001);
    }
}
