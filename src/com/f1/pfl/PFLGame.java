package com.f1.pfl;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.f1.pfl.ui.AuthScreen;
import com.f1.pfl.ui.DummyAuthService;

public class PFLGame extends Game {
    public SpriteBatch batch;
    public Skin skin;
    public DummyAuthService authService;

    @Override
    public void create() {
        batch = new SpriteBatch();
        // ui/uiskin.json이 없으면 폴백 스킨을 사용
        try {
            skin = new Skin(Gdx.files.internal("ui/uiskin.json"));
        } catch (Exception e) {
            skin = buildFallbackSkin();
        }
        // 더미 로그인 서비스
        authService = new DummyAuthService();
        setScreen(new AuthScreen(this)); // 회원가입 화면만 먼저 확인
    }

    /** 파일 없이 동작하는 임시 스킨 생성 */
    private Skin buildFallbackSkin() {
        Skin s = new Skin();

        // ── 1x1 흰색 텍스처 생성 ─────────────────────────────────────────────
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        Texture whiteTex = new Texture(pm);
        pm.dispose();
        s.add("white", whiteTex); // skin이 dispose 시 같이 정리됨

        TextureRegionDrawable white = new TextureRegionDrawable(new TextureRegion(whiteTex));
        Drawable bgField = white.tint(new Color(0.15f, 0.15f, 0.18f, 1f));
        Drawable btnUp   = white.tint(new Color(0.22f, 0.22f, 0.26f, 1f));
        Drawable btnDown = white.tint(new Color(0.16f, 0.16f, 0.20f, 1f));
        Drawable btnOver = white.tint(new Color(0.28f, 0.28f, 0.33f, 1f));
        Drawable cursor  = white.tint(new Color(0.80f, 0.80f, 1.00f, 1f));
        Drawable select  = white.tint(new Color(0.20f, 0.40f, 1.00f, 0.35f));


        // ── 폰트/스타일 등록 ────────────────────────────────────────────────
        BitmapFont font = new BitmapFont(); // 기본 내장 폰트
        s.add("default-font", font, BitmapFont.class);

        Label.LabelStyle ls = new Label.LabelStyle();
        ls.font = font;
        ls.fontColor = Color.WHITE;
        s.add("default", ls);

        TextField.TextFieldStyle tfs = new TextField.TextFieldStyle();
        tfs.font = font;
        tfs.fontColor = Color.WHITE;
        tfs.background = bgField;
        tfs.cursor = cursor;
        tfs.selection = select;
        tfs.messageFont = font;
        tfs.messageFontColor = new Color(1f, 1f, 1f, 0.5f);
        s.add("default", tfs);

        TextButton.TextButtonStyle tbs = new TextButton.TextButtonStyle();
        tbs.font = font;
        tbs.up = btnUp;
        tbs.down = btnDown;
        tbs.over = btnOver;
        tbs.fontColor = Color.WHITE;
        s.add("default", tbs);

        return s;
    }

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (skin != null) skin.dispose();
        super.dispose();
    }
}
