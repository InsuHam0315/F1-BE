package Com.f1.game;

import java.sql.*;

public class Db {
    private static final String DB_URL = "jdbc:sqlite:test.db";
    private static Connection conn = null;

    // ✅ DB 연결
    public static Connection connect() {
        try {
            if (conn == null || conn.isClosed()) {
                Class.forName("org.sqlite.JDBC");
                conn = DriverManager.getConnection(DB_URL);
                System.out.println("✅ DB 연결 성공!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return conn;
    }

    // ✅ 테이블 초기화
    public static void initialize() {
        String createUserTable = """
            CREATE TABLE IF NOT EXISTS user (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nickname TEXT NOT NULL UNIQUE,
                password TEXT NOT NULL
            );
        """;

        String createRecordTable = """
            CREATE TABLE IF NOT EXISTS record (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER,
                track TEXT,
                best_lap_ms INTEGER,
                FOREIGN KEY(user_id) REFERENCES user(id)
            );
        """;

        String createPitEventTable = """
            CREATE TABLE IF NOT EXISTS pit_event (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER,
                lap INTEGER,
                tyre_from TEXT,
                tyre_to TEXT,
                total_ms INTEGER,
                FOREIGN KEY(user_id) REFERENCES user(id)
            );
        """;

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createUserTable);
            stmt.execute(createRecordTable);
            stmt.execute(createPitEventTable);
            System.out.println("✅ 테이블 초기화 완료!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ✅ 연결 종료
    public static void close() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
                System.out.println("🧩 DB 연결 종료됨");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
