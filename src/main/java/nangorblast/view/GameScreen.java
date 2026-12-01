// GameScreen menampilkan menu, permainan, pause, dan game over, serta membaca input.
// Tampilan map tetap digambar oleh TerminalUI.

package nangorblast.view;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;
import java.io.IOException;
import nangorblast.controller.GameInputHandler;
import nangorblast.controller.InputState;
import nangorblast.controller.MenuState;
import nangorblast.controller.MapMakerState;
import nangorblast.controller.TerminalInput;
import nangorblast.game.Game;
import nangorblast.game.GameState;

public class GameScreen {

    private final Game game; // Game yang ditampilkan.
    private final Screen screen; // Layar Lanterna.
    private final TerminalInput input; // Membaca keyboard.
    private final TerminalUI terminalUI; // Menggambar map dan status Player.
    private final GameInputHandler handler; // Meneruskan tombol ke InputState.

    // Constructor untuk menghubungkan Game dengan layar.
    public GameScreen(Game game, Screen screen) {
        this.game = game;
        this.screen = screen;
        input = new TerminalInput(screen);
        terminalUI = new TerminalUI(screen);
        handler = new GameInputHandler(game);
    }

    // Membaca input dan menggambar layar sampai pemain memilih Exit.
    public void run() throws IOException, InterruptedException {
        while (!game.isExitRequested()) {
            if (!input.pollAndDispatch(handler)) handleEscape();

            screen.doResizeIfNecessary(); // Menyesuaikan kalau ukuran window berubah.
            render();
            Thread.sleep(16); // Kira-kira 60 frame per detik.
        }
    }

    // ESC di menu menutup program, di tempat lain kembali ke menu.
    private void handleEscape() {
        if (game.getGameState() == GameState.MENU) game.exit();
        else game.backToMenu();
    }

    // Memilih tampilan sesuai kondisi permainan.
    // Lock Game dipegang supaya data tidak berubah saat sedang digambar.
    private void render() throws IOException {
        synchronized (game) {
            switch (game.getGameState()) {
                case PLAYING:
                    terminalUI.render(game.getMap(), game.getSession());
                    break;

                case PAUSED:
                    drawLines("=== PAUSED ===", game.getInputState().hint());
                    break;

                case WIN:
                case LOSE:
                    drawLines("=== " + game.getGameState() + " ===",
                        "Score akhir: " + game.getScore(),
                        "",
                        game.getInputState().hint());
                    break;

                default:
                    drawMenu();
                    break;
            }
        }
    }

    // Menggambar menu utama atau halaman How to Play.
    private void drawMenu() throws IOException {
        InputState state = game.getInputState();

        if (state instanceof MapMakerState) {
            drawMapMaker((MapMakerState) state);
            return;
        }
        if (!(state instanceof MenuState)) return;

        MenuState menu = (MenuState) state;

        if (menu.isHowToPlay()) {
            drawLines("=== HOW TO PLAY ===",
                "Kalahkan 5 Enemy dan boss, lalu masuk ke pintu keluar (X).",
                "Waktunya 300 detik dan nyawa awal 3.",
                "",
                "Player 1: WASD gerak, SPACE/B bomb, E detonasi, 1/2/3 jenis bomb",
                "Player 2: panah gerak, M bomb, N detonasi, 8/9/0 jenis bomb",
                "P pause, ESC kembali ke menu",
                "",
                "Tekan tombol apa saja untuk kembali");
            return;
        }

        drawLines("=== NANGOR BLAST ===",
            "1. Start Game",
            "2. Start Game (2 Player)",
            "3. How to Play",
            "4. Exit",
            "5. Map Maker (buat/edit custom map)",
            "",
            menu.hint(),
            menu.getMessage());
    }


    // Menggambar grid editor, posisi cursor, pilihan tile, dan petunjuk penggunaan.
    private void drawMapMaker(MapMakerState editor) throws IOException {
        screen.clear();
        TextGraphics graphics = screen.newTextGraphics();
        graphics.setForegroundColor(TextColor.ANSI.CYAN);
        graphics.putString(2, 1, "=== MAP MAKER (14 x 10) ===");
        graphics.setForegroundColor(TextColor.ANSI.WHITE);
        graphics.putString(2, 3, "Tile: 1 .  2 #  3 D  4 W  5 S  6 G  7 P  8 E  9 B  0 X  - s");
        for (int y = 0; y < 10; y++) {
            StringBuilder row = new StringBuilder();
            for (int x = 0; x < 14; x++) {
                char tile = editor.getCell(x, y);
                if (x == editor.getCursorX() && y == editor.getCursorY()) row.append('[').append(tile).append(']');
                else row.append(' ').append(tile).append(' ');
            }
            graphics.putString(2, 5 + y, row.toString());
        }
        graphics.setForegroundColor(TextColor.ANSI.YELLOW);
        graphics.putString(2, 17, "Selected: " + editor.getSelected());
        graphics.setForegroundColor(TextColor.ANSI.WHITE);
        graphics.putString(2, 19, editor.getMessage());
        graphics.putString(2, 21, "Panah: cursor | SPACE: pasang | V: validasi | S: simpan | L: template | ENTER: main | BACKSPACE: menu");
        screen.refresh();
    }

    // Menggambar beberapa baris teks dengan baris pertama sebagai judul.
    private void drawLines(String title, String... lines) throws IOException {
        screen.clear();

        TextGraphics graphics = screen.newTextGraphics();
        graphics.setForegroundColor(TextColor.ANSI.CYAN);
        graphics.putString(2, 1, title);
        graphics.setForegroundColor(TextColor.ANSI.WHITE);

        for (int i = 0; i < lines.length; i++)
            graphics.putString(2, 3 + i, lines[i]);

        screen.refresh();
    }
}
