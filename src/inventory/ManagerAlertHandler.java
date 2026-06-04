package inventory;

import core.UserRegistery;
import domain.Item;
import domain.Manager;
import inventory.LowStockAlert;

public class ManagerAlertHandler implements StockObserver {
    private UserRegistery userRegistry;

    public ManagerAlertHandler(UserRegistery userRegistry) {
        this.userRegistry = userRegistry;
    }

    @Override
    public void onLowStock(Item item, int stock, int threshold) {
        for (Object user : userRegistry.getAllManagers()) {
            Manager manager = (Manager) user;
            manager.addLowStockAlert(new LowStockAlert(item, stock, threshold));
        }
    }
}
