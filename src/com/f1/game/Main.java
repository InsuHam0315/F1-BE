package com.f1.game;

import com.f1.game.db.DatabaseManager;
import com.f1.game.db.model.User;
import com.f1.game.db.service.UserService;

public class Main {
    public static void main(String[] args) {
        // DB 초기화
        DatabaseManager.initialize();

        // UserService 인스턴스 생성
        UserService service = new UserService();

        // ✅ 회원가입 테스트
        service.register("insu", "1234");
        service.register("guest", "1111");
        service.register("insu", "2222"); // 중복 테스트

        // ✅ 로그인 테스트
        User u1 = service.login("insu", "1234"); // 성공
        User u2 = service.login("insu", "0000"); // 실패

        if (u1 != null) {
            System.out.println("로그인한 유저 ID: " + u1.getId());
        }

        // ✅ 전체 회원 조회
        System.out.println("\n📋 전체 회원 목록:");

        com.f1.game.db.dao.UserDao dao = new com.f1.game.db.dao.UserDao();
        for (User u : dao.getAllUsers()) {
            System.out.println(" - " + u);
        }


        // DB 종료
        DatabaseManager.close();
    }
}
