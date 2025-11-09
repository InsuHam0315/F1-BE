package com.f1.game.db.model;

public class User {
    private int id;
    private String nickname;
    private String password;

    public User(int id, String nickname, String password) {
        this.id = id;
        this.nickname = nickname;
        this.password = password;
    }

    public User(String nickname, String password) {
        this.nickname = nickname;
        this.password = password;
    }

    public int getId() { return id; }
    public String getNickname() { return nickname; }
    public String getPassword() { return password; }

    @Override
    public String toString() {
        return "User{id=%d, nickname='%s'}".formatted(id, nickname);
    }
}
