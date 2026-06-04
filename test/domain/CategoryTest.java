package domain;

import org.junit.jupiter.api.Test;
import strategies.NoDiscountPolicy;
import strategies.PercentDiscountPolicy;
import static org.junit.jupiter.api.Assertions.*;

public class CategoryTest {

    @Test
    void applyPolicyNoDiscount() {
        Category category = new Category("dairy", new NoDiscountPolicy(), true);
        assertEquals(5.0, category.applyPolicy(5.0), 0.001);
    }

    @Test
    void applyPolicyPercentDiscount() {
        Category category = new Category("dairy", new PercentDiscountPolicy(20.0), true);
        assertEquals(4.0, category.applyPolicy(5.0), 0.001);
    }
}
