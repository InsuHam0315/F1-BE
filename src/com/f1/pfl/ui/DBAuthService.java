// DB 연동 (=UserService 사용)
package com.f1.pfl.ui;

import com.f1.game.db.service.UserService;
import com.f1.game.db.model.User;

/**
 * 실제 SQLite DB 기반 로그인/회원가입 서비스
 * 기존 DummyAuthService를 대체함
 */
public class DBAuthService implements AuthService {
    private final UserService userService = new UserService();

    @Override
    public boolean register(String nickname, String password) {
        return userService.register(nickname, password);
    }

    @Override
    public boolean login(String nickname, String password) {
        User user = userService.login(nickname, password);
        if (user != null) {
            UserSession.get().login(user.getNickname());
            return true;
        }
        return false;
    }
}
