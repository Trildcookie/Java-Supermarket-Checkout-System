package strategies;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class NoDiscountPolicyTest {

    @Test
    void applyPolicyReturnsSamePrice() {
        NoDiscountPolicy policy = new NoDiscountPolicy();
        assertEquals(10.0, policy.applyPolicy(10.0), 0.001);
    }
}
