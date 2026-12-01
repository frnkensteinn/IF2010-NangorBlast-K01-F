package controller;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import view.GameWindow;

public class GameController implements KeyListener {
    private GameWindow window;
    private int activeKey = -1;

    public GameController(GameWindow window) {
        this.window = window;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        this.activeKey = code;

        if (code == KeyEvent.VK_P || code == KeyEvent.VK_ESCAPE) {
            boolean currentPause = window.getGamePanel().isPaused();
            window.getGamePanel().setPaused(!currentPause);
            return;
        }

        if (window.getGamePanel().isPaused()) return;

        switch (code) {
            case KeyEvent.VK_W:
            case KeyEvent.VK_UP:
                break;
            case KeyEvent.VK_S:
            case KeyEvent.VK_DOWN:
                break;
            case KeyEvent.VK_A:
            case KeyEvent.VK_LEFT:
                break;
            case KeyEvent.VK_D:
            case KeyEvent.VK_RIGHT:
                break;
            case KeyEvent.VK_SPACE:
            case KeyEvent.VK_B:
                break;
            case KeyEvent.VK_1:
            case KeyEvent.VK_2:
            case KeyEvent.VK_3:
                break;
            case KeyEvent.VK_Q:
                break;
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