package com.f1.pfl;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

public class DesktopLauncher {
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("PFL");
        config.setWindowedMode(900, 600);
        config.useVsync(true);
        new Lwjgl3Application(new PFLGame(), config);
    }
}

