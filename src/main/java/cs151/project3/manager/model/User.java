package cs151.project3.manager.model;




public class User {

    // Username of the account
    private String username;

    // Password of the account
    private String password;

    // Constructor to create a new user
    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Getter for username
    public String getUsername() {
        return username;
    }

    // Getter for password
    public String getPassword() {
        return password;
    }
}