package com.f1.game.db;

import java.sql.*;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:test.db";
    private static Connection conn;

    // ✅ 단일 커넥션 + PRAGMA 설정
    public static synchronized Connection getConnection() throws SQLException {
        if (conn == null || conn.isClosed()) {
            conn = DriverManager.getConnection(DB_URL);
            // PRAGMA 적용 (잠금 완화 + 무결성)
            try (Statement st = conn.createStatement()) {
                st.execute("PRAGMA journal_mode=WAL;");     // 동시 읽기/쓰기 개선
                st.execute("PRAGMA busy_timeout=5000;");     // 최대 5초 대기
                st.execute("PRAGMA synchronous=NORMAL;");    // 속도/안정 타협
                st.execute("PRAGMA foreign_keys=ON;");       // FK 강제
            }
            System.out.println("✅ DB 연결 완료 (WAL + busy_timeout=5000ms)");
        }
        return conn;
    }

    // ✅ 초기화 (커넥션은 닫지 않음: 서버 수명과 함께 유지)
    public static void initialize() {
        String[] tables = {
                """
            CREATE TABLE IF NOT EXISTS user (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nickname TEXT NOT NULL UNIQUE,
                password TEXT NOT NULL
            );
            """,
                """
            CREATE TABLE IF NOT EXISTS record (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER,
                track TEXT,
                best_lap_ms INTEGER,
                FOREIGN KEY(user_id) REFERENCES user(id)
            );
            """
        };
        try {
            Connection c = getConnection();
            try (Statement stmt = c.createStatement()) {
                for (String sql : tables) stmt.execute(sql);
            }
            System.out.println("✅ 테이블 초기화 완료");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ✅ 경기 결과 저장 (직렬화 + 단일 커넥션 사용)
    public static synchronized void saveRecord(String nickname, String track, int bestLapMs) {
        String sqlFindUser   = "SELECT id FROM user WHERE nickname = ?";
        String sqlInsertUser = "INSERT INTO user (nickname, password) VALUES (?, 'default')";
        String sqlInsertRec  = "INSERT INTO record (user_id, track, best_lap_ms) VALUES (?, ?, ?)";
        try {
            Connection c = getConnection();
            c.setAutoCommit(false); // 트랜잭션으로 락 유지 시간 최소화

            int userId = -1;
            try (PreparedStatement ps = c.prepareStatement(sqlFindUser)) {
                ps.setString(1, nickname);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) userId = rs.getInt("id");
                }
            }
            if (userId == -1) {
                try (PreparedStatement ps = c.prepareStatement(sqlInsertUser, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, nickname);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) userId = rs.getInt(1);
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement(sqlInsertRec)) {
                ps.setInt(1, userId);
                ps.setString(2, track);
                ps.setInt(3, bestLapMs);
                ps.executeUpdate();
            }

            c.commit();
            System.out.printf("💾 [DB 저장] %s | %s | %dms%n", nickname, track, bestLapMs);

        } catch (SQLException e) {
            // Busy면 짧게 한 번 재시도 (선택)
            if (e.getMessage() != null && e.getMessage().contains("database is locked")) {
                try {
                    Thread.sleep(100); // 0.1초 대기 후
                    // 재귀 한 번만 재시도(무한루프 방지)
                    retryOnce(nickname, track, bestLapMs);
                    return;
                } catch (InterruptedException ignored) {}
            }
            e.printStackTrace();
            try { if (conn != null && !conn.isClosed()) conn.rollback(); } catch (Exception ignore) {}
        }
    }

    private static void retryOnce(String nickname, String track, int bestLapMs) {
        try {
            Connection c = getConnection();
            c.setAutoCommit(false);
            // 동일 로직 단순화: INSERT만 재시도 (유저는 있다고 가정)
            int userId = -1;
            try (PreparedStatement ps = c.prepareStatement("SELECT id FROM user WHERE nickname = ?")) {
                ps.setString(1, nickname);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) userId = rs.getInt("id");
                }
            }
            if (userId == -1) { // 여전히 없다면 생성
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO user (nickname, password) VALUES (?, 'default')", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, nickname);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) userId = rs.getInt(1);
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO record (user_id, track, best_lap_ms) VALUES (?, ?, ?)")) {
                ps.setInt(1, userId);
                ps.setString(2, track);
                ps.setInt(3, bestLapMs);
                ps.executeUpdate();
            }
            c.commit();
            System.out.printf("💾 [DB 재시도 저장] %s | %s | %dms%n", nickname, track, bestLapMs);
        } catch (SQLException ex) {
            ex.printStackTrace();
            try { if (conn != null && !conn.isClosed()) conn.rollback(); } catch (Exception ignore) {}
        }
    }

    // ✅ 랭킹 TOP5 조회 (트랙별)
    public static void printTop5(String track) {
        String sql = """
        SELECT u.nickname, r.best_lap_ms
        FROM record r
        JOIN user u ON r.user_id = u.id
        WHERE r.track = ?
        ORDER BY r.best_lap_ms ASC
        LIMIT 5;
    """;

        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, track);
            ResultSet rs = ps.executeQuery();

            System.out.println("🏁 [ " + track + " Top 5 Records ]");
            System.out.println("-------------------------------------");

            int rank = 1;
            while (rs.next()) {
                String nickname = rs.getString("nickname");
                int ms = rs.getInt("best_lap_ms");
                String formattedTime = formatTime(ms); // 👈 변환 함수 호출
                System.out.printf("%d위 | %-10s | %s\n", rank++, nickname, formattedTime);
            }

            System.out.println("-------------------------------------");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ✅ 밀리초 → 시:분:초 포맷 변환 함수
    private static String formatTime(int milliseconds) {
        int totalSeconds = milliseconds / 1000;
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;
        int ms = milliseconds % 1000;

        if (hours > 0)
            return String.format("%02d:%02d:%02d.%03d", hours, minutes, seconds, ms);
        else
            return String.format("%02d:%02d.%03d", minutes, seconds, ms);
    }


    // ✅ 종료 (서버 종료 시 호출 권장)
    public static synchronized void close() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
                System.out.println("🧩 DB 연결 종료");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
