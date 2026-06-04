package domain;

import exceptions.ManagerError;
import inventory.LowStockAlert;
import java.util.ArrayList;
import java.util.List;

public class Manager extends User {
    private List<LowStockAlert> lowStockAlerts;
    private List<ManagerError> errors;

    public Manager(String firstName, String surName, String username, String passwordHash) {
        super(firstName, surName, username, passwordHash);
        this.lowStockAlerts = new ArrayList<>();
        this.errors = new ArrayList<>();
    }

    public void addLowStockAlert(LowStockAlert alert) {
        this.lowStockAlerts.add(alert);
    }

    public void clearLowStockAlerts() {
        this.lowStockAlerts.clear();
    }

    public List<LowStockAlert> getLowStockAlerts() {
        return lowStockAlerts;
    }

    public void addError(ManagerError error) {
        this.errors.add(error);
    }

    public void clearErrors() {
        this.errors.clear();
    }

    public List<ManagerError> getErrors() {
        return errors;
    }
}
