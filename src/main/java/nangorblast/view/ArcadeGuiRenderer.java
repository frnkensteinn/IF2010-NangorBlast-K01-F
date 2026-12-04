package nangorblast.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import nangorblast.model.bomb.BombType;

public class ArcadeGuiRenderer {

    public static final Color VOID_BG = new Color(10, 20, 44);
    public static final Color PANEL_DARK = new Color(15, 30, 64);
    public static final Color PANEL_MID = new Color(22, 44, 88);
    public static final Color BORDER_GOLD = new Color(56, 189, 248);
    public static final Color BORDER_SHADOW = new Color(8, 14, 28);
    public static final Color BORDER_ORANGE = new Color(250, 204, 21);

    public static final Color ACCENT_GOLD = new Color(250, 204, 21);
    public static final Color ACCENT_RED = new Color(244, 63, 94);
    public static final Color ACCENT_CYAN = new Color(56, 189, 248);
    public static final Color ACCENT_GREEN = new Color(16, 185, 129);
    public static final Color ACCENT_PURPLE = new Color(168, 85, 247);
    public static final Color TEXT_WHITE = new Color(248, 250, 252);
    public static final Color TEXT_MUTED = new Color(148, 178, 218);

    public static void drawHud(
            Graphics2D g,
            int panelWidth,
            int score,
            int highScore,
            int lives,
            int maxLives,
            int p2Lives,
            int p2MaxLives,
            int stage,
            int remainingTime,
            String bombType,
            int blastRange,
            String p2BombType,
            int p2BlastRange,
            double timeSec) {
        int hudH = 64;
        g.setColor(VOID_BG);
        g.fillRect(0, 0, panelWidth, hudH);

        g.setColor(PANEL_DARK);
        g.fillRect(4, 4, panelWidth - 8, hudH - 8);

        drawPixelBox(g, 4, 4, panelWidth - 8, hudH - 8, null, BORDER_GOLD);

        int lifeBoxW = (p2Lives >= 0) ? 236 : 168;
        drawPixelBox(g, 10, 9, lifeBoxW, 46, PANEL_MID, BORDER_SHADOW);

        if (p2Lives >= 0) {
            PixelFontRenderer.drawTextWithShadow(g, "P1", 16, 15, 1, ACCENT_GOLD, BORDER_SHADOW);
            int p1Draw = Math.max(3, Math.min(4, maxLives));
            for (int i = 0; i < p1Draw; i++) {
                drawHeartIcon(g, 36 + i * 16, 13, i < lives, ACCENT_RED);
            }
            drawBombChip(g, 114, 11, 126, 20, bombType, blastRange, timeSec);

            PixelFontRenderer.drawTextWithShadow(g, "P2", 16, 35, 1, ACCENT_GREEN, BORDER_SHADOW);
            int p2Draw = Math.max(3, Math.min(4, p2MaxLives));
            for (int i = 0; i < p2Draw; i++) {
                drawHeartIcon(g, 36 + i * 16, 33, i < p2Lives, ACCENT_GREEN);
            }
            drawBombChip(g, 114, 31, 126, 20, p2BombType, p2BlastRange, timeSec);
        } else {
            PixelFontRenderer.drawTextWithShadow(g, "LIVES", 16, 14, 1, TEXT_MUTED, BORDER_SHADOW);
            int displayMax = Math.max(3, Math.min(6, maxLives));
            for (int i = 0; i < displayMax; i++) {
                drawHeartIcon(g, 16 + i * 21, 28, i < lives, ACCENT_RED);
            }
        }

        int scoreX = 10 + lifeBoxW + 8;
        int scoreW = (p2Lives >= 0) ? 168 : 196;
        drawPixelBox(g, scoreX, 9, scoreW, 46, PANEL_MID, BORDER_SHADOW);
        PixelFontRenderer.drawTextWithShadow(g, "1UP", scoreX + 8, 14, 1, ACCENT_CYAN, BORDER_SHADOW);
        PixelFontRenderer.drawTextWithShadow(g, String.format("%06d", score), scoreX + 8, 29, 2, TEXT_WHITE, BORDER_SHADOW);

        if (p2Lives < 0) {
            PixelFontRenderer.drawTextWithShadow(g, "HI", scoreX + 118, 14, 1, ACCENT_GOLD, BORDER_SHADOW);
            PixelFontRenderer.drawTextWithShadow(g, String.format("%05d", Math.max(score, highScore)), scoreX + 118, 31, 1, ACCENT_GOLD, BORDER_SHADOW);
        } else {
            PixelFontRenderer.drawTextWithShadow(g, "STAGE", scoreX + 118, 14, 1, ACCENT_GOLD, BORDER_SHADOW);
            PixelFontRenderer.drawTextWithShadow(g, "B-" + stage, scoreX + 118, 31, 1, ACCENT_GOLD, BORDER_SHADOW);
        }

        int timeX = scoreX + scoreW + 8;
        int timeW = 106;
        drawPixelBox(g, timeX, 9, timeW, 46, PANEL_MID, BORDER_SHADOW);
        PixelFontRenderer.drawTextWithShadow(g, "TIME", timeX + 10, 14, 1, TEXT_MUTED, BORDER_SHADOW);
        int mins = Math.max(0, remainingTime) / 60;
        int secs = Math.max(0, remainingTime) % 60;
        Color timeColor = remainingTime <= 30 ? ACCENT_RED : ACCENT_GOLD;
        PixelFontRenderer.drawTextWithShadow(g, String.format("%d:%02d", mins, secs), timeX + 10, 29, 2, timeColor, BORDER_SHADOW);

        int rightX = timeX + timeW + 8;
        int rightW = panelWidth - rightX - 10;
        drawPixelBox(g, rightX, 9, rightW, 46, PANEL_MID, BORDER_SHADOW);

        if (p2Lives >= 0) {
            PixelFontRenderer.drawTextWithShadow(g, "CO-OP", rightX + 8, 15, 1, ACCENT_GREEN, BORDER_SHADOW);
            PixelFontRenderer.drawTextWithShadow(g, "2P", rightX + 8, 31, 2, ACCENT_CYAN, BORDER_SHADOW);
        } else {
            String safeBomb = (bombType == null) ? "NORMAL" : bombType.toUpperCase();
            Color bombColor = getBombTagColor(safeBomb);
            BombType btEnum = parseBombType(safeBomb);
            int bFrame = ((int) (timeSec * 10)) % 6;
            BufferedImage miniBomb = Sprite128Renderer.getBombSprite(btEnum, bFrame);
            g.drawImage(miniBomb, rightX + 4, 12, 38, 38, null);

            PixelFontRenderer.drawTextWithShadow(g, "RNG " + blastRange, rightX + 44, 14, 1, TEXT_MUTED, BORDER_SHADOW);
            PixelFontRenderer.drawTextWithShadow(g, safeBomb, rightX + 44, 30, 2, bombColor, BORDER_SHADOW);
        }
    }

