package strategies;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class NormalPlanTest {

    @Test
    void applyDiscountReturnsSamePrice() {
        NormalPlan plan = new NormalPlan();
        assertEquals(40.0, plan.applyDiscount(40.0), 0.001);
    }
}
