// GameState merupakan enum untuk kondisi permainan sesuai F09.2.

package nangorblast.game;

public enum GameState {
    MENU,    // Permainan berada di menu utama.
    PLAYING, // Permainan sedang berlangsung.
    PAUSED,  // Permainan sedang dijeda.
    WIN,     // Player berhasil menyelesaikan map.
    LOSE     // Player kehabisan nyawa atau waktu.
}
