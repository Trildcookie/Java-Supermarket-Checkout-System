package core;
import domain.User;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import domain.Cashier;
import domain.Customer;
import domain.Manager;
import exceptions.UserNotFoundException;
import exceptions.UsernameTakenException;
import exceptions.IncorrectPasswordException;

public class UserRegistery {
    private Map<String, User> users;

    // Constructor
    public UserRegistery() {
        this.users = new HashMap<>();
    }   

    public UserRegistery(Map<String, User> users) {
        this.users = users;
    }

    // Register
    public void addUser(User user) {
        this.users.put(user.getUsername(), user);
    }

    private void checkDuplicateUsername(String username) throws UsernameTakenException {
        if (this.users.containsKey(username)) {
            throw new UsernameTakenException(username);
        }
    }

    public void registerCashier(String firstName, String surName, String username, String hashPassword) throws UsernameTakenException {
        checkDuplicateUsername(username);
        User cashier = new Cashier(firstName, surName, username, hashPassword);
        addUser(cashier);
    }

    public void registerCustomer(String firstName, String surName, String address, String username, String hashPassword) throws UsernameTakenException {
        checkDuplicateUsername(username);
        User customer = new Customer(firstName, surName, address, username, hashPassword);
        addUser(customer);
    }

    public void registerCustomer(String firstName, String surName, String username, String hashPassword) throws UsernameTakenException {
        checkDuplicateUsername(username);
        User customer = new Customer(firstName, surName, username, hashPassword);
        addUser(customer);
    }

    public void registerManager(String firstName, String surName, String username, String hashPassword) throws UsernameTakenException {
        checkDuplicateUsername(username);
        User manager = new Manager(firstName, surName, username, hashPassword);
        addUser(manager);
    }


    public User getUser(String username) throws UserNotFoundException {
        User user = this.users.get(username);
        if (user == null) {
            throw new UserNotFoundException(username);
        }
        return user;
    }

    public User login(String username, String passwordHash) throws UserNotFoundException, IncorrectPasswordException {
        User user = this.users.get(username);
        if (user != null && user.getPasswordHash().equals(passwordHash)) {
            return user;
        }
        if (user == null) {
            throw new UserNotFoundException(username);
        } else {
            throw new IncorrectPasswordException();
        }
    }

    public Map<String, User> getUsers() {
        return users;
    }

    public ArrayList<User> getAllManagers() {
        ArrayList<User> managers = new ArrayList<>();
        for (User user : users.values()) {
            if (user instanceof Manager) {
                managers.add(user);
            }
        }
        return managers;
    }
}
