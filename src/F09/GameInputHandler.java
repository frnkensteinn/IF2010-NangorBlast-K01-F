// GameInputHandler meneruskan tombol dari TerminalInput ke InputState yang sedang aktif.

public class GameInputHandler extends InputHandler {

    private final Game game; // Game yang menerima tombol.

    // Constructor untuk menghubungkan input dengan Game.
    public GameInputHandler(Game game) {
        this.game = game;
    }

    // Mengirim tombol ke state yang aktif saat tombol ditekan.
    @Override
    public void handleInput(String key) {
        if (key != null) game.getInputState().handleInput(key, game);
    }
}
