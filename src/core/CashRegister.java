package core;

import domain.Cart;
import domain.CartEntry;
import domain.Customer;
import payement.POSDevice;
import strategies.DeliveryFee;
import strategies.DiscountPlan;
import inventory.InventoryManager;
import exceptions.GhostItemError;
import exceptions.ItemNotFoundException;
import exceptions.PayementResult;
import exceptions.CheckoutNotStarted;
import exceptions.ExceededWeightLimitException;
import exceptions.UnavailableItemInStockException;
import java.util.List;
import domain.Item;

public class CashRegister {
    private Cart cart;
    private InventoryManager inventoryManager;
    private POSDevice posDevice;
    private Customer customer;
    private DeliveryFee deliveryFee;

    public CashRegister(Cart cart, POSDevice posDevice, InventoryManager inventoryManager, Customer customer, DeliveryFee deliveryFee) {
        this.cart = cart;
        this.posDevice = posDevice;
        this.inventoryManager = inventoryManager;
        this.customer = customer;
        this.deliveryFee = deliveryFee;
    }

    public CashRegister(POSDevice posDevice, InventoryManager inventoryManager, DeliveryFee deliveryFee) {
        this.cart = null;
        this.posDevice = posDevice;
        this.inventoryManager = inventoryManager;
        this.customer = null;
        this.deliveryFee = deliveryFee;
    }

    // Getters and setters
    public void setCart(Cart cart) {
        this.cart = cart;
    }

    public Cart getCart() {
        return cart;
    }

    public void clearCart() {
        this.cart = null;
    }

    public void createCart() {
        this.cart = new Cart();
    }

    public void setPosDevice(POSDevice posDevice) {
        this.posDevice = posDevice;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public void setDeliveryFee(DeliveryFee deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    // Methods

    public void open(Customer customer) {
        this.customer = customer;
        createCart();
    }

    public void close() {
        this.customer = null;
        clearCart();
    }

    public void scanItem(String itemName, int quantity) throws ItemNotFoundException, CheckoutNotStarted {
        if (cart != null) {
            Item item = inventoryManager.getItem(itemName);
            cart.addEntry(item, quantity);
        } else {
            throw new CheckoutNotStarted("Start a checkout.");
        }
    }

    public void removeItem(String itemName) throws ItemNotFoundException, CheckoutNotStarted {
        if (cart != null) {
            Item item = inventoryManager.getItem(itemName);
            cart.removeEntry(item);
        } else {
            throw new CheckoutNotStarted("Start a checkout.");
        }
    }

    public double computeBill() throws ExceededWeightLimitException, CheckoutNotStarted{
        double price = 0.0;
        if(cart == null){
            throw new CheckoutNotStarted("Start a checkout.");
        }

        for(CartEntry entry : cart.getEntries()) {
            price += entry.getPrice();
        }

        // Customer discount
        DiscountPlan discountPlan = customer.getDiscountPlan();
        if (discountPlan != null) {
            price = discountPlan.applyDiscount(price);
        }

        // Delivery fee
        if(customer.isRequestDelivery()) {
            double fee = deliveryFee.calculateDeliveryFee(cart.getTotalWeight(), customer.getDistance());
            fee = discountPlan.applyDeliveryDiscount(fee);
            price += fee;
        }

        return price;
    }

    public PayementResult processPayment(String cardNumber, String pin) throws ExceededWeightLimitException, UnavailableItemInStockException, CheckoutNotStarted {
        double amount = computeBill();
        List<CartEntry> missingEntries = inventoryManager.checkCart(cart);
        if (!missingEntries.isEmpty()) {
            throw new UnavailableItemInStockException(missingEntries);
        }
        PayementResult res = posDevice.processPayment(cardNumber, pin, amount, cart);
        if (res == PayementResult.SUCCESS) {
            try {
                inventoryManager.decrement(cart);
            } catch (ItemNotFoundException e) {
                inventoryManager.notifyErrorObservers(new GhostItemError("Item not found in inventory after successful payment"));
            }
            if (customer.isRequestDelivery()) {
                triggerDelivery();
            }
            close();
        }
        return res;
    }

    private void triggerDelivery() {
        customer.setRequestDelivery(false);
    }
}
