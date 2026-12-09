package com.pavlep1.uno;

import java.util.Vector;
import java.util.Random;

/** Compact UNO rules engine. Colors: 0 red, 1 yellow, 2 green, 3 blue, 4 wild. */
final class UnoGame {
    static final int RED = 0, YELLOW = 1, GREEN = 2, BLUE = 3, WILD = 4;
    static final int SKIP = 10, REVERSE = 11, DRAW_TWO = 12, WILD_DRAW_FOUR = 14;
    final Vector[] hands = new Vector[4];
    final Vector drawPile = new Vector();
    final Vector discardPile = new Vector();
    final Random random = new Random();
    int players = 4;
    int current = 0;
    int direction = 1;
    int activeColor;
    int pendingDraw;
    int selected;
    int winner = -1;
    boolean awaitingColor;
    String message = "Your turn";

    UnoGame() {
        for (int i = 0; i < 4; i++) hands[i] = new Vector();
        newRound(4);
    }

    void newRound(int count) {
        players = count;
        for (int i = 0; i < 4; i++) hands[i].removeAllElements();
        drawPile.removeAllElements();
        discardPile.removeAllElements();
        current = 0; direction = 1; pendingDraw = 0; winner = -1;
        awaitingColor = false; selected = 0;
        for (int c = 0; c < 4; c++) {
            for (int n = 0; n <= 9; n++) {
                drawPile.addElement(new Integer(c * 20 + n));
                if (n != 0) drawPile.addElement(new Integer(c * 20 + n));
            }
            for (int k = 0; k < 2; k++) {
                drawPile.addElement(new Integer(c * 20 + SKIP));
                drawPile.addElement(new Integer(c * 20 + REVERSE));
                drawPile.addElement(new Integer(c * 20 + DRAW_TWO));
            }
        }
        for (int k = 0; k < 4; k++) {
            drawPile.addElement(new Integer(WILD * 20));
            drawPile.addElement(new Integer(WILD * 20 + WILD_DRAW_FOUR));
        }
        shuffle(drawPile);
        for (int p = 0; p < players; p++) {
            for (int j = 0; j < 7; j++) hands[p].addElement(drawCard());
        }
        int first = 0;
        while (first < drawPile.size()) {
            int card = value(drawPile.elementAt(first));
            if (color(card) != WILD && number(card) < 10) {
                discardPile.addElement(drawPile.elementAt(first));
                drawPile.removeElementAt(first);
                activeColor = color(card);
                break;
            }
            first++;
        }
        message = "Your turn - match color or number";
    }

    private void shuffle(Vector v) {
        for (int i = v.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Object a = v.elementAt(i);
            v.setElementAt(v.elementAt(j), i);
            v.setElementAt(a, j);
        }
    }

    private int value(Object o) { return ((Integer)o).intValue(); }
    int color(int card) { return card / 20; }
    int number(int card) { return card % 20; }
    int topCard() { return value(discardPile.lastElement()); }
    int handSize(int p) { return hands[p].size(); }
    int cardAt(int p, int i) { return value(hands[p].elementAt(i)); }

    private Integer drawCard() {
        if (drawPile.size() == 0 && discardPile.size() > 1) {
            Object top = discardPile.lastElement();
            discardPile.removeElementAt(discardPile.size() - 1);
            while (discardPile.size() > 0) {
                drawPile.addElement(discardPile.elementAt(0));
                discardPile.removeElementAt(0);
            }
            discardPile.addElement(top);
            shuffle(drawPile);
        }
        if (drawPile.size() == 0) return new Integer(random.nextInt(4) * 20);
        Object c = drawPile.elementAt(0);
        drawPile.removeElementAt(0);
        return (Integer)c;
    }

    boolean canPlay(int card) {
        if (pendingDraw > 0) return number(card) == DRAW_TWO || number(card) == WILD_DRAW_FOUR;
        return color(card) == WILD || color(card) == activeColor ||
               number(card) == number(topCard());
    }

    boolean play(int player, int index, int chosenColor) {
        if (winner >= 0 || awaitingColor || player != current || index < 0 || index >= hands[player].size()) return false;
        int card = cardAt(player, index);
        if (!canPlay(card)) return false;
        hands[player].removeElementAt(index);
        discardPile.addElement(new Integer(card));
        int c = color(card), n = number(card);
        if (c == WILD) {
            activeColor = chosenColor;
            if (n == WILD_DRAW_FOUR) pendingDraw += 4;
        } else {
            activeColor = c;
            if (n == DRAW_TWO) pendingDraw += 2;
        }
        if (hands[player].size() == 0) {
            winner = player;
            message = player == 0 ? "YOU WIN!" : "PLAYER " + (player + 1) + " WINS";
            return true;
        }
        if (n == SKIP) {
            advance();
            message = "Skipped!";
        } else if (n == REVERSE) {
            direction = -direction;
            if (players == 2) advance();
            message = "Direction changed";
        } else {
            advance();
            if (pendingDraw > 0) {
                for (int d = 0; d < pendingDraw; d++) hands[current].addElement(drawCard());
                message = "Draw " + pendingDraw;
                pendingDraw = 0;
                advance();
            } else {
                message = current == 0 ? "Your turn" : "Player " + (current + 1) + " thinking...";
            }
        }
        return true;
    }

    void drawForCurrent() {
        if (winner >= 0 || current != 0 || awaitingColor) return;
        hands[0].addElement(drawCard());
        selected = hands[0].size() - 1;
        message = "Card drawn - PLAY or PASS";
    }

    void passCurrent() {
        if (current != 0 || winner >= 0 || hands[0].size() == 0) return;
        advance();
        message = current == 0 ? "Your turn" : "Player " + (current + 1) + " thinking...";
    }

    private void advance() {
        current += direction;
        if (current >= players) current = 0;
        if (current < 0) current = players - 1;
    }

    void botTurn() {
        if (winner >= 0 || current == 0) return;
        Vector h = hands[current];
        int best = -1;
        int bestScore = -999;
        for (int i = 0; i < h.size(); i++) {
            int card = value(h.elementAt(i));
            if (canPlay(card)) {
                int n = number(card);
                int score = n >= 10 ? 5 : n;
                if (color(card) == WILD) score += 3;
                if (score > bestScore) { bestScore = score; best = i; }
            }
        }
        if (best >= 0) {
            int card = cardAt(current, best);
            int chosen = color(card);
            if (chosen == WILD) chosen = mostCommonColor(current);
            play(current, best, chosen);
        } else {
            h.addElement(drawCard());
            int last = h.size() - 1;
            if (canPlay(cardAt(current, last))) {
                int card = cardAt(current, last);
                int chosen = color(card);
                if (chosen == WILD) chosen = mostCommonColor(current);
                play(current, last, chosen);
            } else {
                advance();
                message = current == 0 ? "Your turn" : "Player " + (current + 1) + " thinking...";
            }
        }
    }

    private int mostCommonColor(int p) {
        int[] counts = new int[4];
        Vector h = hands[p];
        for (int i = 0; i < h.size(); i++) {
            int c = color(value(h.elementAt(i)));
            if (c < 4) counts[c]++;
        }
        int best = 0;
        for (int i = 1; i < 4; i++) if (counts[i] > counts[best]) best = i;
        return best;
    }
}