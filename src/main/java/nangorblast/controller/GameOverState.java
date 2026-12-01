// GameOverState menangani tombol setelah permainan berakhir WIN atau LOSE.

package nangorblast.controller;

import nangorblast.game.Game;
import nangorblast.level.InvalidMapException;

public class GameOverState implements InputState {

    // Memproses pilihan main lagi atau kembali ke menu.
    public boolean handleInput(String cmd, Game game) {
        switch (cmd.toLowerCase()) {
            case "r":
                try {
                    game.restart();
                } catch (InvalidMapException e) {
                    game.backToMenu(); // Map sudah tidak valid, jadi tidak bisa diulang.
                }
                return true;

            case "m":
                game.backToMenu();
                return true;

            default:
                return false;
        }
    }

    // Mengembalikan petunjuk tombol.
    public String hint() { return "R: MAIN LAGI | M: MENU"; }
}
