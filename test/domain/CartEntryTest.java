package domain;

import org.junit.jupiter.api.Test;
import strategies.NoDiscountPolicy;
import static org.junit.jupiter.api.Assertions.*;

public class CartEntryTest {

    private Item makeItem(double price, double weight) {
        Category category = new Category("fruit-and-vegetables", new NoDiscountPolicy(), false);
        return new Item("apple", price, category, weight);
    }

    @Test
    void getPriceMultipliesQuantity() {
        CartEntry entry = new CartEntry(makeItem(2.0, 0.5), 3);
        assertEquals(6.0, entry.getPrice(), 0.001);
    }

    @Test
    void getWeightMultipliesQuantity() {
        CartEntry entry = new CartEntry(makeItem(2.0, 0.5), 4);
        assertEquals(2.0, entry.getWeight(), 0.001);
    }
}
