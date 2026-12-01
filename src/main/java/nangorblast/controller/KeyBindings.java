package nangorblast.controller;

import java.awt.event.KeyEvent;

// Menyimpan tombol untuk setiap aksi Player.
public class KeyBindings {
    private final int up;
    private final int down;
    private final int left;
    private final int right;
    private final int placeBomb;
    private final int detonate;

    // Menyimpan key code untuk enam aksi utama seorang Player.
    public KeyBindings(int up, int down, int left, int right, int placeBomb, int detonate) {
        this.up = up;
        this.down = down;
        this.left = left;
        this.right = right;
        this.placeBomb = placeBomb;
        this.detonate = detonate;
    }

    // Default tombol Player 1: WASD, Space, E.
    public static KeyBindings playerOne() {
        return new KeyBindings(KeyEvent.VK_W, KeyEvent.VK_S, KeyEvent.VK_A,
            KeyEvent.VK_D, KeyEvent.VK_SPACE, KeyEvent.VK_E);
    }

    // Default tombol Player 2: panah, M, N.
    public static KeyBindings playerTwo() {
        return new KeyBindings(KeyEvent.VK_UP, KeyEvent.VK_DOWN, KeyEvent.VK_LEFT,
            KeyEvent.VK_RIGHT, KeyEvent.VK_M, KeyEvent.VK_N);
    }

    // Mengubah key code menjadi aksi Player yang sesuai.
    public Action getAction(int keyCode) {
        if (keyCode == up) return Action.UP;
        if (keyCode == down) return Action.DOWN;
        if (keyCode == left) return Action.LEFT;
        if (keyCode == right) return Action.RIGHT;
        if (keyCode == placeBomb) return Action.PLACE_BOMB;
        if (keyCode == detonate) return Action.DETONATE;
        return null;
    }

    // Mengembalikan tombol untuk bergerak ke atas.
    public int getUp() { return up; }
    // Mengembalikan tombol untuk bergerak ke bawah.
    public int getDown() { return down; }
    // Mengembalikan tombol untuk bergerak ke kiri.
    public int getLeft() { return left; }
    // Mengembalikan tombol untuk bergerak ke kanan.
    public int getRight() { return right; }
    // Mengembalikan tombol untuk memasang bom.
    public int getPlaceBomb() { return placeBomb; }
    // Mengembalikan tombol untuk meledakkan remote bomb.
    public int getDetonate() { return detonate; }
}
