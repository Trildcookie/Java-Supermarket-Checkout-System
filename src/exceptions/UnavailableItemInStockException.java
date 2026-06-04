package exceptions;

import domain.CartEntry;
import java.util.List;

public class UnavailableItemInStockException extends Exception {
    List<CartEntry> unavailableItems;

    public UnavailableItemInStockException(List<CartEntry> unavailableItems) {
        super("Some items in the cart are unavailable in stock.");
        this.unavailableItems = unavailableItems;
    }

    public List<CartEntry> getUnavailableItems() {
        return unavailableItems;
    }
    
}
