package domain;
import utils.IdGenerator;

public abstract class User {
    private int id;
    private String username;
    private String firstName;
    private String surName;
    private String passwordHash;

    // Constructor
    public User(String firstName, String surName, String username, String passwordHash) {
        this.firstName = firstName;
        this.surName = surName;
        this.username = username;
        this.passwordHash = passwordHash;
        this.id = IdGenerator.generateId();
    }

    // Getters and setters
    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getSurName() {
        return surName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setSurName(String surName) {
        this.surName = surName;
    }

    @Override
    public String toString() {
        return firstName + " " + surName;
    }
}
