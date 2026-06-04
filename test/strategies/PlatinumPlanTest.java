package strategies;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PlatinumPlanTest {

    @Test
    void alwaysApplies30PercentDiscount() {
        PlatinumPlan plan = new PlatinumPlan();
        assertEquals(70.0, plan.applyDiscount(100.0), 0.001);
    }

    @Test
    void discountAppliedOnSmallAmount() {
        PlatinumPlan plan = new PlatinumPlan();
        assertEquals(7.0, plan.applyDiscount(10.0), 0.001);
    }
}
