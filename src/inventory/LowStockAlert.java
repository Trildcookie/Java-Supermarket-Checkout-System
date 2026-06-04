package inventory;
import domain.Item;

public class LowStockAlert {
    private int stock;
    private Item item;
    private int threshold;

    public LowStockAlert(Item item, int stock, int threshold) {
        this.item = item;
        this.stock = stock;
        this.threshold = threshold;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public int getThreshold() {
        return threshold;
    }

    public void setThreshold(int threshold) {
        this.threshold = threshold;
    }

    public String toString(){
        return "LowStockAlert : " + item.getName() + " | stock : " + getStock();
    }
}
