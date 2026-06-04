package core;

import java.util.Map;
import core.*;
import strategies.*;
import domain.*;
import exceptions.*;
import inventory.*;
import payement.*;
import java.util.List;

public class SupermarketSystem {
    private CashRegister cashRegister;
    private UserRegistery userRegistery;
    private InventoryManager inventoryManager;
    private POSDevice posDevice;
    private TAS tas;

    private DeliveryFee deliveryFee;
    private List<DiscountPlan> plans = List.of(new NormalPlan(), new PrimePlan(), new PlatinumPlan());

    public SupermarketSystem(CashRegister cashRegister, UserRegistery userRegistery, InventoryManager inventoryManager, POSDevice posDevice, TAS tas, DeliveryFee deliveryFee) {
        this.cashRegister = cashRegister;
        this.userRegistery = userRegistery;
        this.inventoryManager = inventoryManager;
        this.posDevice = posDevice;
        this.tas = tas;
        this.deliveryFee = deliveryFee;
    }

    public SupermarketSystem(){
        // User Registery with a default manager account
        userRegistery = new UserRegistery();

        // Inventory Manager with two observers and three categories
        inventoryManager = new InventoryManager();

        ManagerAlertHandler managerAlertHandler = new ManagerAlertHandler(userRegistery);
        inventoryManager.addStockObserver(managerAlertHandler);
        ManagerErrorHandler managerErrorHandler = new ManagerErrorHandler(userRegistery);
        inventoryManager.addErrorObserver(managerErrorHandler);

        // Standard delivery fee
        deliveryFee = new strategies.StandardDeliveryFee();

        // POS Device
        posDevice = new payement.POSDevice(tas);

        // Cash register
        cashRegister = new CashRegister(posDevice, inventoryManager, deliveryFee);
    }


    // Commands

    public User login(String username, String passwordHash) throws exceptions.UserNotFoundException, exceptions.IncorrectPasswordException {
        return userRegistery.login(username, passwordHash);
    }

    public void setup(){
        // User Registery with a default manager account
        userRegistery = new UserRegistery();
        String passwordHash = Integer.toString("123456789".hashCode());

        try {
            userRegistery.registerManager("John", "CEO", "ceo", passwordHash);
        } catch (exceptions.UsernameTakenException e) {
            System.out.println(e.getMessage());
        }

        // Inventory Manager with two observers and three categories
        inventoryManager = new InventoryManager();
        inventoryManager.addCategory("fruit", true);
        inventoryManager.addCategory("vegetable", true);
        inventoryManager.addCategory("dairy", false);
        inventoryManager.addCategory("meat", true);

        ManagerAlertHandler managerAlertHandler = new ManagerAlertHandler(userRegistery);
        inventoryManager.addStockObserver(managerAlertHandler);
        ManagerErrorHandler managerErrorHandler = new ManagerErrorHandler(userRegistery);
        inventoryManager.addErrorObserver(managerErrorHandler);

        // Standard delivery fee
        deliveryFee = new strategies.StandardDeliveryFee();

        // TAS setup with a few dummy cards for demonstration
        tas = new payement.TASimpl();
        BankCard card0 = tas.createAccount(1000, "1234");
        BankCard card1 = tas.createAccount(500, "5678");
        BankCard card2 = tas.createAccount(200, "9012");

        // POS Device
        posDevice = new payement.POSDevice(tas);

        // Cash register
        cashRegister = new CashRegister(posDevice, inventoryManager, deliveryFee);

    }

    public TAS getTAS() {
        return tas;
    }

    public InventoryManager getInventoryManager() {
        return inventoryManager;
    }

    public UserRegistery getUserRegistery() {
        return userRegistery;
    }

    public CashRegister getCashRegister() {
        return cashRegister;
    }

    public POSDevice getPosDevice() {
        return posDevice;
    }

    public DeliveryFee getDeliveryFee() {
        return deliveryFee;
    }

    // Manager commands

