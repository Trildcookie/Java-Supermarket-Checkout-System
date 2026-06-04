package inventory;

import core.UserRegistery;
import domain.Manager;
import exceptions.ManagerError;

public class ManagerErrorHandler implements ErrorObserver {
    private UserRegistery userRegistry;

    public ManagerErrorHandler(UserRegistery userRegistry) {
        this.userRegistry = userRegistry;
    }

    @Override
    public void onError(ManagerError error) {
        for (Object user : userRegistry.getAllManagers()) {
            Manager manager = (Manager) user;
            manager.addError(error);
        }
    }
}
