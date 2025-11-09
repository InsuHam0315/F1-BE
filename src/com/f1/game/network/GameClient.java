package com.f1.game.network;

import com.esotericsoftware.kryonet.*;
import java.io.IOException;

public class GameClient {
    private Client client;

    public void start(String nickname) {
        client = new Client();
        client.getKryo().register(Packet.class);

        client.addListener(new Listener() {
            @Override
            public void connected(Connection connection) {
                System.out.println("✅ 서버에 연결 성공!");
            }

            @Override
            public void disconnected(Connection connection) {
                System.out.println("🔴 서버 연결 종료됨");
            }

            @Override
            public void received(Connection connection, Object object) {
                if (object instanceof Packet packet) {
                    System.out.printf("📨 [%s] 위치(%.1f, %.1f), 속도 %.1f\n",
                            packet.nickname, packet.x, packet.y, packet.speed);
                }
            }
        });

        // ⚙️ KryoNet은 반드시 start() 먼저
        client.start();

        // 🧵 connect()를 별도 스레드로 실행해야 함
        new Thread(() -> {
            try {
                client.connect(10000, "localhost", 54555, 54777); // 타임아웃 10초
                System.out.println("🚀 서버 접속 중...");

                // 접속 성공 시 Packet 전송 테스트
                Packet packet = new Packet();
                packet.nickname = nickname;
                packet.x = (float) Math.random() * 100;
                packet.y = (float) Math.random() * 100;
                packet.speed = (float) Math.random() * 200;
                packet.durability = 100;
                packet.lap = 1;
                packet.tyreType = "Soft";
                packet.inPit = false;

                client.sendTCP(packet);
                System.out.println("📤 초기 패킷 전송 완료!");

            } catch (IOException e) {
                System.err.println("❌ 서버 연결 실패: " + e.getMessage());
            }
        }).start();
    }

    public static void main(String[] args) {
        String nickname = args.length > 0 ? args[0] : "Guest";
        new GameClient().start(nickname);
    }
}
