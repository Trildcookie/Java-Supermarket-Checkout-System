package inventory;

import domain.Item;

public interface StockObserver {
    void onLowStock(Item item, int stock, int threshold);
}
