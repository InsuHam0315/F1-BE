package com.f1.pfl.ui;

public class UserSession {
    private static final UserSession INSTANCE = new UserSession();
    private boolean loggedIn = false;
    private String nickname = null;

    private UserSession() {}

    public static UserSession get() { return INSTANCE; }

    public boolean isLoggedIn() { return loggedIn; }
    public String getNickname() { return nickname; }

    public void login(String nickname) {
        this.loggedIn = true;
        this.nickname = nickname;
    }

    public void logout() {
        this.loggedIn = false;
        this.nickname = null;
    }
}
