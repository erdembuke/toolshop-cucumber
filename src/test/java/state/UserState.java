package state;

import api.models.User;

/**
 * The customer the current scenario works with
 * PicoContainer creates one instance per scenario,
 * and gives the same one to every step class that asks for it
 */
public class UserState {

    private User currentUser;

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User getCurrentUser() {
        if (currentUser == null) {
            throw new IllegalStateException("No customer in this scenario yet. " +
                    "Add 'Given a registered customer' first.");
        }
        return currentUser;
    }

}
