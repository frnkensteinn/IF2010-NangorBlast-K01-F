// GameState merupakan enum untuk merepresentasikan kondisi sesi permainan.

public enum GameState {
    MENU,    // Permainan berada di menu awal.
    PLAYING, // Permainan sedang berlangsung.
    PAUSED,  // Permainan sedang dijeda.
    WIN,     // Permainan berakhir dengan kemenangan.
    LOSE     // Permainan berakhir dengan kekalahan.
}