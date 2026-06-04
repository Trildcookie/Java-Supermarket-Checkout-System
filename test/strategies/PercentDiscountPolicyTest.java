package strategies;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PercentDiscountPolicyTest {

    @Test
    void applyPolicy10Percent() {
        PercentDiscountPolicy policy = new PercentDiscountPolicy(10.0);
        assertEquals(9.0, policy.applyPolicy(10.0), 0.001);
    }

    @Test
    void applyPolicy0Percent() {
        PercentDiscountPolicy policy = new PercentDiscountPolicy(0.0);
        assertEquals(10.0, policy.applyPolicy(10.0), 0.001);
    }

    @Test
    void applyPolicy100Percent() {
        PercentDiscountPolicy policy = new PercentDiscountPolicy(100.0);
        assertEquals(0.0, policy.applyPolicy(10.0), 0.001);
    }
}
