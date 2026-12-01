package view;

import enemy.BossEnemy;
import enemy.Enemy;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

public class GamePanel extends JPanel {
    private GameWindow window;
    private int tileSize = 50;
    private int hudHeight = 60;

    private char[][] mapGrid;
    private int playerX = 1;
    private int playerY = 1;
    private int lives = 3;
    private int score = 0;
    private int remainingTime = 300;
    private String selectedBombType = "NORMAL";
    private boolean paused = false;

    private List<Enemy> enemies = new ArrayList<>();
    private List<int[]> activeBombs = new ArrayList<>();
    private List<int[]> activeExplosions = new ArrayList<>();

    public GamePanel(GameWindow window) {
        this.window = window;
        setPreferredSize(new Dimension(14 * tileSize, 10 * tileSize + hudHeight));
        setBackground(Color.BLACK);
        setFocusable(true);
        initDefaultBlueResortMap();
    }

    private void initDefaultBlueResortMap() {
        String[] rows = {
            "##############",
            "#P..D...W...E#",
            "#.#.#.D.#.#..#",
            "#...W...D..R.#",
            "#.D.#.S.#.#..#",
            "#..R..W...G.X#",
            "#.#.#.D.#.#..#",
            "#...D...E..W.#",
            "#E....D......#",
            "##############"
        };
        mapGrid = new char[10][14];
        for (int r = 0; r < 10; r++) {
            mapGrid[r] = rows[r].toCharArray();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        drawHUD(g2d);
        g2d.translate(0, hudHeight);
        drawMap(g2d);
        drawEntities(g2d);
        if (paused) {
            drawPauseOverlay(g2d);
        }
    }

    private void drawHUD(Graphics2D g) {
        g.setColor(new Color(15, 30, 50));
        g.fillRect(0, 0, getWidth(), hudHeight);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 15));
        g.drawString("LIVES: " + lives, 20, 36);
        g.drawString("SCORE: " + score, 150, 36);
        g.drawString("TIME: " + remainingTime + "s", 310, 36);
        g.drawString("BOMB: " + selectedBombType, 460, 36);
    }

    private void drawMap(Graphics2D g) {
        for (int row = 0; row < 10; row++) {
            for (int col = 0; col < 14; col++) {
                char tile = mapGrid[row][col];
                int px = col * tileSize;
                int py = row * tileSize;

                switch (tile) {
                    case '#':
                        g.setColor(new Color(45, 55, 72));
                        break;
                    case 'D':
                        g.setColor(new Color(194, 154, 108));
                        break;
                    case 'R':
                        g.setColor(new Color(100, 116, 139));
                        break;
                    case 'W':
                        g.setColor(new Color(56, 189, 248));
                        break;
                    case 'S':
                        g.setColor(new Color(250, 204, 21));
                        break;
                    case 'G':
                        g.setColor(new Color(180, 83, 9));
                        break;
                    case 'X':
                        g.setColor(new Color(34, 197, 94));
                        break;
                    default:
                        g.setColor(new Color(224, 242, 254));
                        break;
                }
                g.fillRect(px, py, tileSize, tileSize);
                g.setColor(new Color(200, 215, 230));
                g.drawRect(px, py, tileSize, tileSize);
            }
        }
    }

    private void drawEntities(Graphics2D g) {
        g.setColor(Color.BLACK);
        for (int[] bomb : activeBombs) {
            g.fillOval(bomb[0] * tileSize + 10, bomb[1] * tileSize + 10, tileSize - 20, tileSize - 20);
        }

        for (Enemy enemy : enemies) {
            if (!enemy.isActive()) continue;
            if (enemy instanceof BossEnemy) {
                BossEnemy boss = (BossEnemy) enemy;
                g.setColor(new Color(255, 165, 0, 140));
                for (int[] wt : boss.getWarningTiles()) {
                    g.fillRect(wt[0] * tileSize, wt[1] * tileSize, tileSize, tileSize);
                    g.setColor(Color.RED);
                    g.drawString("!", wt[0] * tileSize + 22, wt[1] * tileSize + 30);
                    g.setColor(new Color(255, 165, 0, 140));
                }
                g.setColor(new Color(0, 191, 255, 180));
                for (int[] at : boss.getActiveAttackTiles()) {
                    g.fillRect(at[0] * tileSize, at[1] * tileSize, tileSize, tileSize);
                }
                g.setColor(boss.isVulnerable() ? Color.MAGENTA : new Color(30, 58, 138));
                g.fillOval(boss.getX() * tileSize + 4, boss.getY() * tileSize + 4, tileSize - 8, tileSize - 8);
            } else {
                g.setColor(Color.RED);
                g.fillOval(enemy.getX() * tileSize + 8, enemy.getY() * tileSize + 8, tileSize - 16, tileSize - 16);
            }
        }

        g.setColor(Color.ORANGE);
        for (int[] exp : activeExplosions) {
            g.fillRect(exp[0] * tileSize, exp[1] * tileSize, tileSize, tileSize);
        }

        g.setColor(new Color(37, 99, 235));
        g.fillOval(playerX * tileSize + 8, playerY * tileSize + 8, tileSize - 16, tileSize - 16);
    }

    private void drawPauseOverlay(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRect(0, 0, getWidth(), 10 * tileSize);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 32));
        g.drawString("PAUSED", 280, 240);
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
        repaint();
    }

    public boolean isPaused() { return paused; }
    public char[][] getMapGrid() { return mapGrid; }
    public void setMapGrid(char[][] mapGrid) { this.mapGrid = mapGrid; }
    public void setPlayerPosition(int x, int y) { this.playerX = x; this.playerY = y; }
    public void setHUDData(int lives, int score, int remainingTime, String bombType) {
        this.lives = lives;
        this.score = score;
        this.remainingTime = remainingTime;
        this.selectedBombType = bombType;
    }
    public void setEnemies(List<Enemy> enemies) { this.enemies = enemies; }
    public void setActiveBombs(List<int[]> bombs) { this.activeBombs = bombs; }
    public void setActiveExplosions(List<int[]> explosions) { this.activeExplosions = explosions; }
}