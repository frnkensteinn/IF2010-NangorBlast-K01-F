// Main merupakan titik awal program Nangor Blast.
// Class ini hanya menyiapkan window, sisanya dijalankan GameScreen atau GameWindow (GUI).

package nangorblast;

import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.swing.SwingTerminalFrame;
import com.googlecode.lanterna.terminal.swing.TerminalEmulatorAutoCloseTrigger;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import nangorblast.game.Game;
import nangorblast.view.GameScreen;
import nangorblast.view.GameWindow;

public class Main {

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("gui")) {
            SwingUtilities.invokeLater(() -> {
                GameWindow window = new GameWindow();
                window.showWindow();
            });
            return;
        }

        Screen screen = null;

        try {
            SwingTerminalFrame terminal = new SwingTerminalFrame(
                "Nangor Blast",
                TerminalEmulatorAutoCloseTrigger.CloseOnExitPrivateMode
            );
            terminal.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            terminal.setVisible(true);

            screen = new TerminalScreen(terminal);
            screen.startScreen();
            screen.setCursorPosition(null);

            new GameScreen(Game.getInstance(), screen).run();
        } catch (Exception e) {
            System.err.println("Game berhenti: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeScreen(screen);
        }

        System.exit(0);
    }

    private static void closeScreen(Screen screen) {
        if (screen == null) return;

        try {
            screen.stopScreen();
        } catch (java.io.IOException e) {
            System.err.println("Layar gagal ditutup: " + e.getMessage());
        }
    }
}