package com.f1.pfl;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.GL20;

public class MinimalLauncher {
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration cfg = new Lwjgl3ApplicationConfiguration();
        cfg.setTitle("Minimal");
        cfg.setWindowedMode(800, 480);
        new Lwjgl3Application(new ApplicationAdapter() {
            @Override public void render() {
                Gdx.gl.glClearColor(0.1f, 0.1f, 0.12f, 1f);
                Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
            }
        }, cfg);
    }
}
