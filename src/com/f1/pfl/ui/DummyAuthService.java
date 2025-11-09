package com.f1.pfl.ui;

public class DummyAuthService {
    public boolean register(String nickname, String password) {
        System.out.println("✅ [Dummy] 회원가입 시도: " + nickname);
        return true;
    }

    public boolean login(String nickname, String password) {
        System.out.println("✅ [Dummy] 로그인 시도: " + nickname);
        return true;
    }
}
