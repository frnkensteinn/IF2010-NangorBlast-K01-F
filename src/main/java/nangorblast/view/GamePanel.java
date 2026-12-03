package nangorblast.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.Timer;
import nangorblast.game.Game;
import nangorblast.game.GameState;
import nangorblast.model.Position;
import nangorblast.model.bomb.Bomb;
import nangorblast.model.bomb.BombType;
import nangorblast.model.enemy.BossEnemy;
import nangorblast.model.enemy.Enemy;
import nangorblast.model.explosion.Explosion;
import nangorblast.model.map.GameMap;
import nangorblast.model.player.Player;
import nangorblast.model.powerup.PowerUpTile;

public class GamePanel extends JPanel {
    private GameWindow window;
    private int tileSize = 50;
    private int hudHeight = 64;

    private char[][] mapGrid;
    private int playerX = 1;
    private int playerY = 1;
    private int lives = 3;
    private int score = 0;
    private int remainingTime = 300;
    private String selectedBombType = "NORMAL";
    private boolean paused = false;
    private GameState gameState = GameState.PLAYING;

    private List<Player> playersList = new ArrayList<>();
    private List<Enemy> enemies = new ArrayList<>();
    private List<Bomb> activeBombs = new ArrayList<>();
    private List<Position> activeExplosions = new ArrayList<>();
    private List<PowerUpTile> activePowerUps = new ArrayList<>();
    private Timer refreshTimer;

    private static final Color[] PLAYER_COLORS = {
        new Color(37, 99, 235),
        new Color(16, 185, 129),
        new Color(234, 88, 12),
        new Color(147, 51, 234)
    };

    private static final Color[] PLAYER_VISOR_COLORS = {
        new Color(191, 219, 254),
        new Color(209, 250, 229),
        new Color(254, 215, 170),
        new Color(243, 232, 255)
    };

    public GamePanel(GameWindow window) {
        this.window = window;
        setPreferredSize(new Dimension(14 * tileSize, 10 * tileSize + hudHeight));
        setBackground(new Color(15, 23, 42));
        setFocusable(true);
        initDefaultBlueResortMap();
        startRenderLoop();
    }

    private void startRenderLoop() {
        refreshTimer = new Timer(50, e -> {
            syncFromGame();
            repaint();
        });
        refreshTimer.start();
    }

    public void syncFromGame() {
        try {
            Game game = Game.getInstance();
            if (game == null) return;

            this.gameState = game.getGameState();

            GameMap map = game.getMap();
            if (map != null) {
                int h = map.getHeight();
                int w = map.getWidth();
                if (mapGrid == null || mapGrid.length != h || mapGrid[0].length != w) {
                    mapGrid = new char[h][w];
                }
                for (int r = 0; r < h; r++) {
                    for (int c = 0; c < w; c++) {
                        Position p = new Position(c, r);
                        char sym = (map.getTile(p) != null) ? map.getTile(p).getSymbol() : '.';
                        mapGrid[r][c] = (sym == 'P' || sym == 'E' || sym == 'B') ? '.' : sym;
                    }
                }
            }

            List<Player> players = game.getPlayers();
            this.playersList = (players != null) ? new ArrayList<>(players) : new ArrayList<>();
            if (!this.playersList.isEmpty()) {
                Player p1 = this.playersList.get(0);
                if (p1 != null && p1.getPosition() != null) {
                    this.playerX = p1.getPosition().getX();
                    this.playerY = p1.getPosition().getY();
                    this.lives = p1.getLives();
                    if (p1.getSelectedBombType() != null) {
                        this.selectedBombType = p1.getSelectedBombType().name();
                    }
                }
            }

            this.score = game.getScore();
            this.remainingTime = game.getTimer();
            this.enemies = game.getEnemies();
            this.activeBombs = game.getBombs();
            this.activePowerUps = game.getPowerUps();

            List<Explosion> exps = game.getExplosions();
            List<Position> expPositions = new ArrayList<>();
            if (exps != null) {
                for (Explosion exp : exps) {
                    if (exp != null && exp.isActive() && exp.getAffectedTiles() != null) {
                        expPositions.addAll(exp.getAffectedTiles());
                    }
                }
            }
            this.activeExplosions = expPositions;
        } catch (Exception ignored) {
        }
    }

