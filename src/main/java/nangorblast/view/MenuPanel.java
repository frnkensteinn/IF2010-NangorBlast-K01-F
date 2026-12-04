package nangorblast.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import nangorblast.game.Game;
import nangorblast.mapmaker.MapMakerController;
import nangorblast.model.Position;
import nangorblast.model.bomb.BombType;

public class MenuPanel extends JPanel {

    private static final Color SKY_TOP = new Color(10, 24, 58);
    private static final Color SKY_MID = new Color(14, 84, 152);
    private static final Color SKY_BOTTOM = new Color(36, 154, 224);
    private static final Color OCEAN_DARK = new Color(3, 84, 138);
    private static final Color OCEAN_LIGHT = new Color(14, 165, 233);
    private static final Color SAND_GOLD = new Color(250, 204, 21);
    private static final Color SAND_SHADE = new Color(202, 138, 4);
    private static final Color AQUA_GLOW = new Color(56, 189, 248);
    private static final Color AQUA_DARK = new Color(3, 105, 161);
    private static final Color LAGOON_GREEN = new Color(16, 185, 129);
    private static final Color LAGOON_DARK = new Color(4, 120, 87);
    private static final Color VIOLET = new Color(139, 92, 246);
    private static final Color VIOLET_DARK = new Color(91, 33, 182);
    private static final Color SUN_GOLD = new Color(250, 204, 21);
    private static final Color SUN_GOLD_DARK = new Color(180, 118, 8);
    private static final Color CORAL_RED = new Color(244, 63, 94);
    private static final Color CORAL_DARK = new Color(159, 18, 57);
    private static final Color OUTLINE = new Color(8, 14, 28);

    private static final String[] MENU_LABELS = {
        "1 PLAYER (SOLO)",
        "2 PLAYERS (CO-OP)",
        "MAP MAKER",
        "HOW TO PLAY",
        "EXIT"
    };

    private static final Color[] BTN_TOP = {
        AQUA_GLOW,
        LAGOON_GREEN,
        VIOLET,
        SUN_GOLD,
        CORAL_RED
    };

    private static final Color[] BTN_BOT = {
        AQUA_DARK,
        LAGOON_DARK,
        VIOLET_DARK,
        SUN_GOLD_DARK,
        CORAL_DARK
    };

    private final GameWindow window;
    private final Rectangle[] buttonBounds = new Rectangle[MENU_LABELS.length];
    private Rectangle closeHelpBounds = new Rectangle();
    private boolean showHowToPlayOverlay = false;
    private int selectedIndex = 0;
    private long lastNanoTime = System.nanoTime();
    private double timeSec = 0.0;
    private Timer animTimer;

    public MenuPanel(GameWindow window) {
        this.window = window;
        setPreferredSize(new Dimension(700, 564));
        setFocusable(true);
        registerListeners();
        startMenuLoop();
    }

    public void renderMenu() {
        selectedIndex = 0;
        showHowToPlayOverlay = false;
        repaint();
    }

    private void startMenuLoop() {
        animTimer = new Timer(16, e -> {
            long now = System.nanoTime();
            double dt = Math.min(0.05, Math.max(0.001, (now - lastNanoTime) / 1_000_000_000.0));
            lastNanoTime = now;
            if (!isShowing()) return;
            timeSec += dt;
            repaint();
        });
        animTimer.start();
    }

