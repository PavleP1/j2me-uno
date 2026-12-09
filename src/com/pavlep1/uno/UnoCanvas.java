package com.pavlep1.uno;

import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Font;

/** Low-resolution friendly UI; all controls work with phone keypad. */
final class UnoCanvas extends Canvas implements Runnable {
    private final UnoMIDlet midlet;
    private final UnoGame game = new UnoGame();
    private Thread loop;
    private boolean running;
    private boolean menu = true;
    private boolean paused;
    private int menuChoice;
    private int colorChoice;
    private int screen = 0;
    private String[] menuItems = {"PLAY VS BOTS", "PASS & PLAY", "BLUETOOTH", "HOW TO PLAY", "EXIT"};
    private int handOffset;

    UnoCanvas(UnoMIDlet m) {
        midlet = m;
        setFullScreenMode(true);
    }

    void startGameLoop() {
        if (running) return;
        running = true;
        loop = new Thread(this);
        loop.start();
    }

    void pauseGameLoop() { running = false; }

    public void run() {
        while (running) {
            if (!menu && !paused && game.current != 0 && game.winner < 0) {
                try { Thread.sleep(500); } catch (InterruptedException e) { }
                game.botTurn();
            } else {
                try { Thread.sleep(120); } catch (InterruptedException e) { }
            }
            repaint();
        }
    }

    protected void paint(Graphics g) {
        int w = getWidth(), h = getHeight();
        g.setColor(0xFFF4D6); g.fillRect(0, 0, w, h);
        if (menu) { paintMenu(g, w, h); return; }
        paintGame(g, w, h);
    }