    private void initDefaultBlueResortMap() {
        String[] rows = {
            "##############",
            "#P...W...D..X#",
            "#.##W##.##.E.#",
            "#..SWG...D...#",
            "###WWW##.##..#",
            "#.E.W...#....#",
            "#D..G...W..B.#",
            "#...S.E.W....#",
            "#E......D...E#",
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
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawHUD(g2d);
        g2d.translate(0, hudHeight);
        drawMap(g2d);
        drawPowerUps(g2d);
        drawEntities(g2d);
        drawBossBar(g2d);

        if (gameState == GameState.WIN || gameState == GameState.LOSE) {
            drawEndOverlay(g2d, gameState == GameState.WIN);
        } else if (paused || gameState == GameState.PAUSED) {
            drawPauseOverlay(g2d);
        }
    }

    private void drawHUD(Graphics2D g) {
        GradientPaint hudBg = new GradientPaint(0, 0, new Color(10, 25, 47), 0, hudHeight, new Color(20, 45, 78));
        g.setPaint(hudBg);
        g.fillRect(0, 0, getWidth(), hudHeight);
        g.setColor(new Color(56, 189, 248, 120));
        g.fillRect(0, hudHeight - 2, getWidth(), 2);

        boolean isMultiplayer = playersList.size() > 1;

        if (!isMultiplayer) {
            g.setFont(new Font("Segoe UI", Font.BOLD, 13));

            drawHudBadge(g, 14, 15, 145, 34);
            g.setColor(new Color(148, 163, 184));
            g.drawString("LIVES", 24, 37);
            for (int i = 0; i < Math.max(lives, 0); i++) {
                g.setColor(new Color(244, 63, 94));
                g.fillOval(72 + i * 24, 24, 16, 16);
            }

            drawHudBadge(g, 172, 15, 155, 34);
            g.setColor(new Color(250, 204, 21));
            g.drawString("SCORE: " + score, 186, 37);

            drawHudBadge(g, 340, 15, 145, 34);
            g.setColor(remainingTime <= 30 ? new Color(248, 113, 113) : new Color(125, 211, 252));
            g.drawString("TIME: " + remainingTime + "s", 356, 37);

            drawHudBadge(g, 498, 15, 188, 34);
            g.setColor(new Color(192, 132, 252));
            g.drawString("BOMB: " + selectedBombType, 512, 37);
        } else {
            Player p1 = playersList.get(0);
            Player p2 = playersList.get(1);
            int p1Lives = (p1 != null) ? Math.max(0, p1.getLives()) : 0;
            int p2Lives = (p2 != null) ? Math.max(0, p2.getLives()) : 0;
            String p1Bomb = (p1 != null && p1.getSelectedBombType() != null) ? p1.getSelectedBombType().name() : "NORMAL";
            String p2Bomb = (p2 != null && p2.getSelectedBombType() != null) ? p2.getSelectedBombType().name() : "NORMAL";

            drawHudBadge(g, 10, 8, 228, 48);
            g.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g.setColor(new Color(96, 165, 250));
            g.drawString("P1", 20, 26);
            for (int i = 0; i < p1Lives; i++) {
                g.setColor(new Color(244, 63, 94));
                g.fillOval(42 + i * 18, 15, 13, 13);
            }
            g.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g.setColor(new Color(192, 132, 252));
            g.drawString("BOMB: " + p1Bomb, 20, 46);

            drawHudBadge(g, 246, 8, 208, 48);
            g.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g.setColor(new Color(250, 204, 21));
            g.drawString("SCORE: " + score, 260, 26);
            g.setColor(remainingTime <= 30 ? new Color(248, 113, 113) : new Color(125, 211, 252));
            g.drawString("TIME: " + remainingTime + "s", 260, 46);

            drawHudBadge(g, 462, 8, 228, 48);
            g.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g.setColor(new Color(52, 211, 153));
            g.drawString("P2", 472, 26);
            for (int i = 0; i < p2Lives; i++) {
                g.setColor(new Color(244, 63, 94));
                g.fillOval(494 + i * 18, 15, 13, 13);
            }
            g.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g.setColor(new Color(192, 132, 252));
            g.drawString("BOMB: " + p2Bomb, 472, 46);
        }
    }

    private void drawHudBadge(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(15, 23, 42, 190));
        g.fillRoundRect(x, y, w, h, 12, 12);
        g.setColor(new Color(56, 189, 248, 70));
        g.drawRoundRect(x, y, w, h, 12, 12);
    }

