// Main merupakan titik awal program Nangor Blast.
// Class ini hanya menyiapkan window, sisanya dijalankan GameScreen.

package nangorblast;

import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.swing.SwingTerminalFrame;
import javax.swing.JFrame;
import nangorblast.game.Game;
import nangorblast.view.GameScreen;
import com.googlecode.lanterna.terminal.swing.TerminalEmulatorAutoCloseTrigger;

public class Main {

    // Method utama yang pertama kali dijalankan.
    public static void main(String[] args) {
        Screen screen = null;

        try {
            SwingTerminalFrame terminal = new SwingTerminalFrame(
            "Nangor Blast",
            TerminalEmulatorAutoCloseTrigger.CloseOnExitPrivateMode
        );
            terminal.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Tombol X pada window menutup program.
            terminal.setVisible(true);

            screen = new TerminalScreen(terminal);
            screen.startScreen();
            screen.setCursorPosition(null); // Menyembunyikan kursor.

            new GameScreen(Game.getInstance(), screen).run();
        } catch (Exception e) {
            System.err.println("Game berhenti: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeScreen(screen);
        }

        System.exit(0); // Window Swing punya thread sendiri, jadi harus ditutup manual.
    }

    // Menutup layar ketika program selesai.
    private static void closeScreen(Screen screen) {
        if (screen == null) return;

        try {
            screen.stopScreen();
        } catch (java.io.IOException e) {
            System.err.println("Layar gagal ditutup: " + e.getMessage());
        }
    }
}
