package com.f1.pfl.ui;

import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.f1.pfl.PFLGame;

public class SingleScreen extends BaseScreen {
    public SingleScreen(PFLGame game) {
        super(game);
        if (!UserSession.get().isLoggedIn()) { game.setScreen(new AuthScreen(game)); return; }

        Table root = new Table(); root.setFillParent(true); root.pad(40); stage.addActor(root);
        root.add(new Label("Single Mode (WIP)", game.skin)).row();
        TextButton back = new TextButton("Back", game.skin);
        root.add(back);
        back.addListener(e -> { game.setScreen(new MainMenuScreen(game)); return true; });
    }
}