    private void drawMap(Graphics2D g) {
        for (int row = 0; row < mapGrid.length; row++) {
            for (int col = 0; col < mapGrid[row].length; col++) {
                char tile = mapGrid[row][col];
                int px = col * tileSize;
                int py = row * tileSize;

                g.setColor(new Color(224, 242, 254));
                g.fillRect(px, py, tileSize, tileSize);
                g.setColor(new Color(186, 230, 253));
                g.drawRect(px, py, tileSize, tileSize);

                switch (tile) {
                    case '#':
                        g.setColor(new Color(30, 41, 59));
                        g.fillRect(px, py, tileSize, tileSize);
                        g.setColor(new Color(51, 65, 85));
                        g.fillRoundRect(px + 3, py + 3, tileSize - 6, tileSize - 6, 8, 8);
                        g.setColor(new Color(71, 85, 105));
                        g.drawLine(px + 4, py + tileSize / 2, px + tileSize - 4, py + tileSize / 2);
                        g.drawLine(px + tileSize / 2, py + 4, px + tileSize / 2, py + tileSize / 2);
                        break;
                    case 'D':
                        g.setColor(new Color(180, 125, 73));
                        g.fillRoundRect(px + 3, py + 3, tileSize - 6, tileSize - 6, 10, 10);
                        g.setColor(new Color(120, 72, 32));
                        g.setStroke(new BasicStroke(2f));
                        g.drawRoundRect(px + 4, py + 4, tileSize - 8, tileSize - 8, 10, 10);
                        g.drawLine(px + 8, py + 8, px + tileSize - 8, py + tileSize - 8);
                        g.drawLine(px + tileSize - 8, py + 8, px + 8, py + tileSize - 8);
                        g.setStroke(new BasicStroke(1f));
                        break;
                    case 'R':
                        g.setColor(new Color(71, 85, 105));
                        g.fillRoundRect(px + 3, py + 3, tileSize - 6, tileSize - 6, 14, 14);
                        g.setColor(new Color(148, 163, 184));
                        g.fillOval(px + 10, py + 10, 14, 10);
                        break;
                    case 'W':
                        g.setColor(new Color(14, 165, 233));
                        g.fillRect(px + 1, py + 1, tileSize - 2, tileSize - 2);
                        g.setColor(new Color(186, 230, 253, 170));
                        g.setStroke(new BasicStroke(2f));
                        g.drawArc(px + 8, py + 14, 16, 8, 0, 180);
                        g.drawArc(px + 24, py + 28, 16, 8, 0, 180);
                        g.setStroke(new BasicStroke(1f));
                        break;
                    case 'S':
                        g.setColor(new Color(253, 224, 71));
                        g.fillRect(px + 1, py + 1, tileSize - 2, tileSize - 2);
                        g.setColor(new Color(202, 138, 4));
                        g.fillOval(px + 12, py + 14, 4, 4);
                        g.fillOval(px + 32, py + 22, 4, 4);
                        g.fillOval(px + 20, py + 34, 4, 4);
                        break;
                    case 'G':
                        g.setColor(new Color(120, 53, 15));
                        g.fillRect(px + 2, py + 2, tileSize - 4, tileSize - 4);
                        g.setColor(new Color(217, 119, 6));
                        for (int bar = 10; bar <= 40; bar += 10) {
                            g.fillRect(px + bar, py + 4, 4, tileSize - 8);
                        }
                        break;
                    case 'X':
                        g.setColor(new Color(22, 163, 74));
                        g.fillRoundRect(px + 4, py + 4, tileSize - 8, tileSize - 8, 12, 12);
                        g.setColor(new Color(134, 239, 172));
                        g.setFont(new Font("Segoe UI", Font.BOLD, 12));
                        g.drawString("EXIT", px + 12, py + 30);
                        break;
                    case '+':
                    case 'f':
                    case 's':
                    case 'r':
                    case 'h':
                    case 'k':
                        drawPowerUpIcon(g, px, py, tile);
                        break;
                }
            }
        }
    }

