package exceptions;

public class ItemNotFoundException extends Exception {
    private String itemName;

    public ItemNotFoundException(String itemName) {
        super("Item not found: " + itemName);
        this.itemName = itemName;
    }
    
    public String getItemName() {
        return itemName;
    }
}
