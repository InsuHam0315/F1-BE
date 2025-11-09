package com.f1.game.network;

import com.esotericsoftware.kryonet.*;
import com.f1.game.db.DatabaseManager;
import java.io.IOException;

public class GameServer {
    private Server server;

    public void start() {
        // ✅ 서버 객체 생성
        server = new Server();
        server.getKryo().register(Packet.class);

        // ✅ DB 초기화
        DatabaseManager.initialize();

        // ✅ 리스너 등록
        server.addListener(new Listener() {
            @Override
            public void connected(Connection connection) {
                System.out.println("🟢 클라이언트 접속: " + connection.getID());
            }

            @Override
            public void disconnected(Connection connection) {
                System.out.println("🔴 연결 종료: " + connection.getID());
            }

            @Override
            public void received(Connection connection, Object object) {
                if (object instanceof Packet packet) {
                    // 수신된 데이터 로그 출력
                    System.out.printf("📦 [%s] X=%.1f Y=%.1f | Speed=%.1f | Tyre=%s | Dur=%d%% | Lap=%d | Pit=%b\n",
                            packet.nickname, packet.x, packet.y, packet.speed,
                            packet.tyreType, packet.durability, packet.lap, packet.inPit);

                    // 💾 DB에 임시 경기 결과 저장
                    // (현재는 테스트용 랜덤 lap time / 추후 실제 게임 데이터로 교체)
                    int simulatedLapTime = (int) (Math.random() * 80000 + 60000); // 60~140초
                    DatabaseManager.saveRecord(packet.nickname, "Monza", simulatedLapTime);

                    // 다른 클라이언트에게 브로드캐스트
                    server.sendToAllExceptUDP(connection.getID(), packet);
                }
            }
        });

        // ✅ 서버 실행
        try {
            server.bind(54555, 54777);
            server.start();
            System.out.println("🚀 서버 시작 완료 (포트 54555 / 54777)");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ✅ 메인 엔트리
    public static void main(String[] args) {
        new GameServer().start();
        // ✅ 테스트용 랭킹 출력 (서버 시작 후 2초 뒤 실행)
        new java.util.Timer().schedule(new java.util.TimerTask() {
            @Override
            public void run() {
                DatabaseManager.printTop5("Monza");
            }
        }, 2000);
    }
}
