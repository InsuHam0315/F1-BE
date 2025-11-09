// 메인(Play/Ranking, Play->Single/Multi)
package com.f1.pfl.ui;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.f1.pfl.PFLGame;

public class MainMenuScreen extends BaseScreen {
    public MainMenuScreen(PFLGame game) {
        super(game);

        if (!UserSession.get().isLoggedIn()) {
            game.setScreen(new AuthScreen(game));
            return;
        }

        Table root = new Table();
        root.setFillParent(true);
        root.pad(40);
        stage.addActor(root);

        Label title = new Label("PFL", game.skin);
        title.setFontScale(1.6f);
        Label hello = new Label("Hello, " + UserSession.get().getNickname(), game.skin);

        TextButton btnPlay = new TextButton("Play", game.skin);
        TextButton btnRanking = new TextButton("Ranking", game.skin);
        TextButton btnLogout = new TextButton("Logout", game.skin);

        root.add(title).colspan(2).padBottom(10).row();
        root.add(hello).colspan(2).padBottom(20).row();
        root.add(btnPlay).width(200).pad(5).row();
        root.add(btnRanking).width(200).pad(5).row();
        root.add(btnLogout).width(200).padTop(30).row();

        btnPlay.addListener(new ClickListener(){
            @Override public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new PlaySelectScreen(game)); // Single/Multi 선택 화면
            }
        });

        btnRanking.addListener(new ClickListener(){
            @Override public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new RankingScreen(game));
            }
        });

        btnLogout.addListener(new ClickListener(){
            @Override public void clicked(InputEvent event, float x, float y) {
                UserSession.get().logout();
                game.setScreen(new AuthScreen(game));
            }
        });
    }

    // Play 버튼 누르면 뜨는 “Single / Multi” 선택 스크린
    private static class PlaySelectScreen extends BaseScreen {
        public PlaySelectScreen(PFLGame game) {
            super(game);
            if (!UserSession.get().isLoggedIn()) { game.setScreen(new AuthScreen(game)); return; }

            Table root = new Table();
            root.setFillParent(true);
            root.pad(40);
            stage.addActor(root);

            Label title = new Label("Select Mode", game.skin);
            title.setFontScale(1.2f);
            TextButton btnSingle = new TextButton("Single", game.skin);
            TextButton btnMulti = new TextButton("Multi", game.skin);
            TextButton btnBack = new TextButton("Back", game.skin);

            root.add(title).padBottom(20).row();
            root.add(btnSingle).width(220).pad(5).row();
            root.add(btnMulti).width(220).pad(5).row();
            root.add(btnBack).width(220).padTop(25).row();

            btnSingle.addListener(new ClickListener(){
                @Override public void clicked(InputEvent event, float x, float y) {
                    game.setScreen(new SingleScreen(game));
                }
            });

            btnMulti.addListener(new ClickListener(){
                @Override public void clicked(InputEvent event, float x, float y) {
                    game.setScreen(new MultiScreen(game));
                }
            });

            btnBack.addListener(new ClickListener(){
                @Override public void clicked(InputEvent event, float x, float y) {
                    game.setScreen(new MainMenuScreen(game));
                }
            });
        }
    }
}
