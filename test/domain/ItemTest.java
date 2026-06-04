package domain;

import org.junit.jupiter.api.Test;
import strategies.NoDiscountPolicy;
import strategies.PercentDiscountPolicy;
import static org.junit.jupiter.api.Assertions.*;

public class ItemTest {

    @Test
    void getPolicyPriceNoDiscount() {
        Category category = new Category("fruit-and-vegetables", new NoDiscountPolicy(), false);
        Item item = new Item("apple", 2.0, category, 0.5);
        assertEquals(2.0, item.getPolicyPrice(), 0.001);
    }

    @Test
    void getPolicyPriceWithDiscount() {
        Category category = new Category("dairy", new PercentDiscountPolicy(10.0), true);
        Item item = new Item("milk", 3.0, category, 1.0);
        assertEquals(2.7, item.getPolicyPrice(), 0.001);
    }
}
