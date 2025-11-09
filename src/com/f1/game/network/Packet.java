package com.f1.game.network;

public class Packet {
    // 기본 정보
    public String nickname;

    // 물리 상태
    public float x, y;
    public float rotation;
    public float speed;

    // 게임 상태
    public int lap;           // 현재 랩
    public int durability;    // 차량 내구도 (0~100)
    public String tyreType;   // Soft / Medium / Hard
    public boolean inPit;     // 피트인 여부
}
