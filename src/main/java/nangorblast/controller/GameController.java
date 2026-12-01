package nangorblast.controller;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.function.Consumer;
import nangorblast.game.Game;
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

        if (code == KeyEvent.VK_P || code == KeyEvent.VK_ESCAPE) {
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