    private void drawPowerUps(Graphics2D g) {
        if (activePowerUps == null) return;
        for (PowerUpTile pu : activePowerUps) {
            if (pu == null || pu.getPosition() == null) continue;
            int px = pu.getPosition().getX() * tileSize;
            int py = pu.getPosition().getY() * tileSize;
            drawPowerUpIcon(g, px, py, pu.getSymbol());
        }
    }

    private void drawPowerUpIcon(Graphics2D g, int px, int py, char symbol) {
        Color bg;
        Color border;
        String label;

        switch (symbol) {
            case '+': // Bomb Up
                bg = new Color(37, 99, 235);
                border = new Color(191, 219, 254);
                label = "+B";
                break;
            case 'f': // Fire Up
                bg = new Color(234, 88, 12);
                border = new Color(254, 215, 170);
                label = "F+";
                break;
            case 's': // Speed Up
                bg = new Color(202, 138, 4);
                border = new Color(254, 240, 138);
                label = "S+";
                break;
            case 'r': // Remote Detonator
                bg = new Color(147, 51, 234);
                border = new Color(233, 213, 255);
                label = "R";
                break;
            case 'h': // Heart (Extra Life)
                bg = new Color(225, 29, 72);
                border = new Color(254, 205, 211);
                label = "HP";
                break;
            case 'k': // Shield
                bg = new Color(13, 148, 136);
                border = new Color(153, 246, 228);
                label = "SH";
                break;
            default:
                return;
        }

        g.setColor(bg);
        g.fillRoundRect(px + 8, py + 8, tileSize - 16, tileSize - 16, 12, 12);
        g.setColor(border);
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(px + 8, py + 8, tileSize - 16, tileSize - 16, 12, 12);
        g.setStroke(new BasicStroke(1f));

        g.setColor(Color.WHITE);
        g.setFont(new Font("Segoe UI", Font.BOLD, 13));
        int textX = px + (label.length() == 1 ? 20 : 16);
        g.drawString(label, textX, py + 30);
    }

