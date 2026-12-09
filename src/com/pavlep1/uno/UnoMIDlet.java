package com.pavlep1.uno;

import javax.microedition.midlet.MIDlet;
import javax.microedition.lcdui.Display;

public final class UnoMIDlet extends MIDlet {
    private UnoCanvas canvas;

    public void startApp() {
        if (canvas == null) {
            canvas = new UnoCanvas(this);
        }
        Display.getDisplay(this).setCurrent(canvas);
        canvas.startGameLoop();
    }

    public void pauseApp() {
        if (canvas != null) {
            canvas.pauseGameLoop();
        }
    }

    public void destroyApp(boolean unconditional) {
        if (canvas != null) {
            canvas.pauseGameLoop();
        }
    }

    void exit() {
        notifyDestroyed();
    }
}