    private void registerListeners() {
        MouseAdapter mouseAdapter = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (showHowToPlayOverlay) {
                    boolean hoverClose = closeHelpBounds != null && closeHelpBounds.contains(e.getPoint());
                    setCursor(hoverClose ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
                    repaint();
                    return;
                }
                boolean hovering = false;
                for (int i = 0; i < buttonBounds.length; i++) {
                    if (buttonBounds[i] != null && buttonBounds[i].contains(e.getPoint())) {
                        selectedIndex = i;
                        hovering = true;
                        break;
                    }
                }
                setCursor(hovering ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (showHowToPlayOverlay) {
                    if (closeHelpBounds != null && closeHelpBounds.contains(e.getPoint())) {
                        showHowToPlayOverlay = false;
                        repaint();
                    }
                    return;
                }
                for (int i = 0; i < buttonBounds.length; i++) {
                    if (buttonBounds[i] != null && buttonBounds[i].contains(e.getPoint())) {
                        selectedIndex = i;
                        triggerMenuOption(i);
                        break;
                    }
                }
            }
        };
        addMouseMotionListener(mouseAdapter);
        addMouseListener(mouseAdapter);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int code = e.getKeyCode();
                if (showHowToPlayOverlay) {
                    if (code == KeyEvent.VK_ESCAPE || code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
                        showHowToPlayOverlay = false;
                        repaint();
                    }
                    return;
                }
                if (code == KeyEvent.VK_UP || code == KeyEvent.VK_W) {
                    selectedIndex = (selectedIndex - 1 + MENU_LABELS.length) % MENU_LABELS.length;
                    repaint();
                } else if (code == KeyEvent.VK_DOWN || code == KeyEvent.VK_S) {
                    selectedIndex = (selectedIndex + 1) % MENU_LABELS.length;
                    repaint();
                } else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
                    triggerMenuOption(selectedIndex);
                }
            }
        });
    }

    private void triggerMenuOption(int index) {
        switch (index) {
            case 0:
                launchGame("config/blue_resort.txt", 1);
                break;
            case 1:
                launchGame("config/blue_resort.txt", 2);
                break;
            case 2:
                openMapMakerDialog();
                break;
            case 3:
                showHowToPlayOverlay = true;
                repaint();
                break;
            case 4:
                System.exit(0);
                break;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        int w = getWidth();
        int h = getHeight();

        // Pixel Sky Bands
        g2.setColor(SKY_TOP);
        g2.fillRect(0, 0, w, (int) (h * 0.35));
        g2.setColor(SKY_MID);
        g2.fillRect(0, (int) (h * 0.35), w, (int) (h * 0.25));
        g2.setColor(SKY_BOTTOM);
        g2.fillRect(0, (int) (h * 0.60), w, (int) (h * 0.25));

        drawPixelSunAndClouds(g2, w);
        drawResortLighthouse(g2, w, h);
        drawPixelResortShoreline(g2, w, h);
        drawPixelPalmTrees(g2, w, h);
        drawResortShowcase(g2, w, h);
        drawResortTitleCard(g2, w, 24);

        int btnW = Math.min(290, w - 80);
        int btnH = 42;
        int startY = 152;
        int gap = 11;

        for (int i = 0; i < MENU_LABELS.length; i++) {
            int bx = (w - btnW) / 2;
            int by = startY + i * (btnH + gap);
            Rectangle rect = new Rectangle(bx, by, btnW, btnH);
            buttonBounds[i] = rect;
            ArcadeGuiRenderer.drawPixelButton(g2, rect, MENU_LABELS[i], BTN_TOP[i], BTN_BOT[i], i == selectedIndex && !showHowToPlayOverlay, timeSec);
        }

        boolean blinkOn = ((int) (timeSec * 3)) % 2 == 0;
        if (blinkOn) {
            PixelFontRenderer.drawCenteredText(
                    g2,
                    "TEKAN W/S + ENTER ATAU KLIK MENU",
                    w / 2,
                    h - 18,
                    1,
                    Color.WHITE,
                    OUTLINE
            );
        }

        if (showHowToPlayOverlay) {
            drawHowToPlayPixelOverlay(g2, w, h);
        }

        g2.dispose();
    }

    private void drawPixelSunAndClouds(Graphics2D g2, int w) {
        int sx = (int) (w * 0.84);
        int sy = 56;
        g2.setColor(new Color(250, 204, 21, 90));
        g2.fillRect(sx - 28, sy - 28, 56, 56);
        g2.setColor(SUN_GOLD);
        g2.fillRect(sx - 20, sy - 20, 40, 40);
        g2.setColor(Color.WHITE);
        g2.fillRect(sx - 12, sy - 12, 16, 16);

        int[][] clouds = {{50, 42, 72}, {260, 28, 96}, {500, 66, 68}};
        for (int[] c : clouds) {
            int span = w + 180;
            int cx = (int) ((c[0] + timeSec * 16) % span) - 90;
            int cy = c[1];
            int cw = c[2];
            g2.setColor(new Color(224, 242, 254, 220));
            g2.fillRect(cx, cy + 8, cw, 12);
            g2.fillRect(cx + 10, cy, cw - 20, 12);
        }

        // Burung camar pixel terbang melintas
        int gx = (int) ((timeSec * 38) % (w + 120)) - 60;
        int gy = 112 + (int) Math.round(Math.sin(timeSec * 5.0) * 6.0);
        int wing = ((int) (timeSec * 8) % 2 == 0) ? -3 : 3;
        g2.setColor(Color.WHITE);
        g2.fillRect(gx - 6, gy + wing, 5, 2);
        g2.fillRect(gx - 1, gy, 4, 2);
        g2.fillRect(gx + 3, gy + wing, 5, 2);
    }

    private void drawResortLighthouse(Graphics2D g2, int w, int h) {
        int lx = 64;
        int baseY = h - 118;

        // Sorot cahaya mercusuar berputar
        int beamSpread = (int) Math.round(Math.sin(timeSec * 2.2) * 40);
        Polygon beam = new Polygon(
                new int[]{lx + 12, lx + 170, lx + 170},
                new int[]{baseY - 76, baseY - 115 + beamSpread, baseY - 45 + beamSpread},
                3
        );
        g2.setColor(new Color(250, 204, 21, 45));
        g2.fillPolygon(beam);

        // Menara mercusuar merah-putih
        g2.setColor(OUTLINE);
        g2.fillRect(lx - 2, baseY - 82, 28, 82);
        g2.setColor(Color.WHITE);
        g2.fillRect(lx, baseY - 80, 24, 80);
        g2.setColor(CORAL_RED);
        g2.fillRect(lx, baseY - 64, 24, 16);
        g2.fillRect(lx, baseY - 32, 24, 16);
        g2.setColor(SUN_GOLD);
        g2.fillRect(lx + 4, baseY - 88, 16, 10);
        g2.setColor(CORAL_RED);
        g2.fillRect(lx + 2, baseY - 94, 20, 6);
    }

    private void drawPixelPalmTrees(Graphics2D g2, int w, int h) {
        int sandY = h - 84;
        int sway = (int) Math.round(Math.sin(timeSec * 2.5) * 3.0);

        // Pohon kelapa kanan
        int tx = w - 68;
        g2.setColor(OUTLINE);
        g2.fillRect(tx - 2, sandY - 92, 16, 92);
        g2.setColor(new Color(146, 64, 14));
        g2.fillRect(tx, sandY - 90, 12, 90);
        g2.setColor(new Color(180, 83, 9));
        g2.fillRect(tx + 2, sandY - 90, 4, 90);

        int topX = tx + 6 + sway;
        int topY = sandY - 92;
        g2.setColor(LAGOON_DARK);
        g2.fillRect(topX - 42, topY + 2, 38, 10);
        g2.fillRect(topX + 4, topY + 2, 38, 10);
        g2.setColor(LAGOON_GREEN);
        g2.fillRect(topX - 36, topY - 6, 34, 10);
        g2.fillRect(topX + 2, topY - 6, 34, 10);
        g2.fillRect(topX - 16, topY - 14, 32, 10);
    }

    private void drawPixelResortShoreline(Graphics2D g2, int w, int h) {
        int waterY = h - 118;
        int sandY = h - 84;

        g2.setColor(OCEAN_DARK);
        g2.fillRect(0, waterY, w, 36);

        int shift = ((int) (timeSec * 24)) % 32;
        g2.setColor(OCEAN_LIGHT);
        for (int x = -32; x < w + 32; x += 32) {
            g2.fillRect(x + shift, waterY + 6, 20, 4);
            g2.fillRect(x - shift + 16, waterY + 18, 22, 4);
        }

        g2.setColor(SAND_SHADE);
        g2.fillRect(0, sandY, w, h - sandY);
        g2.setColor(SAND_GOLD);
        g2.fillRect(0, sandY, w, 12);
        g2.setColor(Color.WHITE);
        g2.fillRect(0, sandY - 2, w, 4);
    }

    private void drawResortShowcase(Graphics2D g2, int w, int h) {
        int groundY = h - 78;
        int frame = ((int) (timeSec * 10)) % 6;

        BufferedImage p1 = Sprite128Renderer.getCharacterSprite(
                Sprite128Renderer.CharacterType.PLAYER,
                Sprite128Renderer.Direction.DOWN,
                Sprite128Renderer.ActionState.WALK,
                frame
        );
        BufferedImage p2 = Sprite128Renderer.getCharacterSprite(
                Sprite128Renderer.CharacterType.PLAYER_COOP,
                Sprite128Renderer.Direction.DOWN,
                Sprite128Renderer.ActionState.WALK,
                (frame + 3) % 6
        );
        BufferedImage bNorm = Sprite128Renderer.getBombSprite(BombType.NORMAL, frame);
        BufferedImage bPump = Sprite128Renderer.getBombSprite(BombType.PUMPED, frame);
        BufferedImage bRem = Sprite128Renderer.getBombSprite(BombType.REMOTE, frame);
        BufferedImage crab = Sprite128Renderer.getCharacterSprite(
                Sprite128Renderer.CharacterType.ENEMY_PATROL,
                Sprite128Renderer.Direction.LEFT,
                Sprite128Renderer.ActionState.WALK,
                frame
        );
        BufferedImage ray = Sprite128Renderer.getCharacterSprite(
                Sprite128Renderer.CharacterType.ENEMY_SPEEDSTER,
                Sprite128Renderer.Direction.LEFT,
                Sprite128Renderer.ActionState.WALK,
                frame
        );

        int size = 82;
        g2.drawImage(p1, 28, groundY - size + 6, size, size, null);
        g2.drawImage(p2, 102, groundY - size + 6, size, size, null);

        int cx = w / 2;
        g2.drawImage(bNorm, cx - 64, groundY - 40, 38, 38, null);
        g2.drawImage(bPump, cx - 22, groundY - 44, 44, 44, null);
        g2.drawImage(bRem, cx + 26, groundY - 40, 38, 38, null);

        g2.drawImage(crab, w - 188, groundY - size + 8, size, size, null);
        g2.drawImage(ray, w - 110, groundY - size + 6, size, size, null);
    }

    private void drawResortTitleCard(Graphics2D g2, int w, int y) {
        int floatY = (int) Math.round(Math.sin(timeSec * 3.0) * 3.0);
        int cardW = Math.min(540, w - 60);
        int cardH = 104;
        int cx = (w - cardW) / 2;
        int cy = y + floatY;

        ArcadeGuiRenderer.drawPixelCard(g2, cx, cy, cardW, cardH, AQUA_GLOW);

        PixelFontRenderer.drawOutlinedBannerText(
                g2,
                "NANGOR BLAST",
                w / 2,
                cy + 20,
                5,
                Color.WHITE,
                AQUA_GLOW,
                OUTLINE
        );
        PixelFontRenderer.drawCenteredText(
                g2,
                "BLUE RESORT PIXEL EDITION",
                w / 2,
                cy + 70,
                2,
                SUN_GOLD,
                OUTLINE
        );
    }

    private void drawHowToPlayPixelOverlay(Graphics2D g2, int w, int h) {
        g2.setColor(new Color(6, 12, 26, 225));
        g2.fillRect(0, 0, w, h);

        int cardW = Math.min(580, w - 40);
        int cardH = 520;
        int cx = (w - cardW) / 2;
        int cy = (h - cardH) / 2;

        ArcadeGuiRenderer.drawPixelCard(g2, cx, cy, cardW, cardH, SUN_GOLD);
        PixelFontRenderer.drawOutlinedBannerText(g2, "HOW TO PLAY", w / 2, cy + 20, 4, SUN_GOLD, AQUA_GLOW, OUTLINE);

        int lx = cx + 28;
        int sy = cy + 66;
        PixelFontRenderer.drawTextWithShadow(g2, "PLAYER 1:", lx, sy, 2, AQUA_GLOW, OUTLINE);
        PixelFontRenderer.drawTextWithShadow(g2, "W/A/S/D  : BERGERAK", lx, sy + 20, 1, Color.WHITE, OUTLINE);
        PixelFontRenderer.drawTextWithShadow(g2, "SPACE / B: PASANG BOM", lx, sy + 34, 1, Color.WHITE, OUTLINE);
        PixelFontRenderer.drawTextWithShadow(g2, "1 / 2 / 3: GANTI BOM (NORMAL/PUMPED/REMOTE)", lx, sy + 48, 1, SUN_GOLD, OUTLINE);
        PixelFontRenderer.drawTextWithShadow(g2, "E        : LEDAKKAN REMOTE BOMB", lx, sy + 62, 1, CORAL_RED, OUTLINE);

        PixelFontRenderer.drawTextWithShadow(g2, "PLAYER 2 (CO-OP):", lx, sy + 88, 2, LAGOON_GREEN, OUTLINE);
        PixelFontRenderer.drawTextWithShadow(g2, "PANAH    : BERGERAK", lx, sy + 108, 1, Color.WHITE, OUTLINE);
        PixelFontRenderer.drawTextWithShadow(g2, "M / N    : PASANG BOM / DETONATE REMOTE", lx, sy + 122, 1, Color.WHITE, OUTLINE);
        PixelFontRenderer.drawTextWithShadow(g2, "8 / 9 / 0: GANTI JENIS BOM P2", lx, sy + 136, 1, SUN_GOLD, OUTLINE);

        PixelFontRenderer.drawTextWithShadow(g2, "JENIS BOM:", lx, sy + 164, 2, VIOLET, OUTLINE);
        int frame = ((int) (timeSec * 8)) % 6;
        g2.drawImage(Sprite128Renderer.getBombSprite(BombType.NORMAL, frame), lx, sy + 184, 32, 32, null);
        PixelFontRenderer.drawTextWithShadow(g2, "[1] NORMAL - RADIUS SESUAI RANGE", lx + 40, sy + 195, 1, AQUA_GLOW, OUTLINE);

        g2.drawImage(Sprite128Renderer.getBombSprite(BombType.PUMPED, frame), lx, sy + 220, 32, 32, null);
        PixelFontRenderer.drawTextWithShadow(g2, "[2] PUMPED - RADIUS +2", lx + 40, sy + 231, 1, VIOLET, OUTLINE);

        g2.drawImage(Sprite128Renderer.getBombSprite(BombType.REMOTE, frame), lx, sy + 256, 32, 32, null);
        PixelFontRenderer.drawTextWithShadow(g2, "[3] REMOTE - LEDAK MANUAL [E]", lx + 40, sy + 267, 1, CORAL_RED, OUTLINE);

        // F06: legenda Power-Up yang muncul dari Destructible Block
        int rx = cx + 300;
        PixelFontRenderer.drawTextWithShadow(g2, "POWER-UP:", rx, sy + 164, 2, SUN_GOLD, OUTLINE);
        char[] symbols = {'+', 'f', 's', 'r', 'h', 'k'};
        String[] effects = {
            "BOMB UP - KAPASITAS +1",
            "FIRE UP - RANGE +1",
            "SPEED UP - LEBIH CEPAT",
            "REMOTE - BUKA BOM [3]",
            "HEART - NYAWA +1",
            "SHIELD - TAHAN 1 DAMAGE"
        };
        for (int i = 0; i < symbols.length; i++) {
            int iy = sy + 186 + i * 27;
            ArcadeGuiRenderer.drawPowerUpIcon(g2, rx, iy, 22, symbols[i], frame);
            PixelFontRenderer.drawTextWithShadow(g2, effects[i], rx + 30, iy + 8, 1,
                    ArcadeGuiRenderer.powerUpColor(symbols[i]), OUTLINE);
        }

        int btnW = 190;
        int btnH = 42;
        closeHelpBounds = new Rectangle((w - btnW) / 2, cy + cardH - 58, btnW, btnH);
        ArcadeGuiRenderer.drawPixelButton(g2, closeHelpBounds, "TUTUP [ESC]", CORAL_RED, CORAL_DARK, true, timeSec);
    }

    private void launchGame(String mapPath, int playerCount) {
        try {
            Game game = Game.getInstance();
            game.initialize(mapPath, playerCount);
            game.start();
            GamePanel panel = window.getGamePanel();
            panel.setSessionConfig(mapPath, playerCount);
            panel.setPaused(false);
            window.switchPanel("GAME");
            panel.requestFocusInWindow();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat map (" + mapPath + "): " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void openMapMakerDialog() {
        int rows = 10;
        int cols = 14;
        MapMakerController maker = new MapMakerController(cols, rows);
        char[][] grid = new char[rows][cols];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                char sym = (r == 0 || r == rows - 1 || c == 0 || c == cols - 1) ? '#' : '.';
                grid[r][c] = sym;
                maker.placeTile(new Position(c, r), sym);
            }
        }
        grid[1][1] = 'P';
        maker.placeTile(new Position(1, 1), 'P');
        grid[rows - 2][cols - 2] = 'X';
        maker.placeTile(new Position(cols - 2, rows - 2), 'X');

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Map Maker (B03)", JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout(8, 8));

        String[] tileOptions = {
            ". (Floor)", "# (Wall)", "D (Destructible)", "W (Water)",
            "S (Switch)", "G (Gate)", "P (Player)", "E (Enemy)", "B (Boss)", "X (Exit)"
        };
        JComboBox<String> tileSelector = new JComboBox<>(tileOptions);

        JPanel topBar = new JPanel();
        topBar.add(new JLabel("Pilih Tile:"));
        topBar.add(tileSelector);
        dialog.add(topBar, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(rows, cols, 2, 2));
        JButton[][] cells = new JButton[rows][cols];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                final int fr = r;
                final int fc = c;
                JButton cell = new JButton(String.valueOf(grid[r][c]));
                cell.setFont(new Font("Consolas", Font.BOLD, 14));
                cell.setMargin(new Insets(2, 2, 2, 2));
                cell.setPreferredSize(new Dimension(38, 38));
                cell.addActionListener(ev -> {
                    String selected = (String) tileSelector.getSelectedItem();
                    char sym = (selected != null && !selected.isEmpty()) ? selected.charAt(0) : '.';
                    grid[fr][fc] = sym;
                    cell.setText(String.valueOf(sym));
                    maker.placeTile(new Position(fc, fr), sym);
                });
                cells[r][c] = cell;
                gridPanel.add(cell);
            }
        }
        dialog.add(gridPanel, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel();
        JButton saveAndPlayBtn = new JButton("Save & Play (1P)");
        JButton saveAndPlay2PBtn = new JButton("Save & Play (2P)");
        JButton cancelBtn = new JButton("Cancel");

        saveAndPlayBtn.addActionListener(ev -> {
            try {
                maker.buildAndValidate();
                String customPath = "config/custom_map.txt";
                maker.saveCustomMap(customPath);
                dialog.dispose();
                launchGame(customPath, 1);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Map tidak valid: " + ex.getMessage(), "Validasi Map Gagal", JOptionPane.WARNING_MESSAGE);
            }
        });

        saveAndPlay2PBtn.addActionListener(ev -> {
            try {
                maker.buildAndValidate();
                String customPath = "config/custom_map.txt";
                maker.saveCustomMap(customPath);
                dialog.dispose();
                launchGame(customPath, 2);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Map tidak valid: " + ex.getMessage(), "Validasi Map Gagal", JOptionPane.WARNING_MESSAGE);
            }
        });

        cancelBtn.addActionListener(ev -> dialog.dispose());

        bottomBar.add(saveAndPlayBtn);
        bottomBar.add(saveAndPlay2PBtn);
        bottomBar.add(cancelBtn);
        dialog.add(bottomBar, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
}