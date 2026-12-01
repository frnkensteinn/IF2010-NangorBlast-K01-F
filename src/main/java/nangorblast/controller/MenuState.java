// MenuState menangani tombol di menu utama dan halaman How to Play.

package nangorblast.controller;

import nangorblast.game.Game;
import nangorblast.level.InvalidMapException;

public class MenuState implements InputState {

    private boolean howToPlay; // Menandai halaman How to Play sedang dibuka.
    private String message = ""; // Pesan kesalahan yang tampil di bawah menu.

    // Memproses pilihan menu.
    public boolean handleInput(String cmd, Game game) {
        message = ""; // Pesan lama dihapus setiap ada tombol baru.

        if (howToPlay) { // Tombol apa pun menutup halaman How to Play.
            howToPlay = false;
            return true;
        }

        switch (cmd) {
            case "1":
                return startGame(game, 1);

            case "2":
                return startGame(game, 2);

            case "3":
                howToPlay = true;
                return true;

            case "4":
                game.exit();
                return true;

            case "5":
                game.setInputState(new MapMakerState());
                return true;

            default:
                message = "Pilihan " + cmd + " tidak tersedia, pilih 1 sampai 5.";
                return false;
        }
    }

    // Memulai permainan. Kalau mapnya tidak valid, pesannya ditampilkan dan tetap di menu.
    private boolean startGame(Game game, int players) {
        try {
            game.initialize(game.getLevelFactory().getMapPath(), players);
            game.start();
            return true;
        } catch (InvalidMapException e) {
            message = "Permainan tidak bisa dimulai: " + e.getMessage();
            return false;
        }
    }

    // Mengembalikan status halaman How to Play.
    public boolean isHowToPlay() { return howToPlay; }

    // Mengembalikan pesan kesalahan.
    public String getMessage() { return message; }

    // Mengembalikan petunjuk tombol menu.
    public String hint() { return "Pilih menu dengan tombol 1 sampai 5"; }
}
