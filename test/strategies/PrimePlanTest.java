package strategies;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PrimePlanTest {

    @Test
    void noDiscountBelowThreshold() {
        PrimePlan plan = new PrimePlan();
        assertEquals(40.0, plan.applyDiscount(40.0), 0.001);
    }

    @Test
    void discountAppliedAtExactlyFifty() {
        PrimePlan plan = new PrimePlan();
        assertEquals(40.0, plan.applyDiscount(50.0), 0.001);
    }

    @Test
    void discountAppliedAboveThreshold() {
        PrimePlan plan = new PrimePlan();
        assertEquals(80.0, plan.applyDiscount(100.0), 0.001);
    }
}
