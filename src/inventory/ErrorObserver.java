package inventory;

import exceptions.ManagerError;

public interface ErrorObserver {
    void onError(ManagerError error);
}