    private void drawEntities(Graphics2D g) {
        for (Bomb bomb : activeBombs) {
            if (bomb == null || bomb.getPosition() == null) continue;
            int bx = bomb.getPosition().getX() * tileSize;
            int by = bomb.getPosition().getY() * tileSize;
            BombType bombType = bomb.getType();

            if (bombType == BombType.PUMPED) {
                g.setColor(new Color(126, 34, 206));
                g.fillOval(bx + 7, by + 9, tileSize - 14, tileSize - 14);
                g.setColor(new Color(216, 180, 254));
                g.drawOval(bx + 7, by + 9, tileSize - 14, tileSize - 14);
            } else if (bombType == BombType.REMOTE) {
                g.setColor(new Color(185, 28, 28));
                g.fillOval(bx + 10, by + 12, tileSize - 20, tileSize - 20);
                g.setColor(new Color(250, 204, 21));
                g.fillOval(bx + tileSize / 2 - 3, by + 5, 7, 7);
            } else {
                g.setColor(new Color(15, 23, 42));
                g.fillOval(bx + 10, by + 12, tileSize - 20, tileSize - 20);
                g.setColor(new Color(251, 146, 60));
                g.fillOval(bx + tileSize / 2 - 3, by + 5, 7, 7);
            }
        }

        for (Enemy enemy : enemies) {
            if (enemy == null || enemy.isDefeated() || enemy.getPosition() == null) continue;
            if (enemy instanceof BossEnemy) {
                BossEnemy boss = (BossEnemy) enemy;
                for (Position wt : boss.getWarningTiles()) {
                    int wx = wt.getX() * tileSize;
                    int wy = wt.getY() * tileSize;
                    g.setColor(new Color(249, 115, 22, 130));
                    g.fillRoundRect(wx + 2, wy + 2, tileSize - 4, tileSize - 4, 10, 10);
                    g.setColor(new Color(220, 38, 38));
                    g.setFont(new Font("Segoe UI", Font.BOLD, 22));
                    g.drawString("!", wx + 21, wy + 33);
                }
                for (Position at : boss.getActiveAttackTiles()) {
                    int ax = at.getX() * tileSize;
                    int ay = at.getY() * tileSize;
                    g.setColor(new Color(2, 132, 199, 190));
                    g.fillRoundRect(ax + 2, ay + 2, tileSize - 4, tileSize - 4, 10, 10);
                    g.setColor(new Color(186, 230, 253));
                    g.drawRoundRect(ax + 4, ay + 4, tileSize - 8, tileSize - 8, 8, 8);
                }

                int bx = boss.getPosition().getX() * tileSize;
                int by = boss.getPosition().getY() * tileSize;
                if (boss.isVulnerable()) {
                    g.setColor(new Color(217, 70, 239, 110));
                    g.fillOval(bx, by, tileSize, tileSize);
                }
                g.setColor(boss.isVulnerable() ? new Color(192, 38, 211) : new Color(29, 78, 216));
                g.fillOval(bx + 4, by + 4, tileSize - 8, tileSize - 8);
                g.setColor(new Color(147, 197, 253));
                g.fillOval(bx + 12, by + 14, 8, 8);
                g.fillOval(bx + 30, by + 14, 8, 8);
            } else {
                int ex = enemy.getPosition().getX() * tileSize;
                int ey = enemy.getPosition().getY() * tileSize;
                g.setColor(new Color(220, 38, 38));
                g.fillOval(ex + 8, ey + 9, tileSize - 16, tileSize - 16);
                g.setColor(Color.WHITE);
                g.fillOval(ex + 15, ey + 17, 7, 7);
                g.fillOval(ex + 28, ey + 17, 7, 7);
                g.setColor(Color.BLACK);
                g.fillOval(ex + 17, ey + 19, 3, 3);
                g.fillOval(ex + 30, ey + 19, 3, 3);
            }
        }

        for (Position exp : activeExplosions) {
            if (exp == null) continue;
            int ex = exp.getX() * tileSize;
            int ey = exp.getY() * tileSize;
            g.setColor(new Color(249, 115, 22, 210));
            g.fillRoundRect(ex + 2, ey + 2, tileSize - 4, tileSize - 4, 12, 12);
            g.setColor(new Color(254, 240, 138));
            g.fillOval(ex + 12, ey + 12, tileSize - 24, tileSize - 24);
        }

        if (!playersList.isEmpty()) {
            for (int i = 0; i < playersList.size(); i++) {
                Player p = playersList.get(i);
                if (p == null || p.getLives() <= 0 || p.getPosition() == null) continue;
                int px = p.getPosition().getX() * tileSize;
                int py = p.getPosition().getY() * tileSize;
                Color bodyColor = PLAYER_COLORS[i % PLAYER_COLORS.length];
                Color visorColor = PLAYER_VISOR_COLORS[i % PLAYER_VISOR_COLORS.length];

                g.setColor(bodyColor);
                g.fillOval(px + 8, py + 8, tileSize - 16, tileSize - 16);
                g.setColor(visorColor);
                g.fillRoundRect(px + 14, py + 15, tileSize - 28, 10, 6, 6);

                if (playersList.size() > 1) {
                    g.setColor(Color.WHITE);
                    g.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    g.drawString("P" + (i + 1), px + 19, py + 38);
                }
            }
        } else {
            int px = playerX * tileSize;
            int py = playerY * tileSize;
            g.setColor(PLAYER_COLORS[0]);
            g.fillOval(px + 8, py + 8, tileSize - 16, tileSize - 16);
            g.setColor(PLAYER_VISOR_COLORS[0]);
            g.fillRoundRect(px + 14, py + 15, tileSize - 28, 10, 6, 6);
        }
    }

