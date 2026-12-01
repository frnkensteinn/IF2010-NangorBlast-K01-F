package view;

import controller.GameController;
import java.awt.CardLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class GameWindow extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainContainer;
    private MenuPanel menuPanel;
    private GamePanel gamePanel;
    private GameController gameController;

    public GameWindow() {
        setTitle("Nangor Blast - Blue Resort");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);

        menuPanel = new MenuPanel(this);
        gamePanel = new GamePanel(this);
        gameController = new GameController(this);

        mainContainer.add(menuPanel, "MENU");
        mainContainer.add(gamePanel, "GAME");

        add(mainContainer);
        gamePanel.addKeyListener(gameController);

        pack();
        setLocationRelativeTo(null);
    }

    public void switchPanel(String panelName) {
        cardLayout.show(mainContainer, panelName);
        if ("GAME".equals(panelName)) {
            gamePanel.requestFocusInWindow();
        }
    }

    public void showWindow() {
        setVisible(true);
    }

    public MenuPanel getMenuPanel() { return menuPanel; }
    public GamePanel getGamePanel() { return gamePanel; }
    public GameController getGameController() { return gameController; }
}