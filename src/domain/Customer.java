package domain;
import strategies.NormalPlan;
import strategies.DiscountPlan;

public class Customer extends User {
    private String address;
    private double distance; // Placeholder for distance calculation
    private DiscountPlan discountPlan;
    private boolean requestDelivery;

    // Constructor
    public Customer(String firstName, String surName, String address, String username, String passwordHash) {
        super(firstName, surName, username, passwordHash);
        this.address = address;
        this.discountPlan = new NormalPlan();
        requestDelivery = false;
        distance = Math.random() * 20;
    }

    public Customer(String firstName, String surName, String username, String passwordHash) {
        super(firstName, surName, username, passwordHash);
        this.address = "";
        this.discountPlan = new NormalPlan();
        requestDelivery = false;
        distance = Math.random() * 20;
    }
    
    // Getters and setters
    public void setAddress(String address) {
        this.address = address;
    }

    public String getAddress() {
        return address;
    }

    public DiscountPlan getDiscountPlan() {
        return discountPlan;
    }

    public void setDiscountPlan(DiscountPlan discountPlan) {
        this.discountPlan = discountPlan;
    }

    public boolean isRequestDelivery() {
        return requestDelivery;
    }

    public void setRequestDelivery(boolean requestDelivery) {
        this.requestDelivery = requestDelivery;
    }

    public double getDistance(){
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }
}
