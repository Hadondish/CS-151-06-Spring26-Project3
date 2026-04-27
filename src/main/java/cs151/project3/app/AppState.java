package cs151.project3.app;

import cs151.project3.manager.model.User;

// AppState is a Singleton that stores global app data
// (right now: the currently logged-in user)
public class AppState {

    // Static instance → only ONE AppState exists in the whole app
    private static AppState instance;

    // Stores the currently logged-in user
    private User currentUser;

    // Private constructor prevents other classes from creating new instances
    // Forces everyone to use getInstance()
    private AppState() {}

    // Global access point to the single AppState instance
    public static AppState getInstance() {

        // If instance doesn't exist yet, create it
        if (instance == null) {
            instance = new AppState();
        }

        // Always return the SAME instance
        return instance;
    }

    // Returns the current logged-in user
    public User getCurrentUser() {
        return currentUser;
    }

    // Sets the current user (after login)
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    // Checks whether a user is currently logged in
    public boolean isLoggedIn() {
        return currentUser != null;
    }
}