    private static void drawBombChip(
            Graphics2D g,
            int x,
            int y,
            int w,
            int h,
            String bombType,
            int blastRange,
            double timeSec) {
        String safeBomb = (bombType == null) ? "NORMAL" : bombType.toUpperCase();
        Color bombColor = getBombTagColor(safeBomb);
        BombType btEnum = parseBombType(safeBomb);
        int bFrame = ((int) (timeSec * 10)) % 6;

        drawPixelBox(g, x, y, w, h, VOID_BG, bombColor);
        BufferedImage miniBomb = Sprite128Renderer.getBombSprite(btEnum, bFrame);
        g.drawImage(miniBomb, x + 2, y + 1, 18, 18, null);

        String shortLabel = safeBomb.length() > 6 ? safeBomb.substring(0, 6) : safeBomb;
        PixelFontRenderer.drawTextWithShadow(g, shortLabel + " R" + blastRange, x + 22, y + 6, 1, bombColor, BORDER_SHADOW);
    }

    private static BombType parseBombType(String name) {
        if ("PUMPED".equals(name)) return BombType.PUMPED;
        if ("REMOTE".equals(name)) return BombType.REMOTE;
        return BombType.NORMAL;
    }

    private static Color getBombTagColor(String name) {
        if ("PUMPED".equals(name)) return ACCENT_PURPLE;
        if ("REMOTE".equals(name)) return ACCENT_RED;
        return ACCENT_CYAN;
    }

