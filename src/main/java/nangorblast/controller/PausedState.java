// PausedState menangani tombol saat permainan dijeda.

package nangorblast.controller;

import nangorblast.game.Game;
import nangorblast.level.InvalidMapException;

public class PausedState implements InputState {

    private final InputState previous; // State sebelum pause.

    // Constructor untuk menyimpan state yang dipakai lagi saat permainan dilanjutkan.
    public PausedState(InputState previous) {
        this.previous = previous;
    }

    // Memproses pilihan lanjut, restart, atau kembali ke menu.
    public boolean handleInput(String cmd, Game game) {
        switch (cmd.toLowerCase()) {
            case "p":
                game.resume();
                return true;

            case "r":
                try {
                    game.restart();
                } catch (InvalidMapException e) {
                    game.backToMenu(); // File map berubah jadi tidak valid, jadi kembali ke menu.
                }
                return true;

            case "m":
                game.backToMenu();
                return true;

            default:
                return false;
        }
    }

    // Mengembalikan state sebelum pause.
    public InputState getPrevious() { return previous; }

    // Mengembalikan petunjuk tombol.
    public String hint() { return "P: LANJUT | R: RESTART | M: MENU"; }
}
