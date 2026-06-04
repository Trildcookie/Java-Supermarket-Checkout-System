package exceptions;

public abstract class ManagerError {
    private String message;

    public ManagerError(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