    private void paintMenu(Graphics g, int w, int h) {
        g.setColor(0x168AD0); g.fillRect(0, 0, w, h);
        g.setColor(0xFFD447); g.fillRoundRect(8, 8, w - 16, 42, 12, 12);
        g.setColor(0x17324D); g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_LARGE));
        g.drawString("UNO!", w / 2, 15, Graphics.TOP | Graphics.HCENTER);
        g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_SMALL));
        g.setColor(0xFFFFFF); g.drawString("CLASSIC CARD FUN", w / 2, 54, Graphics.TOP | Graphics.HCENTER);
        int y = 78;
        for (int i = 0; i < menuItems.length; i++) {
            g.setColor(i == menuChoice ? 0xFFD447 : 0xFFFFFF);
            g.fillRoundRect(18, y, w - 36, 27, 10, 10);
            g.setColor(0x17324D);
            g.drawString(menuItems[i], w / 2, y + 7, Graphics.TOP | Graphics.HCENTER);
            y += 34;
        }
        g.setColor(0xFFFFFF);
        g.drawString("UP/DOWN + FIRE", w / 2, h - 22, Graphics.TOP | Graphics.HCENTER);
    }

    private void paintGame(Graphics g, int w, int h) {
        g.setColor(0x168AD0); g.fillRect(0, 0, w, h);
        g.setColor(0xFFD447); g.fillRoundRect(5, 5, w - 10, 25, 10, 10);
        g.setColor(0x17324D); g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_SMALL));
        g.drawString("UNO!", 12, 11, Graphics.TOP | Graphics.LEFT);
        g.drawString("PILE " + game.drawPile.size(), w - 12, 11, Graphics.TOP | Graphics.RIGHT);

        g.setColor(0xFFFFFF);
        g.drawString("BOT 1: " + game.handSize(1), 8, 38, Graphics.TOP | Graphics.LEFT);
        if (game.players > 2) g.drawString("BOT 2: " + game.handSize(2), w - 8, 38, Graphics.TOP | Graphics.RIGHT);
        if (game.players > 3) g.drawString("BOT 3: " + game.handSize(3), w / 2, 54, Graphics.TOP | Graphics.HCENTER);

        int cx = w / 2, cy = h / 2 - 8;
        drawCard(g, cx - 42, cy - 27, game.topCard(), true);
        g.setColor(0xFFFFFF); g.drawString("COLOR", cx + 5, cy + 18, Graphics.TOP | Graphics.LEFT);
        g.setColor(colorValue(game.activeColor)); g.fillRoundRect(cx + 5, cy + 31, 27, 13, 6, 6);

        int count = game.handSize(0);
        int cardW = Math.min(36, Math.max(24, (w - 12) / 5));
        int gap = count > 1 ? Math.min(cardW + 2, (w - 12) / count) : cardW;
        int total = count * gap;
        int start = (w - total) / 2;
        if (count > 0 && start < 4) {
            int maxStart = Math.max(0, game.selected - 3);
            if (maxStart > count - 1) maxStart = count - 1;
            start = 5;
            int visible = Math.min(count, Math.max(1, (w - 10) / gap));
            for (int i = maxStart; i < count && i < maxStart + visible; i++) {
                int x = start + (i - maxStart) * gap;
                int y = h - 78 + (i == game.selected ? -8 : 0);
                drawCard(g, x, y, game.cardAt(0, i), i == game.selected);
            }
        } else {
            for (int i = 0; i < count; i++) {
                int x = start + i * gap;
                int y = h - 78 + (i == game.selected ? -8 : 0);
                drawCard(g, x, y, game.cardAt(0, i), i == game.selected);
            }
        }
        g.setColor(0xFFFFFF);
        g.drawString("YOU: " + count, 8, h - 92, Graphics.TOP | Graphics.LEFT);
        g.drawString(game.message, w / 2, h - 22, Graphics.TOP | Graphics.HCENTER);
        if (paused) {
            g.setColor(0x17324D); g.fillRoundRect(18, h / 2 - 35, w - 36, 70, 12, 12);
            g.setColor(0xFFFFFF); g.drawString("PAUSED", w / 2, h / 2 - 24, Graphics.TOP | Graphics.HCENTER);
            g.drawString("FIRE: RESUME  0: MENU", w / 2, h / 2, Graphics.TOP | Graphics.HCENTER);
        } else if (game.winner >= 0) {
            g.setColor(0x17324D); g.fillRoundRect(15, h / 2 - 35, w - 30, 70, 12, 12);
            g.setColor(0xFFD447); g.drawString(game.message, w / 2, h / 2 - 20, Graphics.TOP | Graphics.HCENTER);
            g.setColor(0xFFFFFF); g.drawString("FIRE: NEW ROUND", w / 2, h / 2 + 5, Graphics.TOP | Graphics.HCENTER);
        }
    }

    private void drawCard(Graphics g, int x, int y, int card, boolean selected) {
        int color = colorValue(game.color(card));
        g.setColor(0x17324D); g.fillRoundRect(x - 1, y - 1, 31, 47, 6, 6);
        g.setColor(color); g.fillRoundRect(x, y, 29, 45, 6, 6);
        g.setColor(0xFFFFFF); g.fillArc(x + 4, y + 6, 21, 32, 25, 300);
        g.setColor(color); g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_SMALL));
        g.drawString(cardText(card), x + 14, y + 15, Graphics.TOP | Graphics.HCENTER);
        if (selected) {
            g.setColor(0xFFD447); g.drawRoundRect(x - 2, y - 2, 33, 49, 7, 7);
        }
    }

    private int colorValue(int c) {
        if (c == UnoGame.RED) return 0xE94343;
        if (c == UnoGame.YELLOW) return 0xF4C542;
        if (c == UnoGame.GREEN) return 0x31B86B;
        if (c == UnoGame.BLUE) return 0x2878D0;
        return 0x303642;
    }

    private String cardText(int card) {
        int n = game.number(card);
        if (n == UnoGame.SKIP) return "X";
        if (n == UnoGame.REVERSE) return "<>";
        if (n == UnoGame.DRAW_TWO) return "+2";
        if (n == UnoGame.WILD_DRAW_FOUR) return "+4";
        if (game.color(card) == UnoGame.WILD) return "W";
        return String.valueOf(n);
    }

    protected void keyPressed(int keyCode) {
        int action = getGameAction(keyCode);
        if (menu) {
            if (action == UP) menuChoice = (menuChoice + menuItems.length - 1) % menuItems.length;
            else if (action == DOWN) menuChoice = (menuChoice + 1) % menuItems.length;
            else if (action == FIRE || keyCode == KEY_NUM5) {
                if (menuChoice == 0) { game.newRound(4); menu = false; }
                else if (menuChoice == 1) { game.newRound(2); menu = false; }
                else if (menuChoice == 2) { game.message = "Bluetooth mode is being prepared"; }
                else if (menuChoice == 3) { game.message = "Match color/number. 0=draw, 5=play."; screen = 1; }
                else midlet.exit();
            }
        } else if (paused) {
            if (action == FIRE || keyCode == KEY_NUM5) paused = false;
            else if (keyCode == KEY_NUM0) menu = true;
        } else if (game.winner >= 0) {
            if (action == FIRE || keyCode == KEY_NUM5) game.newRound(game.players);
            else if (keyCode == KEY_NUM0) menu = true;
        } else if (keyCode == KEY_NUM0 || keyCode == KEY_POUND) {
            paused = true;
        } else if (action == LEFT) {
            if (game.selected > 0) game.selected--;
        } else if (action == RIGHT) {
            if (game.selected < game.handSize(0) - 1) game.selected++;
        } else if (keyCode == KEY_NUM5 || action == FIRE) {
            if (game.current == 0 && game.handSize(0) > 0) {
                if (game.play(0, game.selected, bestColor())) {
                    if (game.selected >= game.handSize(0)) game.selected = game.handSize(0) - 1;
                    if (game.selected < 0) game.selected = 0;
                }
            }
        } else if (keyCode == KEY_NUM0 || keyCode == KEY_STAR) {
            game.drawForCurrent();
        } else if (keyCode == KEY_NUM8) {
            game.passCurrent();
        } else if (keyCode == KEY_NUM1) {
            colorChoice = UnoGame.RED;
        } else if (keyCode == KEY_NUM2) {
            colorChoice = UnoGame.YELLOW;
        } else if (keyCode == KEY_NUM3) {
            colorChoice = UnoGame.GREEN;
        } else if (keyCode == KEY_NUM4) {
            colorChoice = UnoGame.BLUE;
        }
        repaint();
    }

    private int bestColor() {
        int[] counts = new int[4];
        for (int i = 0; i < game.handSize(0); i++) {
            int c = game.color(game.cardAt(0, i));
            if (c < 4) counts[c]++;
        }
        int best = colorChoice;
        for (int i = 0; i < 4; i++) if (counts[i] > counts[best]) best = i;
        return best;
    }
}