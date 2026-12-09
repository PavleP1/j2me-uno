# J2ME UNO

A bright, keypad-friendly UNO-style card game for classic Java ME phones.

## Target devices
- Nokia E72 (primary test device)
- Nokia 2700 Classic (compatibility target)
- Other CLDC 1.1 / MIDP 2.0 phones may work; test on the actual device.

## Build
GitHub Actions builds a Java ME-compatible JAR and JAD. Open the **Actions** tab and download the latest `j2me-uno-<commit>` artifact.

## Implemented in this first development build
- Colorful menu and card-table interface.
- 108-card four-color deck: number cards, Skip, Reverse, Draw Two, Wild and Wild Draw Four.
- One-player game against three basic bots.
- Keypad card selection, drawing, passing and pause.
- CLDC 1.1 / MIDP 2.0 build target.

## Controls
- Menu: Up / Down, then Fire (or 5).
- Select a card: Left / Right, then Fire (or 5).
- Draw: * (star).
- Pass: 8.
- Pause: # (pound).

## Work still in progress
Bluetooth multiplayer and true pass-and-play hotseat mode are not implemented in this first commit. The Bluetooth menu entry is currently a placeholder. These are planned next, before calling the game feature-complete or publishing a release.

Device compatibility and gameplay still need testing on the Nokia E72 and Nokia 2700 Classic.