    public static void drawHeartIcon(Graphics2D g, int x, int y, boolean filled, Color activeColor) {
        int[][] pattern = {
            {0, 1, 1, 0, 1, 1, 0},
            {1, 1, 1, 1, 1, 1, 1},
            {1, 1, 1, 1, 1, 1, 1},
            {0, 1, 1, 1, 1, 1, 0},
            {0, 0, 1, 1, 1, 0, 0},
            {0, 0, 0, 1, 0, 0, 0}
        };
        int pxSize = 2;
        Color fill = filled ? activeColor : new Color(30, 48, 86);
        Color hi = filled ? new Color(255, 210, 225) : new Color(46, 72, 120);

        for (int r = 0; r < pattern.length; r++) {
            for (int c = 0; c < pattern[r].length; c++) {
                if (pattern[r][c] == 1) {
                    g.setColor(BORDER_SHADOW);
                    g.fillRect(x + c * pxSize - 1, y + r * pxSize - 1, pxSize + 2, pxSize + 2);
                }
            }
        }
        for (int r = 0; r < pattern.length; r++) {
            for (int c = 0; c < pattern[r].length; c++) {
                if (pattern[r][c] == 1) {
                    g.setColor((r == 1 && c == 1) ? hi : fill);
                    g.fillRect(x + c * pxSize, y + r * pxSize, pxSize, pxSize);
                }
            }
        }
    }

    public static void drawPixelCard(Graphics2D g, int x, int y, int w, int h, Color accentBorder) {
        g.setColor(BORDER_SHADOW);
        g.fillRect(x + 4, y + 4, w, h);
        drawPixelBox(g, x, y, w, h, PANEL_DARK, accentBorder);
        drawPixelBox(g, x + 4, y + 4, w - 8, h - 8, PANEL_MID, BORDER_SHADOW);
    }

    public static void drawPixelButton(
            Graphics2D g,
            Rectangle rect,
            String label,
            Color topColor,
            Color bottomColor,
            boolean selected,
            double timeSec) {
        int x = rect.x;
        int y = rect.y;
        int w = rect.width;
        int h = rect.height;

        g.setColor(BORDER_SHADOW);
        g.fillRect(x + 3, y + 3, w, h);

        Color border = selected ? ACCENT_GOLD : BORDER_SHADOW;
        drawPixelBox(g, x, y, w, h, bottomColor, border);

        int topH = Math.max(4, h / 2);
        g.setColor(topColor);
        g.fillRect(x + 2, y + 2, w - 4, topH);

        g.setColor(new Color(255, 255, 255, selected ? 95 : 45));
        g.fillRect(x + 4, y + 3, w - 8, 2);

        if (selected) {
            int arrowShift = ((int) (timeSec * 8) % 2 == 0) ? 0 : 3;
            PixelFontRenderer.drawTextWithShadow(g, ">", x + 10 + arrowShift, y + h / 2 - 5, 2, ACCENT_GOLD, BORDER_SHADOW);
            PixelFontRenderer.drawTextWithShadow(g, "<", x + w - 22 - arrowShift, y + h / 2 - 5, 2, ACCENT_GOLD, BORDER_SHADOW);
        }

        PixelFontRenderer.drawCenteredText(
                g,
                label,
                x + w / 2,
                y + h / 2 - 5,
                2,
                TEXT_WHITE,
                BORDER_SHADOW
        );
    }

