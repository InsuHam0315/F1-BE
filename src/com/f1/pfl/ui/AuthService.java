package com.f1.pfl.ui;

public interface AuthService {
    boolean register(String nickname, String password);
    boolean login(String nickname, String password);
}
