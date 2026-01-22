package edu.virginia.sde.reviews;


public class ManageUser {

    private static ManageUser instance;

    private User currentLoggedInUser;

    private ManageUser() {
    }

    public static ManageUser getInstance() {
        if (instance == null) {
            instance = new ManageUser();
        }
        return instance;
    }

    public User getLoggedInUser() {

        return currentLoggedInUser;
    }

    public void setLoggedInUser(User user) {

        currentLoggedInUser = user;
    }
}