    private void drawBossBar(Graphics2D g) {
        for (Enemy enemy : enemies) {
            if (enemy instanceof BossEnemy && !enemy.isDefeated()) {
                BossEnemy boss = (BossEnemy) enemy;
                int barW = 280;
                int barH = 18;
                int bx = (getWidth() - barW) / 2;
                int by = 10;

                g.setColor(new Color(15, 23, 42, 210));
                g.fillRoundRect(bx - 6, by - 4, barW + 12, barH + 8, 10, 10);

                double ratio = Math.max(0.0, (double) boss.getHealth() / Math.max(1, boss.getMaxHealth()));
                g.setColor(boss.isVulnerable() ? new Color(217, 70, 239) : new Color(220, 38, 38));
                g.fillRoundRect(bx, by, (int) (barW * ratio), barH, 8, 8);

                g.setColor(Color.WHITE);
                g.setFont(new Font("Segoe UI", Font.BOLD, 11));
                String status = boss.isVulnerable() ? "LEVIATHAN (VULNERABLE!)" : "LEVIATHAN - PHASE " + boss.getCurrentPhase();
                g.drawString(status + "  " + boss.getHealth() + "/" + boss.getMaxHealth(), bx + 12, by + 13);
                break;
            }
        }
    }

    private void drawPauseOverlay(Graphics2D g) {
        g.setColor(new Color(15, 23, 42, 180));
        g.fillRect(0, 0, getWidth(), 10 * tileSize);
        g.setColor(new Color(30, 41, 59));
        g.fillRoundRect(210, 195, 280, 100, 20, 20);
        g.setColor(new Color(56, 189, 248));
        g.drawRoundRect(210, 195, 280, 100, 20, 20);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Segoe UI", Font.BOLD, 30));
        g.drawString("GAME PAUSED", 246, 245);
        g.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        g.setColor(new Color(148, 163, 184));
        g.drawString("Tekan P untuk melanjutkan", 272, 272);
    }

    private void drawEndOverlay(Graphics2D g, boolean isWin) {
        g.setColor(new Color(15, 23, 42, 195));
        g.fillRect(0, 0, getWidth(), 10 * tileSize);

        int boxW = 340;
        int boxH = 150;
        int bx = (getWidth() - boxW) / 2;
        int by = (10 * tileSize - boxH) / 2;

        g.setColor(new Color(30, 41, 59));
        g.fillRoundRect(bx, by, boxW, boxH, 22, 22);
        g.setColor(isWin ? new Color(34, 197, 94) : new Color(244, 63, 94));
        g.setStroke(new BasicStroke(2.5f));
        g.drawRoundRect(bx, by, boxW, boxH, 22, 22);
        g.setStroke(new BasicStroke(1f));

        g.setFont(new Font("Segoe UI", Font.BOLD, 30));
        g.setColor(isWin ? new Color(74, 222, 128) : new Color(251, 113, 133));
        String title = isWin ? "VICTORY!" : "GAME OVER";
        int titleX = isWin ? bx + 102 : bx + 84;
        g.drawString(title, titleX, by + 50);

        g.setFont(new Font("Segoe UI", Font.BOLD, 16));
        g.setColor(new Color(250, 204, 21));
        g.drawString("Skor Akhir: " + score, bx + 112, by + 86);

        g.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        g.setColor(new Color(203, 213, 225));
        g.drawString("R: main lagi, M: menu", bx + 104, by + 120);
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
    public void setActiveBombs(List<Bomb> bombs) { this.activeBombs = bombs; }
    public void setActiveExplosions(List<Position> explosions) { this.activeExplosions = explosions; }
}