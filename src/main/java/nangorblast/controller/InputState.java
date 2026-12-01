// InputState merupakan interface State Pattern untuk menangani tombol.
// Tombol yang sama bisa punya arti berbeda, misalnya M untuk bomb Player 2 atau kembali ke menu.

package nangorblast.controller;

import nangorblast.game.Game;

public interface InputState {

    // Memproses tombol dan mengembalikan true jika tombolnya dikenali.
    boolean handleInput(String cmd, Game game);

    // Mengembalikan petunjuk tombol yang bisa ditekan.
    String hint();
}
