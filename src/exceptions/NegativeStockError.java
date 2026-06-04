package exceptions;

import domain.Item;

public class NegativeStockError extends ManagerError {
    private String item_name;
    private int requested;
    private int available;

    public NegativeStockError(String item_name, int requested, int available) {
        super("Stock mismatch for " + item_name
            + ": bought " + requested + ", available " + available);

        this.item_name = item_name;
        this.requested = requested;
        this.available = available;
    }

    public String getItemName() {
        return item_name;
    }

    public int getRequested() {
        return requested;
    }

    public int getAvailable() {
        return available;
    }

}