    public static void drawPauseScreen(
            Graphics2D g,
            int areaWidth,
            int areaHeight,
            double timeSec,
            int selectedIndex,
            Rectangle[] outButtonBounds) {
        g.setColor(new Color(6, 12, 28, 195));
        g.fillRect(0, 0, areaWidth, areaHeight);

        int boxW = 380;
        int boxH = 264;
        int bx = (areaWidth - boxW) / 2;
        int by = (areaHeight - boxH) / 2;

        drawPixelBox(g, bx, by, boxW, boxH, PANEL_DARK, BORDER_GOLD);
        drawPixelBox(g, bx + 6, by + 6, boxW - 12, boxH - 12, PANEL_MID, BORDER_ORANGE);

        PixelFontRenderer.drawCenteredText(g, "GAME PAUSED", areaWidth / 2, by + 26, 3, ACCENT_GOLD, BORDER_SHADOW);
        PixelFontRenderer.drawCenteredText(g, "SELECT AN OPTION", areaWidth / 2, by + 56, 1, TEXT_MUTED, BORDER_SHADOW);

        String[] labels = {"RESUME DIVE", "RESTART STAGE", "MAIN MENU"};
        Color[] accents = {ACCENT_CYAN, ACCENT_GOLD, ACCENT_RED};
        int btnW = 260;
        int btnH = 38;
        int btnX = (areaWidth - btnW) / 2;

        for (int i = 0; i < labels.length; i++) {
            int btnY = by + 84 + i * 50;
            if (outButtonBounds != null && i < outButtonBounds.length) {
                outButtonBounds[i] = new Rectangle(btnX, btnY, btnW, btnH);
            }
            boolean sel = (i == selectedIndex);
            drawInteractiveButton(g, btnX, btnY, btnW, btnH, labels[i], accents[i], sel, timeSec);
        }
    }

    public static void drawDeathScreen(
            Graphics2D g,
            int areaWidth,
            int areaHeight,
            double timeSec,
            int score,
            int highScore,
            int stage,
            int selectedIndex,
            Rectangle[] outButtonBounds) {
        g.setColor(new Color(14, 6, 18, 215));
        g.fillRect(0, 0, areaWidth, areaHeight);

        int boxW = 420;
        int boxH = 304;
        int bx = (areaWidth - boxW) / 2;
        int by = (areaHeight - boxH) / 2;

        drawPixelBox(g, bx, by, boxW, boxH, PANEL_DARK, ACCENT_RED);
        drawPixelBox(g, bx + 6, by + 6, boxW - 12, boxH - 12, new Color(34, 16, 36), BORDER_ORANGE);

        int shake = (int) Math.round(Math.sin(timeSec * 18.0) * 2.0);
        PixelFontRenderer.drawCenteredText(g, "GAME OVER", areaWidth / 2 + shake, by + 24, 4, ACCENT_RED, BORDER_SHADOW);
        PixelFontRenderer.drawCenteredText(g, "THE REEF CLAIMED YOUR DIVER", areaWidth / 2, by + 62, 1, TEXT_MUTED, BORDER_SHADOW);

        drawPixelBox(g, bx + 28, by + 80, boxW - 56, 74, VOID_BG, BORDER_SHADOW);
        PixelFontRenderer.drawTextWithShadow(g, "STAGE REACHED", bx + 44, by + 92, 1, TEXT_MUTED, BORDER_SHADOW);
        PixelFontRenderer.drawTextWithShadow(g, "BLUE RESORT B-" + stage, bx + 210, by + 92, 1, ACCENT_CYAN, BORDER_SHADOW);

        PixelFontRenderer.drawTextWithShadow(g, "FINAL SCORE", bx + 44, by + 112, 1, TEXT_MUTED, BORDER_SHADOW);
        PixelFontRenderer.drawTextWithShadow(g, String.format("%06d", score), bx + 210, by + 110, 2, ACCENT_GOLD, BORDER_SHADOW);

        PixelFontRenderer.drawTextWithShadow(g, "BEST RECORD", bx + 44, by + 134, 1, TEXT_MUTED, BORDER_SHADOW);
        PixelFontRenderer.drawTextWithShadow(g, String.format("%06d", Math.max(score, highScore)), bx + 210, by + 134, 1, ACCENT_GREEN, BORDER_SHADOW);

        String[] labels = {"TRY AGAIN", "MAIN MENU"};
        Color[] accents = {ACCENT_GOLD, ACCENT_CYAN};
        int btnW = 260;
        int btnH = 38;
        int btnX = (areaWidth - btnW) / 2;

        for (int i = 0; i < labels.length; i++) {
            int btnY = by + 174 + i * 50;
            if (outButtonBounds != null && i < outButtonBounds.length) {
                outButtonBounds[i] = new Rectangle(btnX, btnY, btnW, btnH);
            }
            boolean sel = (i == selectedIndex);
            drawInteractiveButton(g, btnX, btnY, btnW, btnH, labels[i], accents[i], sel, timeSec);
        }
    }

