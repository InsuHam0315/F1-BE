package com.f1.pfl.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.f1.pfl.PFLGame;

public class AuthScreen implements Screen {
    private final PFLGame game;
    private final Stage stage;
    private final TextField nicknameField;
    private final TextField passwordField;
    private final Label messageLabel;

    public AuthScreen(PFLGame game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        // 기본 UI 스킨 로드
        Skin skin = game.skin;

        // 입력 필드
        nicknameField = new TextField("", skin);
        nicknameField.setMessageText("Nickname");

        passwordField = new TextField("", skin);
        passwordField.setMessageText("Password");
        passwordField.setPasswordMode(true);
        passwordField.setPasswordCharacter('*');

        // 버튼
        TextButton loginBtn = new TextButton("Login", skin);
        TextButton registerBtn = new TextButton("Register", skin);

        // 메시지 라벨
        messageLabel = new Label("", skin);

        // 버튼 이벤트
        loginBtn.addListener(e -> {
            if (!loginBtn.isPressed()) return false;
            boolean success = game.authService.login(nicknameField.getText(), passwordField.getText());
            messageLabel.setText(success ? "✅ Login success" : "❌ Login failed");
            return true;
        });

        registerBtn.addListener(e -> {
            if (!registerBtn.isPressed()) return false;
            boolean success = game.authService.register(nicknameField.getText(), passwordField.getText());
            messageLabel.setText(success ? "✅ Registered" : "⚠️ Already exists");
            return true;
        });

        // 레이아웃 구성
        Table table = new Table();
        table.setFillParent(true);
        table.center();

        table.add(new Label("PFL Sign In", skin, "default")).padBottom(20).row();
        table.add(nicknameField).width(250).pad(5).row();
        table.add(passwordField).width(250).pad(5).row();
        table.add(loginBtn).width(250).pad(5).row();
        table.add(registerBtn).width(250).pad(5).row();
        table.add(messageLabel).padTop(15);

        stage.addActor(table);
    }

    @Override
    public void show() {}
    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }
    @Override
    public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override
    public void pause() {}
    @Override
    public void resume() {}
    @Override
    public void hide() {}
    @Override
    public void dispose() { stage.dispose(); }
}
