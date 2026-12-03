package nangorblast.view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.JPanel;
import javax.swing.Timer;
import nangorblast.game.Game;
import nangorblast.model.Position;
import nangorblast.model.bomb.Bomb;
import nangorblast.model.bomb.BombType;
import nangorblast.model.enemy.BossEnemy;
import nangorblast.model.enemy.Enemy;
import nangorblast.model.explosion.Explosion;
import nangorblast.model.map.GameMap;
import nangorblast.model.player.Player;

public class GamePanel extends JPanel {

    private static class RenderActor {
        final double sortY;
        final Runnable drawTask;

        RenderActor(double sortY, Runnable drawTask) {
            this.sortY = sortY;
            this.drawTask = drawTask;
        }
    }

    private static class PixelDebris {
        double x;
        double y;
        double vx;
        double vy;
        int size;
        Color color;

        PixelDebris(double x, double y, double vx, double vy, int size, Color color) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.size = size;
            this.color = color;
        }
    }

    private static class FloatingPopup {
        double x;
        double y;
        final String text;
        final Color color;
        double elapsed;
        final double duration;

        FloatingPopup(double x, double y, String text, Color color) {
            this.x = x;
            this.y = y;
            this.text = text;
            this.color = color;
            this.elapsed = 0.0;
            this.duration = 0.85;
        }
    }

    private static class AmbientBubble {
        double x;
        double y;
        double speedY;
        double wobblePhase;
        int size;

        AmbientBubble(double x, double y, double speedY, double wobblePhase, int size) {
            this.x = x;
            this.y = y;
            this.speedY = speedY;
            this.wobblePhase = wobblePhase;
            this.size = size;
        }
    }

    private static class VisualExplosion {
        final Position center;
        final List<Position> tiles;
        final List<PixelDebris> debris;
        double elapsed;
        final double duration;

        VisualExplosion(Position center, List<Position> tiles, int tileSize) {
            this.center = center;
            this.tiles = new ArrayList<>(tiles);
            this.elapsed = 0.0;
            this.duration = 0.45;
            this.debris = new ArrayList<>();

            double cx = center.getX() * tileSize + tileSize / 2.0;
            double cy = center.getY() * tileSize + tileSize / 2.0;
            Color[] palette = {
                new Color(250, 204, 21),
                new Color(56, 189, 248),
                new Color(244, 63, 94),
                new Color(255, 255, 255)
            };
            for (int i = 0; i < 22; i++) {
                double angle = (Math.PI * 2.0 * i) / 22.0;
                double speed = 48.0 + (i % 4) * 36.0;
                debris.add(new PixelDebris(
                        cx,
                        cy,
                        Math.cos(angle) * speed,
                        Math.sin(angle) * speed,
                        4 + (i % 3) * 2,
                        palette[i % palette.length]
                ));
            }
        }
    }

    private final GameWindow window;
    private int tileSize = 50;
    private int hudHeight = 64;

    private char[][] mapGrid;
    private int playerX = 1;
    private int playerY = 1;
    private int player2X = -1;
    private int player2Y = -1;
    private int lives = 3;
    private int maxLives = 3;
    private int p2Lives = -1;
    private int p2MaxLives = 0;
    private int score = 0;
    private int lastTrackedScore = 0;
    private int highScore = 0;
    private int stage = 1;
    private int remainingTime = 300;
    private String selectedBombType = "NORMAL";
    private String lastAnnouncedBomb = "NORMAL";
    private double bombSwitchBannerTimer = 0.0;
    private int currentBlastRange = 2;

    private String p2SelectedBombType = "NORMAL";
    private String p2LastAnnouncedBomb = "NORMAL";
    private double p2BombSwitchBannerTimer = 0.0;
    private int p2BlastRange = 2;

    private boolean paused = false;
    private boolean won = false;
    private boolean lost = false;

    private String currentMapPath = "config/blue_resort.txt";
    private int currentPlayerCount = 1;

    private long lastNanoTime = System.nanoTime();
    private double uiTimeSec = 0.0;
    private double screenShakeTimer = 0.0;
    private int overlaySelectedIndex = 0;
    private Rectangle[] overlayButtons = new Rectangle[3];

    private final Map<Integer, EntityAnimationState> playerAnims = new HashMap<>();
    private final Map<Integer, Double> playerRenderX = new HashMap<>();
    private final Map<Integer, Double> playerRenderY = new HashMap<>();
    private final Map<Integer, Integer> playerLastLives = new HashMap<>();

    private final Map<Integer, EntityAnimationState> enemyAnims = new HashMap<>();
    private final Map<Integer, Double> enemyRenderX = new HashMap<>();
    private final Map<Integer, Double> enemyRenderY = new HashMap<>();

    private final Map<String, Boolean> switchToggledStates = new HashMap<>();
    private final Set<String> switchOccupiedKeys = new HashSet<>();

    private final Map<String, BombType> trackedBombTypes = new HashMap<>();
    private final Map<String, Integer> trackedBombRanges = new HashMap<>();
    private final Set<String> activeExplosionKeys = new HashSet<>();
    private final List<VisualExplosion> visualExplosions = new ArrayList<>();
    private final List<FloatingPopup> floatingPopups = new ArrayList<>();
    private final List<AmbientBubble> ambientBubbles = new ArrayList<>();

    private List<Player> playersList = new ArrayList<>();
    private List<Enemy> enemies = new ArrayList<>();
    private List<Bomb> activeBombs = new ArrayList<>();
    private List<Position> activeExplosions = new ArrayList<>();
    private Timer refreshTimer;

    public GamePanel(GameWindow window) {
        this.window = window;
        setPreferredSize(new Dimension(14 * tileSize, 10 * tileSize + hudHeight));
        setBackground(new Color(10, 20, 44));
        setFocusable(true);
        initDefaultBlueResortMap();
        initAmbientBubbles();
        registerOverlayListeners();
        startRenderLoop();
    }

    private void initAmbientBubbles() {
        ambientBubbles.clear();
        int mapW = 14 * tileSize;
        int mapH = 10 * tileSize;
        for (int i = 0; i < 16; i++) {
            double bx = 40 + ((i * 89) % (mapW - 80));
            double by = 40 + ((i * 67) % (mapH - 80));
            double spd = 14.0 + (i % 4) * 5.0;
            int sz = (i % 3 == 0) ? 4 : 2;
            ambientBubbles.add(new AmbientBubble(bx, by, spd, i * 0.9, sz));
        }
    }

    private void registerOverlayListeners() {
        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (!isOverlayActive()) {
                    setCursor(Cursor.getDefaultCursor());
                    return;
                }
                Point p = new Point(e.getX(), e.getY() - hudHeight);
                int count = getActiveOverlayButtonCount();
                boolean hovering = false;
                for (int i = 0; i < count; i++) {
                    if (overlayButtons[i] != null && overlayButtons[i].contains(p)) {
                        overlaySelectedIndex = i;
                        hovering = true;
                        break;
                    }
                }
                setCursor(hovering ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (!isOverlayActive()) return;
                Point p = new Point(e.getX(), e.getY() - hudHeight);
                int count = getActiveOverlayButtonCount();
                for (int i = 0; i < count; i++) {
                    if (overlayButtons[i] != null && overlayButtons[i].contains(p)) {
                        overlaySelectedIndex = i;
                        executeOverlayAction(i);
                        break;
                    }
                }
            }
        };
        addMouseMotionListener(mouseHandler);
        addMouseListener(mouseHandler);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (!isOverlayActive()) return;
                int count = getActiveOverlayButtonCount();
                int code = e.getKeyCode();
                if (code == KeyEvent.VK_UP || code == KeyEvent.VK_W || code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A) {
                    overlaySelectedIndex = (overlaySelectedIndex - 1 + count) % count;
                    repaint();
                } else if (code == KeyEvent.VK_DOWN || code == KeyEvent.VK_S || code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D) {
                    overlaySelectedIndex = (overlaySelectedIndex + 1) % count;
                    repaint();
                } else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
                    executeOverlayAction(overlaySelectedIndex);
                } else if (code == KeyEvent.VK_ESCAPE && (lost || lives <= 0 || won)) {
                    returnToMainMenu();
                }
            }
        });
    }

    private boolean isOverlayActive() {
        return paused || won || lost || lives <= 0;
    }

    private int getActiveOverlayButtonCount() {
        if (won || lost || lives <= 0) {
            return 2;
        }
        return 3;
    }

    private void executeOverlayAction(int index) {
        if (lost || lives <= 0) {
            if (index == 0) {
                restartCurrentSession(false);
            } else {
                returnToMainMenu();
            }
            return;
        }

        if (won) {
            if (index == 0) {
                restartCurrentSession(true);
            } else {
                returnToMainMenu();
            }
            return;
        }

        if (paused) {
            if (index == 0) {
                resumeGame();
            } else if (index == 1) {
                restartCurrentSession(false);
            } else {
                returnToMainMenu();
            }
        }
    }

    private void resumeGame() {
        this.paused = false;
        setCursor(Cursor.getDefaultCursor());
        requestFocusInWindow();
        repaint();
    }

    private void restartCurrentSession(boolean advanceStage) {
        if (advanceStage) {
            stage++;
        } else {
            stage = 1;
        }
        resetAnimationState();
        this.paused = false;
        this.won = false;
        this.lost = false;
        setCursor(Cursor.getDefaultCursor());
        try {
            Game game = Game.getInstance();
            if (game != null) {
                game.initialize(currentMapPath, currentPlayerCount);
                game.start();
            }
        } catch (Exception ignored) {
        }
        requestFocusInWindow();
        repaint();
    }

    private void returnToMainMenu() {
        this.paused = false;
        this.won = false;
        this.lost = false;
        resetAnimationState();
        setCursor(Cursor.getDefaultCursor());
        if (window != null) {
            window.switchPanel("MENU");
        }
    }

    public void setSessionConfig(String mapPath, int playerCount) {
        if (mapPath != null && !mapPath.isEmpty()) {
            this.currentMapPath = mapPath;
        }
        this.currentPlayerCount = Math.max(1, playerCount);
        this.stage = 1;
        this.won = false;
        this.lost = false;
        resetAnimationState();
    }

    public void resetAnimationState() {
        playerAnims.clear();
        playerRenderX.clear();
        playerRenderY.clear();
        playerLastLives.clear();
        enemyAnims.clear();
        enemyRenderX.clear();
        enemyRenderY.clear();
        switchToggledStates.clear();
        switchOccupiedKeys.clear();
        trackedBombTypes.clear();
        trackedBombRanges.clear();
        activeExplosionKeys.clear();
        visualExplosions.clear();
        floatingPopups.clear();
        lastTrackedScore = 0;
        p2Lives = -1;
        p2MaxLives = 0;
        screenShakeTimer = 0.0;
        bombSwitchBannerTimer = 0.0;
        p2BombSwitchBannerTimer = 0.0;
        overlaySelectedIndex = 0;
    }

    private void startRenderLoop() {
        refreshTimer = new Timer(16, e -> {
            long now = System.nanoTime();
            double dt = Math.min(0.05, Math.max(0.001, (now - lastNanoTime) / 1_000_000_000.0));
            lastNanoTime = now;

            if (!isShowing()) return;

            uiTimeSec += dt;
            if (screenShakeTimer > 0.0) {
                screenShakeTimer = Math.max(0.0, screenShakeTimer - dt);
            }
            if (bombSwitchBannerTimer > 0.0) {
                bombSwitchBannerTimer = Math.max(0.0, bombSwitchBannerTimer - dt);
            }
            if (p2BombSwitchBannerTimer > 0.0) {
                p2BombSwitchBannerTimer = Math.max(0.0, p2BombSwitchBannerTimer - dt);
            }

            syncFromGame(dt);
            updateVisualEffects(dt);
            repaint();
        });
        refreshTimer.start();
    }

    private void updateVisualEffects(double dt) {
        Iterator<VisualExplosion> it = visualExplosions.iterator();
        while (it.hasNext()) {
            VisualExplosion ve = it.next();
            ve.elapsed += dt;
            for (PixelDebris sp : ve.debris) {
                sp.x += sp.vx * dt;
                sp.y += sp.vy * dt;
                sp.vx *= 0.93;
                sp.vy *= 0.93;
            }
            if (ve.elapsed >= ve.duration) {
                it.remove();
            }
        }

        Iterator<FloatingPopup> pit = floatingPopups.iterator();
        while (pit.hasNext()) {
            FloatingPopup fp = pit.next();
            fp.elapsed += dt;
            fp.y -= 28.0 * dt;
            if (fp.elapsed >= fp.duration) {
                pit.remove();
            }
        }

        int mapH = (mapGrid != null ? mapGrid.length : 10) * tileSize;
        for (AmbientBubble ab : ambientBubbles) {
            ab.y -= ab.speedY * dt;
            if (ab.y < 24) {
                ab.y = mapH - 24;
            }
        }
    }

    public void syncFromGame() {
        syncFromGame(0.016);
    }

    private void syncFromGame(double dt) {
        try {
            Game game = Game.getInstance();
            if (game == null) return;

            GameMap map = game.getMap();
            if (map != null) {
                int h = map.getHeight();
                int w = map.getWidth();
                if (mapGrid == null || mapGrid.length != h || mapGrid[0].length != w) {
                    mapGrid = new char[h][w];
                }
                for (int r = 0; r < h; r++) {
                    for (int c = 0; c < w; c++) {
                        char sym = map.getSymbolAt(new Position(c, r));
                        mapGrid[r][c] = (sym == 'P' || sym == 'E' || sym == 'B') ? '.' : sym;
                    }
                }
            }

            double playerLerp = 1.0 - Math.exp(-22.0 * dt);
            List<Player> players = game.getPlayers();
            this.playersList = (players != null) ? new ArrayList<>(players) : new ArrayList<>();
            boolean anyAlive = false;
            Set<String> currentOccupiedSwitches = new HashSet<>();

            for (int i = 0; i < this.playersList.size(); i++) {
                Player p = this.playersList.get(i);
                if (p == null || p.getPosition() == null) continue;
                if (p.getLives() > 0) {
                    anyAlive = true;
                    int tx = p.getPosition().getX();
                    int ty = p.getPosition().getY();
                    if (mapGrid != null && ty >= 0 && ty < mapGrid.length && tx >= 0 && tx < mapGrid[0].length && mapGrid[ty][tx] == 'S') {
                        String sKey = tx + "," + ty;
                        currentOccupiedSwitches.add(sKey);
                        if (!switchOccupiedKeys.contains(sKey)) {
                            boolean curState = switchToggledStates.getOrDefault(sKey, false);
                            switchToggledStates.put(sKey, !curState);
                        }
                    }
                }

                double targetX = p.getPosition().getX() * tileSize;
                double targetY = p.getPosition().getY() * tileSize;
                double rx = playerRenderX.getOrDefault(i, targetX);
                double ry = playerRenderY.getOrDefault(i, targetY);

                double dx = targetX - rx;
                double dy = targetY - ry;
                if (Math.hypot(dx, dy) > tileSize * 2.5) {
                    rx = targetX;
                    ry = targetY;
                    dx = 0;
                    dy = 0;
                } else {
                    rx += dx * playerLerp;
                    ry += dy * playerLerp;
                    if (Math.abs(targetX - rx) < 0.4) rx = targetX;
                    if (Math.abs(targetY - ry) < 0.4) ry = targetY;
                }
                playerRenderX.put(i, rx);
                playerRenderY.put(i, ry);

                EntityAnimationState anim = playerAnims.computeIfAbsent(i, k -> new EntityAnimationState());
                int curLives = p.getLives();
                Integer prevLives = playerLastLives.put(i, curLives);
                if (prevLives != null && curLives < prevLives) {
                    anim.triggerHurt();
                    floatingPopups.add(new FloatingPopup(rx + tileSize / 2.0, ry - 4, "-1 HP", new Color(244, 63, 94)));
                }
                anim.update(dt, dx, dy);
            }

            switchOccupiedKeys.clear();
            switchOccupiedKeys.addAll(currentOccupiedSwitches);

            if (!this.playersList.isEmpty()) {
                Player p1 = this.playersList.get(0);
                if (p1 != null && p1.getPosition() != null) {
                    this.playerX = p1.getPosition().getX();
                    this.playerY = p1.getPosition().getY();
                    this.lives = p1.getLives();
                    this.maxLives = Math.max(this.maxLives, this.lives);
                    if (p1.getSelectedBombType() != null) {
                        String newType = p1.getSelectedBombType().name();
                        this.selectedBombType = newType;
                        this.currentBlastRange = (p1.getSelectedBombType() == BombType.PUMPED) ? 4 : 2;
                        if (!newType.equals(this.lastAnnouncedBomb)) {
                            this.lastAnnouncedBomb = newType;
                            this.bombSwitchBannerTimer = 1.4;
                        }
                    }
                }
                if (this.playersList.size() > 1 && this.playersList.get(1) != null && this.playersList.get(1).getPosition() != null) {
                    Player p2 = this.playersList.get(1);
                    this.player2X = p2.getPosition().getX();
                    this.player2Y = p2.getPosition().getY();
                    this.p2Lives = p2.getLives();
                    this.p2MaxLives = Math.max(this.p2MaxLives, Math.max(3, this.p2Lives));
                    if (p2.getSelectedBombType() != null) {
                        String newP2Type = p2.getSelectedBombType().name();
                        this.p2SelectedBombType = newP2Type;
                        this.p2BlastRange = (p2.getSelectedBombType() == BombType.PUMPED) ? 4 : 2;
                        if (!newP2Type.equals(this.p2LastAnnouncedBomb)) {
                            this.p2LastAnnouncedBomb = newP2Type;
                            this.p2BombSwitchBannerTimer = 1.4;
                        }
                    }
                } else {
                    this.player2X = -1;
                    this.player2Y = -1;
                    this.p2Lives = -1;
                    this.p2MaxLives = 0;
                }
                if (!anyAlive && !this.lost) {
                    this.lost = true;
                    this.overlaySelectedIndex = 0;
                }
            }

            int newScore = game.getScore();
            if (newScore > this.lastTrackedScore && this.lastTrackedScore >= 0) {
                int delta = newScore - this.lastTrackedScore;
                double px = playerRenderX.getOrDefault(0, (double) playerX * tileSize) + tileSize / 2.0;
                double py = playerRenderY.getOrDefault(0, (double) playerY * tileSize) - 6;
                floatingPopups.add(new FloatingPopup(px, py, "+" + delta, new Color(250, 204, 21)));
            }
            this.score = newScore;
            this.lastTrackedScore = newScore;
            if (this.score > this.highScore) {
                this.highScore = this.score;
            }

            this.remainingTime = game.getTimer();
            if (this.remainingTime <= 0 && !this.won && !this.lost) {
                this.lost = true;
                this.overlaySelectedIndex = 0;
            }

            List<Bomb> bombs = game.getBombs();
            this.activeBombs = (bombs != null) ? new ArrayList<>(bombs) : new ArrayList<>();
            Map<String, BombType> currentTypes = new HashMap<>();
            Map<String, Integer> currentRanges = new HashMap<>();

            for (Bomb b : this.activeBombs) {
                if (b == null || b.getPosition() == null) continue;
                String key = b.getPosition().getX() + "," + b.getPosition().getY();
                BombType bt = (b.getType() != null) ? b.getType() : BombType.NORMAL;
                int range = (bt == BombType.PUMPED) ? 4 : 2;
                currentTypes.put(key, bt);
                currentRanges.put(key, range);
                if (!trackedBombTypes.containsKey(key)) {
                    triggerNearestPlayerBombAnim(b.getPosition().getX(), b.getPosition().getY());
                }
            }

            List<Explosion> exps = game.getExplosions();
            List<Position> expPositions = new ArrayList<>();
            Set<String> currentExpKeys = new HashSet<>();

            if (exps != null) {
                for (Explosion exp : exps) {
                    if (exp == null || !exp.isActive() || exp.getPosition() == null) continue;
                    Position c = exp.getPosition();
                    String eKey = c.getX() + "," + c.getY();
                    currentExpKeys.add(eKey);
                    List<Position> blastTiles = computeExplosionTiles(exp);
                    expPositions.addAll(blastTiles);

                    if (!activeExplosionKeys.contains(eKey)) {
                        spawnVisualExplosion(c, blastTiles);
                    }
                }
            }

            for (Map.Entry<String, Integer> oldBomb : trackedBombRanges.entrySet()) {
                if (!currentRanges.containsKey(oldBomb.getKey()) && !currentExpKeys.contains(oldBomb.getKey())) {
                    String[] parts = oldBomb.getKey().split(",");
                    int bx = Integer.parseInt(parts[0]);
                    int by = Integer.parseInt(parts[1]);
                    Position center = new Position(bx, by);
                    List<Position> fallbackTiles = computeFallbackBlastTiles(center, oldBomb.getValue());
                    spawnVisualExplosion(center, fallbackTiles);
                }
            }

            trackedBombTypes.clear();
            trackedBombTypes.putAll(currentTypes);
            trackedBombRanges.clear();
            trackedBombRanges.putAll(currentRanges);
            activeExplosionKeys.clear();
            activeExplosionKeys.addAll(currentExpKeys);
            this.activeExplosions = expPositions;

            double enemyLerp = 1.0 - Math.exp(-16.0 * dt);
            List<Enemy> currentEnemies = game.getEnemies();
            this.enemies = (currentEnemies != null) ? new ArrayList<>(currentEnemies) : new ArrayList<>();
            boolean allEnemiesDefeated = true;

            for (int i = 0; i < this.enemies.size(); i++) {
                Enemy en = this.enemies.get(i);
                if (en == null || en.isDefeated() || en.getPosition() == null) continue;
                allEnemiesDefeated = false;

                double targetX = en.getPosition().getX() * tileSize;
                double targetY = en.getPosition().getY() * tileSize;
                double rx = enemyRenderX.getOrDefault(i, targetX);
                double ry = enemyRenderY.getOrDefault(i, targetY);

                double dx = targetX - rx;
                double dy = targetY - ry;
                if (Math.hypot(dx, dy) > tileSize * 2.5) {
                    rx = targetX;
                    ry = targetY;
                    dx = 0;
                    dy = 0;
                } else {
                    rx += dx * enemyLerp;
                    ry += dy * enemyLerp;
                    if (Math.abs(targetX - rx) < 0.4) rx = targetX;
                    if (Math.abs(targetY - ry) < 0.4) ry = targetY;
                }
                enemyRenderX.put(i, rx);
                enemyRenderY.put(i, ry);

                EntityAnimationState anim = enemyAnims.computeIfAbsent(i, k -> new EntityAnimationState());
                if (en instanceof BossEnemy) {
                    BossEnemy boss = (BossEnemy) en;
                    if (!boss.getWarningTiles().isEmpty() || !boss.getActiveAttackTiles().isEmpty()) {
                        anim.triggerPlaceBomb();
                    }
                }
                anim.update(dt, dx, dy);
            }

            syncGameEndState(game, allEnemiesDefeated);
        } catch (Exception ignored) {
        }
    }

    private void syncGameEndState(Game game, boolean allEnemiesDefeated) {
        try {
            Method m = game.getClass().getMethod("getGameState");
            Object st = m.invoke(game);
            if (st != null) {
                String name = st.toString().toUpperCase();
                if (name.contains("WIN") || name.contains("VICTORY")) {
                    if (!this.won) {
                        this.won = true;
                        this.overlaySelectedIndex = 0;
                    }
                    return;
                }
                if (name.contains("LOSE") || name.contains("OVER") || name.contains("DEAD")) {
                    if (!this.lost) {
                        this.lost = true;
                        this.overlaySelectedIndex = 0;
                    }
                    return;
                }
            }
        } catch (Exception ignored) {
        }

        if (!this.won && !this.lost && allEnemiesDefeated && mapGrid != null
                && playerY >= 0 && playerY < mapGrid.length
                && playerX >= 0 && playerX < mapGrid[0].length
                && mapGrid[playerY][playerX] == 'X') {
            this.won = true;
            this.overlaySelectedIndex = 0;
        }
    }

    private void spawnVisualExplosion(Position center, List<Position> tiles) {
        visualExplosions.add(new VisualExplosion(center, tiles, tileSize));
        screenShakeTimer = 0.22;
    }

    private void triggerNearestPlayerBombAnim(int bombTileX, int bombTileY) {
        int bestIdx = -1;
        double bestDist = Double.MAX_VALUE;
        for (int i = 0; i < playersList.size(); i++) {
            Player p = playersList.get(i);
            if (p == null || p.getPosition() == null) continue;
            double d = Math.hypot(p.getPosition().getX() - bombTileX, p.getPosition().getY() - bombTileY);
            if (d < bestDist) {
                bestDist = d;
                bestIdx = i;
            }
        }
        if (bestIdx >= 0) {
            EntityAnimationState anim = playerAnims.computeIfAbsent(bestIdx, k -> new EntityAnimationState());
            anim.triggerPlaceBomb();
        }
    }

    private List<Position> computeExplosionTiles(Explosion exp) {
        Position center = exp.getPosition();
        if (center == null) return new ArrayList<>();
        return computeFallbackBlastTiles(center, exp.getBlastRange());
    }

    private List<Position> computeFallbackBlastTiles(Position center, int range) {
        List<Position> tiles = new ArrayList<>();
        if (center == null) return tiles;
        tiles.add(center);

        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] d : dirs) {
            for (int i = 1; i <= range; i++) {
                int nx = center.getX() + d[0] * i;
                int ny = center.getY() + d[1] * i;
                if (ny < 0 || ny >= mapGrid.length || nx < 0 || nx >= mapGrid[0].length) break;
                char tile = mapGrid[ny][nx];
                if (tile == '#' || tile == 'R' || tile == 'G') break;
                tiles.add(new Position(nx, ny));
                if (tile == 'D') break;
            }
        }
        return tiles;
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
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        ArcadeGuiRenderer.drawHud(
                g2d,
                getWidth(),
                score,
                highScore,
                lives,
                maxLives,
                p2Lives,
                p2MaxLives,
                stage,
                remainingTime,
                selectedBombType,
                currentBlastRange,
                p2SelectedBombType,
                p2BlastRange,
                uiTimeSec
        );

        g2d.translate(0, hudHeight);
        int mapH = 10 * tileSize;
        int mapW = getWidth();

        int shakeX = 0;
        int shakeY = 0;
        if (screenShakeTimer > 0.0) {
            double mag = (screenShakeTimer / 0.22) * 4.0;
            shakeX = (int) Math.round(Math.sin(uiTimeSec * 75.0) * mag);
            shakeY = (int) Math.round(Math.cos(uiTimeSec * 85.0) * mag);
        }

        g2d.translate(shakeX, shakeY);
        drawMap(g2d);
        drawAmbientBubbles(g2d);
        drawEntities(g2d);
        drawVisualExplosions(g2d);
        drawFloatingPopups(g2d);
        g2d.translate(-shakeX, -shakeY);

        drawBossBar(g2d);

        if (lost || lives <= 0) {
            ArcadeGuiRenderer.drawDeathScreen(
                    g2d,
                    mapW,
                    mapH,
                    uiTimeSec,
                    score,
                    highScore,
                    stage,
                    overlaySelectedIndex,
                    overlayButtons
            );
        } else if (won) {
            int timeBonus = Math.max(0, remainingTime) * 5;
            ArcadeGuiRenderer.drawVictoryScreen(
                    g2d,
                    mapW,
                    mapH,
                    uiTimeSec,
                    score,
                    timeBonus,
                    stage,
                    overlaySelectedIndex,
                    overlayButtons
            );
        } else if (paused) {
            ArcadeGuiRenderer.drawPauseScreen(
                    g2d,
                    mapW,
                    mapH,
                    uiTimeSec,
                    overlaySelectedIndex,
                    overlayButtons
            );
        }
    }

    private void drawMap(Graphics2D g) {
        int tileFrame = ((int) (uiTimeSec * 5)) % 4;
        int itemFrame = ((int) (uiTimeSec * 8)) % 6;

        for (int row = 0; row < mapGrid.length; row++) {
            for (int col = 0; col < mapGrid[row].length; col++) {
                char tile = mapGrid[row][col];
                int px = col * tileSize;
                int py = row * tileSize;

                if (tile == 'S') {
                    boolean active = switchToggledStates.getOrDefault(col + "," + row, false);
                    BufferedImage swImg = Sprite128Renderer.getSwitchPlankSprite(active, tileFrame);
                    g.drawImage(swImg, px, py, tileSize, tileSize, null);
                } else {
                    BufferedImage tileImg = Sprite128Renderer.getTileSprite(tile, tileFrame);
                    g.drawImage(tileImg, px, py, tileSize, tileSize, null);
                }

                if (row > 0 && isFloorLikeTile(tile)) {
                    char above = mapGrid[row - 1][col];
                    if (above == '#' || above == 'D' || above == 'R') {
                        g.setColor(new Color(6, 14, 32, 95));
                        g.fillRect(px, py, tileSize, 8);
                    }
                }

                if (tile == 'r') {
                    BufferedImage rmImg = Sprite128Renderer.getRemoteCollectibleSprite(itemFrame);
                    g.drawImage(rmImg, px, py, tileSize, tileSize, null);
                } else if (tile == '+' || tile == 'f' || tile == 's' || tile == 'h' || tile == 'k') {
                    drawPowerUpBadge(g, px, py, tile);
                }
            }
        }
    }

    private boolean isFloorLikeTile(char t) {
        return t == '.' || t == 'W' || t == 'S' || t == 'X' || t == '+' || t == 'f' || t == 's' || t == 'r' || t == 'h' || t == 'k';
    }

    private void drawAmbientBubbles(Graphics2D g) {
        for (AmbientBubble ab : ambientBubbles) {
            int bx = (int) Math.round(ab.x + Math.sin(uiTimeSec * 2.4 + ab.wobblePhase) * 6.0);
            int by = (int) Math.round(ab.y);
            g.setColor(new Color(186, 230, 253, 85));
            g.fillRect(bx, by, ab.size, ab.size);
        }
    }

    private void drawPowerUpBadge(Graphics2D g, int px, int py, char symbol) {
        Color fill;
        String text;
        switch (symbol) {
            case '+': fill = new Color(14, 165, 233); text = "+B"; break;
            case 'f': fill = new Color(244, 63, 94); text = "F+"; break;
            case 's': fill = new Color(250, 204, 21); text = "S+"; break;
            case 'h': fill = new Color(236, 72, 153); text = "HP"; break;
            case 'k': fill = new Color(16, 185, 129); text = "SH"; break;
            default: return;
        }
        int bob = (int) Math.round(Math.sin(uiTimeSec * 6.0) * 3.0);
        int x = px + 10;
        int y = py + 10 + bob;
        int s = tileSize - 20;
        ArcadeGuiRenderer.drawPixelBox(g, x, y, s, s, fill, Color.WHITE);
        PixelFontRenderer.drawCenteredText(g, text, x + s / 2, y + s / 2 - 4, 2, Color.WHITE, new Color(8, 14, 28));
    }

    private void drawEntities(Graphics2D g) {
        int bombFrame = ((int) (uiTimeSec * 12)) % 6;

        for (Bomb bomb : activeBombs) {
            if (bomb == null || bomb.getPosition() == null) continue;
            int bx = bomb.getPosition().getX() * tileSize;
            int by = bomb.getPosition().getY() * tileSize;
            BombType bombType = (bomb.getType() != null) ? bomb.getType() : BombType.NORMAL;

            int pulsePad = ((int) (uiTimeSec * 10) % 2 == 0) ? 4 : 7;
            Color ringColor = (bombType == BombType.PUMPED)
                    ? new Color(168, 85, 247, 175)
                    : (bombType == BombType.REMOTE ? new Color(244, 63, 94, 185) : new Color(56, 189, 248, 160));
            g.setColor(ringColor);
            g.drawRect(bx + pulsePad, by + pulsePad, tileSize - pulsePad * 2, tileSize - pulsePad * 2);

            BufferedImage bombSprite = Sprite128Renderer.getBombSprite(bombType, bombFrame);
            int bSize = (bombType == BombType.PUMPED) ? (int) (tileSize * 1.22) : (int) (tileSize * 1.10);
            int offset = (tileSize - bSize) / 2;
            g.drawImage(bombSprite, bx + offset, by + offset - 2, bSize, bSize, null);
        }

        List<RenderActor> actors = new ArrayList<>();
        int spriteDrawSize = (int) (tileSize * 1.24);
        int xOffset = (tileSize - spriteDrawSize) / 2;
        int yOffset = tileSize - spriteDrawSize + 3;

        Sprite128Renderer.CharacterType[] enemyCycle = {
            Sprite128Renderer.CharacterType.ENEMY_PATROL,
            Sprite128Renderer.CharacterType.ENEMY_SPEEDSTER,
            Sprite128Renderer.CharacterType.ENEMY_TANK,
            Sprite128Renderer.CharacterType.ENEMY_PHANTOM
        };

        for (int idx = 0; idx < enemies.size(); idx++) {
            final int eIdx = idx;
            Enemy enemy = enemies.get(eIdx);
            if (enemy == null || enemy.isDefeated() || enemy.getPosition() == null) continue;

            final double rx = enemyRenderX.getOrDefault(eIdx, (double) enemy.getPosition().getX() * tileSize);
            final double ry = enemyRenderY.getOrDefault(eIdx, (double) enemy.getPosition().getY() * tileSize);
            final EntityAnimationState anim = enemyAnims.computeIfAbsent(eIdx, k -> new EntityAnimationState());

            if (enemy instanceof BossEnemy) {
                final BossEnemy boss = (BossEnemy) enemy;
                for (Position wt : boss.getWarningTiles()) {
                    int wx = wt.getX() * tileSize;
                    int wy = wt.getY() * tileSize;
                    g.setColor(new Color(249, 115, 22, 165));
                    g.fillRect(wx + 3, wy + 3, tileSize - 6, tileSize - 6);
                    PixelFontRenderer.drawCenteredText(g, "!", wx + tileSize / 2, wy + tileSize / 2 - 10, 3, new Color(244, 63, 94), new Color(8, 14, 28));
                }
                for (Position at : boss.getActiveAttackTiles()) {
                    int ax = at.getX() * tileSize;
                    int ay = at.getY() * tileSize;
                    g.setColor(new Color(2, 132, 199, 200));
                    g.fillRect(ax + 2, ay + 2, tileSize - 4, tileSize - 4);
                    g.setColor(new Color(186, 230, 253));
                    g.drawRect(ax + 4, ay + 4, tileSize - 8, tileSize - 8);
                }

                actors.add(new RenderActor(ry + tileSize, () -> {
                    int bx = (int) Math.round(rx);
                    int by = (int) Math.round(ry);
                    int bossSize = (int) (tileSize * 1.44);
                    int bOffX = (tileSize - bossSize) / 2;
                    int bOffY = tileSize - bossSize + 4;

                    if (boss.isVulnerable()) {
                        g.setColor(new Color(56, 189, 248, 140));
                        g.fillRect(bx - 2, by - 2, tileSize + 4, tileSize + 4);
                    }
                    BufferedImage bossSprite = anim.getSprite(Sprite128Renderer.CharacterType.BOSS_LEVIATHAN);
                    g.drawImage(bossSprite, bx + bOffX, by + bOffY, bossSize, bossSize, null);
                }));
            } else {
                final Sprite128Renderer.CharacterType eType = resolveEnemyType(enemy, eIdx, enemyCycle);
                actors.add(new RenderActor(ry + tileSize, () -> {
                    int ex = (int) Math.round(rx);
                    int ey = (int) Math.round(ry);
                    BufferedImage eSprite = anim.getSprite(eType);
                    g.drawImage(eSprite, ex + xOffset, ey + yOffset, spriteDrawSize, spriteDrawSize, null);
                }));
            }
        }

        if (!playersList.isEmpty()) {
            for (int i = 0; i < playersList.size(); i++) {
                final int pIdx = i;
                Player p = playersList.get(pIdx);
                if (p == null || p.getLives() <= 0 || p.getPosition() == null) continue;

                final double rx = playerRenderX.getOrDefault(pIdx, (double) p.getPosition().getX() * tileSize);
                final double ry = playerRenderY.getOrDefault(pIdx, (double) p.getPosition().getY() * tileSize);
                final EntityAnimationState anim = playerAnims.computeIfAbsent(pIdx, k -> new EntityAnimationState());
                final Sprite128Renderer.CharacterType pType = (pIdx == 0)
                        ? Sprite128Renderer.CharacterType.PLAYER
                        : Sprite128Renderer.CharacterType.PLAYER_COOP;

                actors.add(new RenderActor(ry + tileSize, () -> {
                    int px = (int) Math.round(rx);
                    int py = (int) Math.round(ry);

                    Color floorMarker = (pIdx == 0) ? new Color(56, 189, 248, 120) : new Color(16, 185, 129, 120);
                    g.setColor(floorMarker);
                    g.drawRect(px + 6, py + 6, tileSize - 12, tileSize - 12);

                    BufferedImage pSprite = anim.getSprite(pType);
                    g.drawImage(pSprite, px + xOffset, py + yOffset, spriteDrawSize, spriteDrawSize, null);

                    boolean showBanner = (pIdx == 0 && bombSwitchBannerTimer > 0.0)
                            || (pIdx == 1 && p2BombSwitchBannerTimer > 0.0);
                    if (showBanner) {
                        String bName = (pIdx == 0) ? selectedBombType : p2SelectedBombType;
                        Color tagCol = "PUMPED".equals(bName) ? new Color(168, 85, 247)
                                : ("REMOTE".equals(bName) ? new Color(244, 63, 94) : new Color(56, 189, 248));
                        PixelFontRenderer.drawCenteredText(
                                g,
                                bName,
                                px + tileSize / 2,
                                py + yOffset - 10,
                                1,
                                tagCol,
                                new Color(8, 14, 28)
                        );
                    } else if (playersList.size() > 1) {
                        String bName = (pIdx == 0) ? selectedBombType : p2SelectedBombType;
                        String shortB = bName.length() > 3 ? bName.substring(0, 3) : bName;
                        String tag = "P" + (pIdx + 1) + ":" + shortB;
                        PixelFontRenderer.drawCenteredText(
                                g,
                                tag,
                                px + tileSize / 2,
                                py + yOffset - 8,
                                1,
                                pIdx == 0 ? new Color(250, 204, 21) : new Color(110, 231, 183),
                                new Color(8, 14, 28)
                        );
                    }
                }));
            }
        } else {
            final int px = playerX * tileSize;
            final int py = playerY * tileSize;
            final EntityAnimationState anim = playerAnims.computeIfAbsent(0, k -> new EntityAnimationState());
            actors.add(new RenderActor(py + tileSize, () -> {
                BufferedImage pSprite = anim.getSprite(Sprite128Renderer.CharacterType.PLAYER);
                g.drawImage(pSprite, px + xOffset, py + yOffset, spriteDrawSize, spriteDrawSize, null);
            }));

            if (player2X >= 0 && player2Y >= 0) {
                final int p2x = player2X * tileSize;
                final int p2y = player2Y * tileSize;
                final EntityAnimationState anim2 = playerAnims.computeIfAbsent(1, k -> new EntityAnimationState());
                actors.add(new RenderActor(p2y + tileSize, () -> {
                    BufferedImage p2Sprite = anim2.getSprite(Sprite128Renderer.CharacterType.PLAYER_COOP);
                    g.drawImage(p2Sprite, p2x + xOffset, p2y + yOffset, spriteDrawSize, spriteDrawSize, null);
                }));
            }
        }

        actors.sort(Comparator.comparingDouble(a -> a.sortY));
        for (RenderActor actor : actors) {
            actor.drawTask.run();
        }
    }

    private void drawVisualExplosions(Graphics2D g) {
        int fallbackFrame = ((int) (uiTimeSec * 14)) % 6;
        for (Position exp : activeExplosions) {
            if (exp == null) continue;
            int ex = exp.getX() * tileSize;
            int ey = exp.getY() * tileSize;
            BufferedImage expImg = Sprite128Renderer.getExplosionTileSprite(fallbackFrame, false);
            g.drawImage(expImg, ex, ey, tileSize, tileSize, null);
        }

        for (VisualExplosion ve : visualExplosions) {
            double progress = Math.min(1.0, ve.elapsed / ve.duration);
            int frame = Math.min(5, (int) (progress * 6));

            for (Position tile : ve.tiles) {
                boolean isCenter = (tile.getX() == ve.center.getX() && tile.getY() == ve.center.getY());
                BufferedImage expSprite = Sprite128Renderer.getExplosionTileSprite(frame, isCenter);
                int tx = tile.getX() * tileSize;
                int ty = tile.getY() * tileSize;
                g.drawImage(expSprite, tx - 2, ty - 2, tileSize + 4, tileSize + 4, null);
            }

            double fade = 1.0 - progress;
            int pAlpha = Math.max(0, Math.min(255, (int) (240 * fade)));
            for (PixelDebris sp : ve.debris) {
                g.setColor(new Color(sp.color.getRed(), sp.color.getGreen(), sp.color.getBlue(), pAlpha));
                g.fillRect((int) Math.round(sp.x) - sp.size / 2, (int) Math.round(sp.y) - sp.size / 2, sp.size, sp.size);
            }
        }
    }

    private void drawFloatingPopups(Graphics2D g) {
        for (FloatingPopup fp : floatingPopups) {
            double fade = Math.max(0.0, 1.0 - (fp.elapsed / fp.duration));
            int alpha = Math.max(0, Math.min(255, (int) (255 * fade)));
            Color c = new Color(fp.color.getRed(), fp.color.getGreen(), fp.color.getBlue(), alpha);
            Color sh = new Color(8, 14, 28, alpha);
            PixelFontRenderer.drawCenteredText(g, fp.text, (int) Math.round(fp.x), (int) Math.round(fp.y), 2, c, sh);
        }
    }

    private Sprite128Renderer.CharacterType resolveEnemyType(
            Enemy enemy,
            int index,
            Sprite128Renderer.CharacterType[] fallbackCycle) {
        String name = enemy.getClass().getSimpleName().toLowerCase();
        if (name.contains("fast") || name.contains("speed") || name.contains("dash") || name.contains("chase")) {
            return Sprite128Renderer.CharacterType.ENEMY_SPEEDSTER;
        }
        if (name.contains("tank") || name.contains("heavy") || name.contains("armor") || name.contains("brute")) {
            return Sprite128Renderer.CharacterType.ENEMY_TANK;
        }
        if (name.contains("ghost") || name.contains("phantom") || name.contains("shadow") || name.contains("spirit")) {
            return Sprite128Renderer.CharacterType.ENEMY_PHANTOM;
        }
        return fallbackCycle[index % fallbackCycle.length];
    }

    private void drawBossBar(Graphics2D g) {
        for (Enemy enemy : enemies) {
            if (enemy instanceof BossEnemy && !enemy.isDefeated()) {
                BossEnemy boss = (BossEnemy) enemy;
                int barW = 320;
                int barH = 22;
                int bx = (getWidth() - barW) / 2;
                int by = 8;

                ArcadeGuiRenderer.drawPixelBox(g, bx, by, barW, barH, new Color(10, 20, 44), new Color(56, 189, 248));

                double ratio = Math.max(0.0, (double) boss.getHealth() / Math.max(1, boss.getMaxHealth()));
                g.setColor(boss.isVulnerable() ? new Color(56, 189, 248) : new Color(244, 63, 94));
                g.fillRect(bx + 2, by + 2, (int) ((barW - 4) * ratio), barH - 4);

                String status = boss.isVulnerable() ? "LEVIATHAN [VULNERABLE]" : "LEVIATHAN P" + boss.getCurrentPhase();
                PixelFontRenderer.drawCenteredText(
                        g,
                        status + " " + boss.getHealth() + "/" + boss.getMaxHealth(),
                        getWidth() / 2,
                        by + 7,
                        1,
                        Color.WHITE,
                        new Color(8, 14, 28)
                );
                break;
            }
        }
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
        this.overlaySelectedIndex = 0;
        repaint();
    }

    public boolean isPaused() {
        return paused;
    }

    public char[][] getMapGrid() {
        return mapGrid;
    }

    public void setMapGrid(char[][] mapGrid) {
        this.mapGrid = mapGrid;
    }

    public void setPlayerPosition(int x, int y) {
        int dx = x - this.playerX;
        int dy = y - this.playerY;
        EntityAnimationState anim = playerAnims.computeIfAbsent(0, k -> new EntityAnimationState());
        if (dx > 0) anim.setDirection(Sprite128Renderer.Direction.RIGHT);
        else if (dx < 0) anim.setDirection(Sprite128Renderer.Direction.LEFT);
        else if (dy > 0) anim.setDirection(Sprite128Renderer.Direction.DOWN);
        else if (dy < 0) anim.setDirection(Sprite128Renderer.Direction.UP);
        this.playerX = x;
        this.playerY = y;
    }

    public void setHUDData(int lives, int score, int remainingTime, String bombType) {
        this.lives = lives;
        this.score = score;
        if (score > this.highScore) {
            this.highScore = score;
        }
        this.remainingTime = remainingTime;
        if (bombType != null && !bombType.equals(this.selectedBombType)) {
            this.selectedBombType = bombType;
            this.lastAnnouncedBomb = bombType;
            this.bombSwitchBannerTimer = 1.4;
        }
    }

    public void setEnemies(List<Enemy> enemies) {
        this.enemies = enemies;
    }

    public void setActiveBombs(List<Bomb> bombs) {
        this.activeBombs = bombs;
    }

    public void setActiveExplosions(List<Position> explosions) {
        this.activeExplosions = explosions;
    }
}