    public void registerCashier(String firstName, String surName, String username, String hashPassword) throws exceptions.UsernameTakenException {
        userRegistery.registerCashier(firstName, surName, username, hashPassword);
    }

    public void registerCustomer(String firstName, String surName, String address, String username, String hashPassword) throws exceptions.UsernameTakenException {
        userRegistery.registerCustomer(firstName, surName, address, username, hashPassword);
    }

    public void registerCustomer(String firstName, String surName, String username, String hashPassword) throws exceptions.UsernameTakenException {
        userRegistery.registerCustomer(firstName, surName, username, hashPassword);
    }

    public void registerManager(String firstName, String surName, String username, String hashPassword) throws exceptions.UsernameTakenException {
        userRegistery.registerManager(firstName, surName, username, hashPassword);
    }

    public void addItem(String itemName, String categoryName, int price, int weight, int initialStock) throws exceptions.CategoryNotFoundException {
        inventoryManager.addItem(itemName, categoryName, price, weight, initialStock);
    }

    public void restock(String itemName, int qty) throws exceptions.ItemNotFoundException {
        inventoryManager.restock(itemName, qty);
    }

    public void addCategory(String categoryName, boolean perisheable) {
        inventoryManager.addCategory(categoryName, perisheable);
    }

    public void setCategoryDiscount(String categoryName, double policy) throws exceptions.CategoryNotFoundException {
        PricingPolicy discount = new PercentDiscountPolicy(policy);
        inventoryManager.setCategoryPolicy(categoryName, discount);
    }

    public void setThreshold(String itemName, int threshold) throws ItemNotFoundException{
        inventoryManager.setThreshold(itemName, threshold);
    }

    public Map<String, Integer> getStockLevels() {
        return inventoryManager.getStockLevels();
    }

    public Map<String, Item> getCatalogue() {
        return inventoryManager.getCatalogue();
    }

    public Map<String, Category> getCategories() {
        return inventoryManager.getCategories();
    }

    public Map<String, Integer> getThresholds() {
        return inventoryManager.getThresholds();
    }

    public List<LowStockAlert> getAlerts(Manager manager){
        return manager.getLowStockAlerts();
    }

    public List<ManagerError> getErrors(Manager manager) {
        return manager.getErrors();
    }

    public double showRevenue() {
        return tas.getShopBalance();
    }

    public Map<String, User> getUsers(){
        return userRegistery.getUsers();
    }



    // Cashier commands

    public void startCheckout(String customerUsername) throws UserNotFoundException {
        Customer customer = (Customer) userRegistery.getUser(customerUsername);
        cashRegister.open(customer);
    }

    public void endCheckout() {
        cashRegister.close();
    }

    public void scanItem(String itemName, int quantity) throws exceptions.ItemNotFoundException, CheckoutNotStarted {
        cashRegister.scanItem(itemName, quantity);
    }

    public void removeItem(String itemId) throws exceptions.ItemNotFoundException, CheckoutNotStarted {
        cashRegister.removeItem(itemId);
    }

    public Cart getCart() {
        return cashRegister.getCart();
    }

    public double computeBill() throws exceptions.ExceededWeightLimitException, CheckoutNotStarted {
        return cashRegister.computeBill();
    }

    public PayementResult pay(String cardNumber, String cardPin) throws ExceededWeightLimitException, UnavailableItemInStockException, CheckoutNotStarted {
        return cashRegister.processPayment(cardNumber, cardPin);
    }
    

    // Customer commands

    public PayementResult subscribeToPlan(Customer customer, String plan_name, String cardNumber, String cardPin){
        
        DiscountPlan plan_to_pay = new NormalPlan();
        for (DiscountPlan plan : plans) {
            if (plan.getLabel().equals(plan_name)) {
                plan_to_pay = plan;
                break;
            }
        }

        double price = plan_to_pay.getAnnualFee();
        return posDevice.processPayment(cardNumber, cardPin, price);
    }

    public void requestDelivery(Customer customer) {
        customer.setRequestDelivery(true);
    }
}
