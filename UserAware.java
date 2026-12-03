package ui;

import model.User;

/** A screen that needs to know which user is logged in (small, focused interface: ISP). */
public interface UserAware {
    void setCurrentUser(User user);
}