    public static void drawVictoryScreen(
            Graphics2D g,
            int areaWidth,
            int areaHeight,
            double timeSec,
            int score,
            int timeBonus,
            int stage,
            int selectedIndex,
            Rectangle[] outButtonBounds) {
        g.setColor(new Color(6, 18, 36, 210));
        g.fillRect(0, 0, areaWidth, areaHeight);

        int boxW = 430;
        int boxH = 314;
        int bx = (areaWidth - boxW) / 2;
        int by = (areaHeight - boxH) / 2;

        drawPixelBox(g, bx, by, boxW, boxH, PANEL_DARK, ACCENT_GOLD);
        drawPixelBox(g, bx + 6, by + 6, boxW - 12, boxH - 12, PANEL_MID, ACCENT_CYAN);

        int bob = (int) Math.round(Math.sin(timeSec * 6.0) * 2.0);
        PixelFontRenderer.drawCenteredText(g, "STAGE CLEAR!", areaWidth / 2, by + 24 + bob, 4, ACCENT_GOLD, BORDER_SHADOW);
        PixelFontRenderer.drawCenteredText(g, "BLUE RESORT SECTOR B-" + stage + " SECURED", areaWidth / 2, by + 62, 1, ACCENT_CYAN, BORDER_SHADOW);

        drawPixelBox(g, bx + 28, by + 80, boxW - 56, 84, VOID_BG, BORDER_SHADOW);
        PixelFontRenderer.drawTextWithShadow(g, "COMBAT SCORE", bx + 44, by + 92, 1, TEXT_MUTED, BORDER_SHADOW);
        PixelFontRenderer.drawTextWithShadow(g, String.format("%06d", score), bx + 225, by + 92, 1, TEXT_WHITE, BORDER_SHADOW);

        PixelFontRenderer.drawTextWithShadow(g, "TIME BONUS", bx + 44, by + 112, 1, TEXT_MUTED, BORDER_SHADOW);
        PixelFontRenderer.drawTextWithShadow(g, "+" + String.format("%05d", timeBonus), bx + 225, by + 112, 1, ACCENT_GREEN, BORDER_SHADOW);

        PixelFontRenderer.drawTextWithShadow(g, "TOTAL SCORE", bx + 44, by + 136, 1, ACCENT_GOLD, BORDER_SHADOW);
        PixelFontRenderer.drawTextWithShadow(g, String.format("%06d", score + timeBonus), bx + 225, by + 134, 2, ACCENT_GOLD, BORDER_SHADOW);

        String[] labels = {"NEXT STAGE", "MAIN MENU"};
        Color[] accents = {ACCENT_GREEN, ACCENT_CYAN};
        int btnW = 260;
        int btnH = 38;
        int btnX = (areaWidth - btnW) / 2;

        for (int i = 0; i < labels.length; i++) {
            int btnY = by + 184 + i * 50;
            if (outButtonBounds != null && i < outButtonBounds.length) {
                outButtonBounds[i] = new Rectangle(btnX, btnY, btnW, btnH);
            }
            boolean sel = (i == selectedIndex);
            drawInteractiveButton(g, btnX, btnY, btnW, btnH, labels[i], accents[i], sel, timeSec);
        }
    }

