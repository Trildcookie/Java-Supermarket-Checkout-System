package exceptions;

public class GhostItemError extends ManagerError {
    public GhostItemError(String message) {
        super("Ghost item error: " + message);
    }

}
