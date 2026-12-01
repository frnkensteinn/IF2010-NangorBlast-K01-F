package nangorblast;

import javax.swing.SwingUtilities;
import nangorblast.game.Game;
import nangorblast.view.GameWindow;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Game.getInstance().initialize("config/blue_resort.txt");
                Game.getInstance().start();
            } catch (Exception e) {
                e.printStackTrace();
            }
            GameWindow window = new GameWindow();
            window.showWindow();
        });
    }
}