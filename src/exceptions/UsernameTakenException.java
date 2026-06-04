package exceptions;

public class UsernameTakenException extends Exception {
    private String username;

    public UsernameTakenException(String username) {
        super("Username already taken: " + username);
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}
