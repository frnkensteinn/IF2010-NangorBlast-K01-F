package nangorblast.controller;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.function.Consumer;
import nangorblast.game.Game;
import nangorblast.game.GameState;
import nangorblast.view.GameWindow;

public class GameController implements KeyListener {
    private GameWindow window;
    private int activeKey = -1;
    private Consumer<Integer> inputHandler;

    public GameController(GameWindow window) {
        this.window = window;
    }

    public void setInputHandler(Consumer<Integer> inputHandler) {
        this.inputHandler = inputHandler;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        this.activeKey = code;

        if (code == KeyEvent.VK_ESCAPE) {
            if (window.getGamePanel().isPaused()) {
                window.getGamePanel().setPaused(false);
                Game.getInstance().resume();
            }
            window.switchPanel("MENU");
            return;
        }

        if (code == KeyEvent.VK_P) {
            boolean nextPause = !window.getGamePanel().isPaused();
            window.getGamePanel().setPaused(nextPause);
            if (nextPause) {
                Game.getInstance().pause();
            } else {
                Game.getInstance().resume();
            }
            return;
        }

        if (window.getGamePanel().isPaused()) return;

        if (inputHandler != null) {
            inputHandler.accept(code);
        }

        String cmd = mapKeyCodeToCommand(code);
        if (cmd != null) {
            try {
                Game game = Game.getInstance();
                if (game != null && game.getInputState() != null) {
                    GameState state = game.getGameState();
                    game.getInputState().handleInput(cmd, game);
                    if (code == KeyEvent.VK_M && (state == GameState.WIN || state == GameState.LOSE)) {
                        window.switchPanel("MENU");
                    }
                }
            } catch (Exception ignored) {
            }
        }
    }

    private String mapKeyCodeToCommand(int code) {
        switch (code) {
            case KeyEvent.VK_W: return "w";
            case KeyEvent.VK_S: return "s";
            case KeyEvent.VK_A: return "a";
            case KeyEvent.VK_D: return "d";
            case KeyEvent.VK_SPACE: return " ";
            case KeyEvent.VK_B: return "b";
            case KeyEvent.VK_E: return "e";
            case KeyEvent.VK_R: return "r";
            case KeyEvent.VK_1: return "1";
            case KeyEvent.VK_2: return "2";
            case KeyEvent.VK_3: return "3";
            case KeyEvent.VK_UP: return "UP";
            case KeyEvent.VK_DOWN: return "DOWN";
            case KeyEvent.VK_LEFT: return "LEFT";
            case KeyEvent.VK_RIGHT: return "RIGHT";
            case KeyEvent.VK_M: return "m";
            case KeyEvent.VK_N: return "n";
            case KeyEvent.VK_8: return "8";
            case KeyEvent.VK_9: return "9";
            case KeyEvent.VK_0: return "0";
            default: return null;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == this.activeKey) {
            this.activeKey = -1;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    public int getActiveKey() {
        return activeKey;
    }
}