package com.f1.game.db.service;

import com.f1.game.db.dao.UserDao;
import com.f1.game.db.model.User;

public class UserService {
    private final UserDao userDao = new UserDao();

    // ✅ 회원가입
    public boolean register(String nickname, String password) {
        if (nickname == null || nickname.isEmpty() || password == null || password.isEmpty()) {
            System.out.println("❌ 닉네임과 비밀번호를 모두 입력해야 합니다.");
            return false;
        }
        boolean success = userDao.insertUser(new User(nickname, password));
        System.out.println(success ? "✅ 회원가입 성공" : "❌ 회원가입 실패");
        return success;
    }

    // ✅ 로그인
    public User login(String nickname, String password) {
        if (nickname == null || password == null) {
            System.out.println("❌ 로그인 정보가 부족합니다.");
            return null;
        }
        User user = userDao.findByNicknameAndPassword(nickname, password);
        if (user != null) {
            System.out.println("✅ 로그인 성공: " + user.getNickname() + " (id=" + user.getId() + ")");
        } else {
            System.out.println("❌ 로그인 실패: " + nickname);
        }
        return user;
    }

    // ✅ ID 조회
    public int getUserId(String nickname) {
        return userDao.getUserIdByNickname(nickname);
    }
}