    public static void drawInteractiveButton(
            Graphics2D g,
            int x,
            int y,
            int w,
            int h,
            String label,
            Color accent,
            boolean selected,
            double timeSec) {
        Color fill = selected ? new Color(26, 56, 110) : VOID_BG;
        Color border = selected ? accent : TEXT_MUTED;
        drawPixelBox(g, x, y, w, h, fill, border);

        if (selected) {
            int arrowShift = ((int) (timeSec * 8) % 2 == 0) ? 0 : 3;
            PixelFontRenderer.drawTextWithShadow(g, ">", x + 14 + arrowShift, y + 11, 2, accent, BORDER_SHADOW);
            PixelFontRenderer.drawTextWithShadow(g, "<", x + w - 26 - arrowShift, y + 11, 2, accent, BORDER_SHADOW);
        }

        PixelFontRenderer.drawCenteredText(
                g,
                label,
                x + w / 2,
                y + 11,
                2,
                selected ? TEXT_WHITE : TEXT_MUTED,
                BORDER_SHADOW
        );
    }

    public static void drawPixelBox(Graphics2D g, int x, int y, int w, int h, Color fill, Color border) {
        if (fill != null) {
            g.setColor(fill);
            g.fillRect(x + 2, y + 2, w - 4, h - 4);
        }
        if (border != null) {
            g.setColor(border);
            g.fillRect(x + 2, y, w - 4, 2);
            g.fillRect(x + 2, y + h - 2, w - 4, 2);
            g.fillRect(x, y + 2, 2, h - 4);
            g.fillRect(x + w - 2, y + 2, 2, h - 4);

            g.setColor(BORDER_SHADOW);
            g.fillRect(x, y, 2, 2);
            g.fillRect(x + w - 2, y, 2, 2);
            g.fillRect(x, y + h - 2, 2, 2);
            g.fillRect(x + w - 2, y + h - 2, 2, 2);
        }
    }

    // F06: ikon, nama, dan warna Power-Up dipakai bersama oleh map, legenda, dan popup

    public static Color powerUpColor(char symbol) {
        switch (symbol) {
            case '+': return new Color(14, 165, 233);
            case 'f': return new Color(244, 63, 94);
            case 's': return new Color(250, 204, 21);
            case 'r': return new Color(239, 68, 68);
            case 'h': return new Color(236, 72, 153);
            case 'k': return new Color(16, 185, 129);
            default: return Color.WHITE;
        }
    }

    public static String powerUpName(char symbol) {
        switch (symbol) {
            case '+': return "BOMB UP";
            case 'f': return "FIRE UP";
            case 's': return "SPEED UP";
            case 'r': return "REMOTE";
            case 'h': return "+1 HP";
            case 'k': return "SHIELD";
            default: return "";
        }
    }

    private static String powerUpTag(char symbol) {
        switch (symbol) {
            case '+': return "+B";
            case 'f': return "F+";
            case 's': return "S+";
            case 'h': return "HP";
            case 'k': return "SH";
            default: return "";
        }
    }

    public static void drawPowerUpIcon(Graphics2D g, int x, int y, int size, char symbol, int frame) {
        if (symbol == 'r') {
            g.drawImage(Sprite128Renderer.getRemoteCollectibleSprite(frame), x, y, size, size, null);
            return;
        }
        String tag = powerUpTag(symbol);
        if (tag.isEmpty()) return;
        int scale = size >= 28 ? 2 : 1;
        drawPixelBox(g, x, y, size, size, powerUpColor(symbol), Color.WHITE);
        PixelFontRenderer.drawCenteredText(g, tag, x + size / 2, y + size / 2 - PixelFontRenderer.measureHeight(scale) / 2,
                scale, Color.WHITE, new Color(8, 14, 28));
    }
}