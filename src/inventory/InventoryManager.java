package inventory;

import domain.Cart;
import domain.CartEntry;
import domain.Category;
import domain.Item;
import exceptions.ManagerError;
import exceptions.NegativeStockError;
import exceptions.ItemNotFoundException;
import exceptions.CategoryNotFoundException;
import strategies.NoDiscountPolicy;
import strategies.PricingPolicy;
import core.UserRegistery;
import exceptions.UsernameTakenException;
import exceptions.UserNotFoundException;
import exceptions.IncorrectPasswordException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InventoryManager {
    private Map<String, Item> catalogue;
    private Map<String, Category> categories;
    private Map<String, Integer> stockLevels;
    private Map<String, Integer> thresholds;
    private List<StockObserver> stockObservers;
    private List<ErrorObserver> errorObservers;

    public InventoryManager() {
        this.catalogue = new HashMap<>();
        this.categories = new HashMap<>();
        this.stockLevels = new HashMap<>();
        this.thresholds = new HashMap<>();
        this.stockObservers = new ArrayList<>();
        this.errorObservers = new ArrayList<>();
    }

    public Map<String, Integer> getStockLevels() {
        return stockLevels;
    }

    public Map<String, Integer> getThresholds() {
        return thresholds;
    }

    public Map<String, Category> getCategories() {
        return categories;
    }

    // Catalogue management
    public void addItem(Item item, int initialStock) {
        catalogue.put(item.getName().toLowerCase(), item);
        stockLevels.put(item.getName().toLowerCase(), initialStock);
    }

    public void addItem(String name, String categoryName, int price, int weight, int initialStock) throws CategoryNotFoundException {
        Category category = categories.get(categoryName.toLowerCase());
        if (category == null) {
            throw new CategoryNotFoundException(categoryName);
        }
        Item item = new Item(name, price, category, weight);
        addItem(item, initialStock);
    }

    public Item getItem(String name) throws ItemNotFoundException {
        Item item = catalogue.get(name.toLowerCase());
        if (item == null) {
            throw new ItemNotFoundException(name);
        }
        return item;
    }

    public int getStock(String itemName) throws ItemNotFoundException {
        Item item = getItem(itemName);
        return stockLevels.getOrDefault(item.getName(), 0);
    }

    public void addCategory(Category category) {
        categories.put(category.getName().toLowerCase(), category);
    }

    public void addCategory(String name, boolean perishable) {
        PricingPolicy policy = new NoDiscountPolicy();
        Category category = new Category(name.toLowerCase(), policy, perishable);
        addCategory(category);
    }

    public void setCategoryPolicy(String categoryName, PricingPolicy policy) throws CategoryNotFoundException {
        Category category = getCategory(categoryName);
        category.setPricingPolicy(policy);
    }

    public Category getCategory(String name) throws CategoryNotFoundException {
        Category category = categories.get(name.toLowerCase());
        if (category == null) {
            throw new CategoryNotFoundException(name);
        }
        return category;
    }

    // Observer management
    public void addStockObserver(StockObserver observer) {
        stockObservers.add(observer);
    }

    public void addErrorObserver(ErrorObserver observer) {
        errorObservers.add(observer);
    }

    public void setThreshold(String itemName, int threshold) throws ItemNotFoundException{
        Item item = getItem(itemName);
        thresholds.put(item.getName(), threshold);
    }

    // Decrement stock; notify error observers if stock goes negative, notifies stock observers if stock goes below threshold
    public void decrement(String itemName, int qty) throws ItemNotFoundException {
        Item item = getItem(itemName);
        int current = getStock(itemName);
        if (current - qty < 0) {
            for (ErrorObserver observer : errorObservers) {
                observer.onError(new NegativeStockError(itemName, qty, current));
            }
        }
        stockLevels.put(item.getName(), Math.max(0, current - qty));
        checkAndNotify(item);
    }

    public void decrement(Cart cart) throws ItemNotFoundException {
        for (CartEntry entry : cart.getEntries()) {
            decrement(entry.getItem().getName(), entry.getQuantity());
        }
    }

    public void restock(String itemName, int qty) throws ItemNotFoundException {
        Item item = getItem(itemName);
        if (item == null){
            throw new ItemNotFoundException(itemName);
        }
        int current = getStock(itemName);
        stockLevels.put(item.getName(), current + qty);
    }

    private void checkAndNotify(Item item) {
        if (!item.getCategory().isPerishable()) return;
        int stock = stockLevels.getOrDefault(item.getName(), 0);
        int threshold = thresholds.getOrDefault(item.getName(), 0);
        if (stock <= threshold) {
            for (StockObserver observer : stockObservers) {
                observer.onLowStock(item, stock, threshold);
            }
        }
    }

    // Returns cart entries that cannot be fulfilled due to insufficient stock
    public List<CartEntry> checkCart(Cart cart) {
        List<CartEntry> missing = new ArrayList<>();
        for (CartEntry entry : cart.getEntries()) {
            int available = stockLevels.getOrDefault(entry.getItem().getName(), 0);
            if (available < entry.getQuantity()) {
                missing.add(entry);
            }
        }
        return missing;
    }

    public void notifyErrorObservers(ManagerError e) {
        for (ErrorObserver observer : errorObservers) {
            observer.onError(e);
        }
    }

    public Map<String, Item> getCatalogue() {
        return catalogue;
    }
}
