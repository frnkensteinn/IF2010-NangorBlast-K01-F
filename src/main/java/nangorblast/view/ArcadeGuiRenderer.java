package nangorblast.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import nangorblast.model.bomb.BombType;

public class ArcadeGuiRenderer {

    private static final Color DEEP_NAVY = new Color(10, 20, 44);
    private static final Color PANEL_BG = new Color(14, 28, 60, 242);
    private static final Color AQUA_GLOW = new Color(56, 189, 248);
    private static final Color AQUA_DARK = new Color(3, 105, 161);
    private static final Color SUN_GOLD = new Color(250, 204, 21);
    private static final Color SUN_GOLD_DARK = new Color(180, 118, 8);
    private static final Color CORAL_RED = new Color(244, 63, 94);
    private static final Color CORAL_DARK = new Color(159, 18, 57);
    private static final Color LAGOON_GREEN = new Color(16, 185, 129);
    private static final Color LAGOON_DARK = new Color(4, 120, 87);
    private static final Color VIOLET = new Color(168, 85, 247);
    private static final Color OUTLINE = new Color(8, 14, 28);

    public static void drawHud(
            Graphics2D g,
            int w,
            int score,
            int highScore,
            int lives,
            int maxLives,
            int stage,
            int timeSeconds,
            String bombTypeStr,
            int blastRange,
            double timeSec) {
        Graphics2D g2 = createPixelGraphics(g);

        int barH = 64;
        g2.setColor(DEEP_NAVY);
        g2.fillRect(0, 0, w, barH);
        g2.setColor(new Color(20, 42, 84));
        g2.fillRect(0, 2, w, barH - 6);
        g2.setColor(AQUA_GLOW);
        g2.fillRect(0, barH - 4, w, 2);
        g2.setColor(OUTLINE);
        g2.fillRect(0, barH - 2, w, 2);

        // 1. Timer (Kiri, gaya referensi)
        boolean lowTime = timeSeconds <= 30;
        Color timeColor = (lowTime && ((int) (timeSec * 6) % 2 == 0)) ? CORAL_RED : Color.WHITE;
        int mins = Math.max(0, timeSeconds) / 60;
        int secs = Math.max(0, timeSeconds) % 60;
        PixelFontRenderer.drawTextWithShadow(g2, "TIME", 14, 10, 1, AQUA_GLOW, OUTLINE);
        PixelFontRenderer.drawTextWithShadow(
                g2,
                String.format("%02d:%02d", mins, secs),
                14,
                24,
                3,
                timeColor,
                OUTLINE
        );

        // 2. Score
        int scoreX = 122;
        PixelFontRenderer.drawTextWithShadow(g2, "SKOR", scoreX, 10, 1, AQUA_GLOW, OUTLINE);
        PixelFontRenderer.drawTextWithShadow(
                g2,
                String.format("%06d", score),
                scoreX,
                24,
                3,
                SUN_GOLD,
                OUTLINE
        );

        // 3. Indikator Jenis Bom Aktif (Tengah)
        BombType activeBomb = parseBombType(bombTypeStr);
        int bombBoxW = 216;
        int bombBoxH = 50;
        int bombBoxX = Math.max(250, (w - bombBoxW) / 2 - 14);
        int bombBoxY = 6;

        Color borderCol = activeBomb == BombType.PUMPED ? VIOLET
                : (activeBomb == BombType.REMOTE ? CORAL_RED : AQUA_GLOW);
        drawPixelBox(g2, bombBoxX, bombBoxY, bombBoxW, bombBoxH, DEEP_NAVY, borderCol);

        int bFrame = ((int) (timeSec * 10)) % 6;
        BufferedImage bombIcon = Sprite128Renderer.getBombSprite(activeBomb, bFrame);
        g2.drawImage(bombIcon, bombBoxX + 4, bombBoxY + 4, 42, 42, null);

        String bombLabel = activeBomb.name();
        PixelFontRenderer.drawTextWithShadow(g2, "BOMB: " + bombLabel, bombBoxX + 50, bombBoxY + 9, 2, borderCol, OUTLINE);

        String subInfo = "RNG:" + blastRange + (activeBomb == BombType.REMOTE ? " [E]DET" : "");
        PixelFontRenderer.drawTextWithShadow(g2, subInfo, bombBoxX + 50, bombBoxY + 26, 1, Color.WHITE, OUTLINE);

        // Indikator slot [1] [2] [3]
        drawBombSlotKey(g2, bombBoxX + 50, bombBoxY + 35, "1", activeBomb == BombType.NORMAL, AQUA_GLOW);
        drawBombSlotKey(g2, bombBoxX + 74, bombBoxY + 35, "2", activeBomb == BombType.PUMPED, VIOLET);
        drawBombSlotKey(g2, bombBoxX + 98, bombBoxY + 35, "3", activeBomb == BombType.REMOTE, CORAL_RED);

        // 4. Player Lives (Kanan, gaya referensi P1 + Hearts)
        int rightBlockX = w - 122;
        PixelFontRenderer.drawTextWithShadow(g2, "P1", rightBlockX, 14, 2, Color.WHITE, OUTLINE);
        int displayMax = Math.max(1, Math.min(maxLives, 4));
        for (int i = 0; i < displayMax; i++) {
            boolean filled = i < lives;
            drawPixelHeart(g2, rightBlockX + 34 + i * 21, 13, 2, filled);
        }
        PixelFontRenderer.drawTextWithShadow(g2, "STAGE 1-" + stage, rightBlockX, 38, 1, AQUA_GLOW, OUTLINE);

        g2.dispose();
    }

    private static void drawBombSlotKey(Graphics2D g2, int x, int y, String num, boolean active, Color accent) {
        g2.setColor(active ? accent : new Color(30, 48, 88));
        g2.fillRect(x, y, 20, 11);
        g2.setColor(OUTLINE);
        g2.drawRect(x, y, 20, 11);
        PixelFontRenderer.drawCenteredText(g2, num, x + 10, y + 2, 1, active ? OUTLINE : Color.WHITE, null);
    }

    public static void drawPauseScreen(
            Graphics2D g,
            int w,
            int h,
            double timeSec,
            int selectedIndex,
            Rectangle[] outButtonBounds) {
        Graphics2D g2 = createPixelGraphics(g);

        g2.setColor(new Color(6, 12, 26, 215));
        g2.fillRect(0, 0, w, h);

        int cardW = Math.min(430, w - 50);
        int cardH = 368;
        int cx = (w - cardW) / 2;
        int cy = (h - cardH) / 2;

        drawPixelCard(g2, cx, cy, cardW, cardH, AQUA_GLOW);
        PixelFontRenderer.drawOutlinedBannerText(
                g2,
                "GAME PAUSED",
                w / 2,
                cy + 26,
                4,
                Color.WHITE,
                AQUA_GLOW,
                OUTLINE
        );

        String[] labels = {"RESUME", "RESTART", "MAIN MENU"};
        Color[] topColors = {LAGOON_GREEN, SUN_GOLD, CORAL_RED};
        Color[] botColors = {LAGOON_DARK, SUN_GOLD_DARK, CORAL_DARK};

        int btnW = cardW - 96;
        int btnH = 44;
        int startY = cy + 84;

        for (int i = 0; i < labels.length; i++) {
            Rectangle rect = new Rectangle((w - btnW) / 2, startY + i * 58, btnW, btnH);
            if (outButtonBounds != null && i < outButtonBounds.length) {
                outButtonBounds[i] = rect;
            }
            drawPixelButton(g2, rect, labels[i], topColors[i], botColors[i], i == selectedIndex, timeSec);
        }

        int keyY = cy + cardH - 44;
        drawPixelKeycap(g2, cx + 28, keyY, "1/2/3", "BOMB");
        drawPixelKeycap(g2, cx + cardW / 2 - 42, keyY, "SPACE", "DROP");
        drawPixelKeycap(g2, cx + cardW - 118, keyY, "P", "PLAY");

        g2.dispose();
    }

    public static void drawDeathScreen(
            Graphics2D g,
            int w,
            int h,
            double timeSec,
            int score,
            int highScore,
            int stage,
            int selectedIndex,
            Rectangle[] outButtonBounds) {
        Graphics2D g2 = createPixelGraphics(g);

        g2.setColor(new Color(4, 8, 18, 238));
        g2.fillRect(0, 0, w, h);

        int cardW = Math.min(480, w - 50);
        int cardH = 434;
        int cx = (w - cardW) / 2;
        int cy = (h - cardH) / 2;

        drawPixelCard(g2, cx, cy, cardW, cardH, CORAL_RED);

        PixelFontRenderer.drawOutlinedBannerText(
                g2,
                "KALAH",
                w / 2,
                cy + 24,
                6,
                CORAL_RED,
                new Color(185, 28, 28),
                OUTLINE
        );
        PixelFontRenderer.drawCenteredText(
                g2,
                "KAU GUGUR DI BLUE RESORT",
                w / 2,
                cy + 74,
                2,
                new Color(203, 213, 225),
                OUTLINE
        );

        int frame = ((int) (timeSec * 6)) % 6;
        BufferedImage hurtHero = Sprite128Renderer.getCharacterSprite(
                Sprite128Renderer.CharacterType.PLAYER,
                Sprite128Renderer.Direction.DOWN,
                Sprite128Renderer.ActionState.HURT,
                frame
        );
        int spriteSize = 96;
        g2.drawImage(hurtHero, (w - spriteSize) / 2, cy + 94, spriteSize, spriteSize, null);

        PixelFontRenderer.drawCenteredText(g2, "SKOR AKHIR", w / 2, cy + 196, 2, AQUA_GLOW, OUTLINE);
        PixelFontRenderer.drawOutlinedBannerText(
                g2,
                String.valueOf(score),
                w / 2,
                cy + 216,
                5,
                Color.WHITE,
                SUN_GOLD,
                OUTLINE
        );

        PixelFontRenderer.drawCenteredText(
                g2,
                "HIGH SCORE: " + Math.max(score, highScore) + "  |  STAGE 1-" + stage,
                w / 2,
                cy + 266,
                1,
                SUN_GOLD,
                OUTLINE
        );

        String[] labels = {"MAIN LAGI", "MENU UTAMA"};
        Color[] topColors = {LAGOON_GREEN, AQUA_GLOW};
        Color[] botColors = {LAGOON_DARK, AQUA_DARK};

        int btnW = (cardW - 88) / 2;
        int btnH = 46;
        int btnY = cy + cardH - 102;

        for (int i = 0; i < labels.length; i++) {
            Rectangle rect = new Rectangle(cx + 34 + i * (btnW + 20), btnY, btnW, btnH);
            if (outButtonBounds != null && i < outButtonBounds.length) {
                outButtonBounds[i] = rect;
            }
            drawPixelButton(g2, rect, labels[i], topColors[i], botColors[i], i == selectedIndex, timeSec);
        }

        drawPixelKeycap(g2, cx + 64, cy + cardH - 38, "ENTER", "MAIN LAGI");
        drawPixelKeycap(g2, cx + cardW - 196, cy + cardH - 38, "ESC", "KELUAR");

        g2.dispose();
    }

    public static void drawVictoryScreen(
            Graphics2D g,
            int w,
            int h,
            double timeSec,
            int score,
            int timeBonus,
            int stage,
            int selectedIndex,
            Rectangle[] outButtonBounds) {
        Graphics2D g2 = createPixelGraphics(g);

        g2.setColor(new Color(6, 16, 38, 232));
        g2.fillRect(0, 0, w, h);

        int cardW = Math.min(480, w - 50);
        int cardH = 430;
        int cx = (w - cardW) / 2;
        int cy = (h - cardH) / 2;

        drawPixelCard(g2, cx, cy, cardW, cardH, SUN_GOLD);

        PixelFontRenderer.drawOutlinedBannerText(
                g2,
                "MENANG!",
                w / 2,
                cy + 24,
                6,
                SUN_GOLD,
                LAGOON_GREEN,
                OUTLINE
        );
        PixelFontRenderer.drawCenteredText(
                g2,
                "BLUE RESORT 1-" + stage + " BERSIH!",
                w / 2,
                cy + 74,
                2,
                AQUA_GLOW,
                OUTLINE
        );

        int bounce = (int) Math.abs(Math.sin(timeSec * 6.5) * 10);
        int frame = ((int) (timeSec * 10)) % 6;
        BufferedImage hero = Sprite128Renderer.getCharacterSprite(
                Sprite128Renderer.CharacterType.PLAYER,
                Sprite128Renderer.Direction.DOWN,
                Sprite128Renderer.ActionState.WALK,
                frame
        );
        int spriteSize = 96;
        g2.drawImage(hero, (w - spriteSize) / 2, cy + 94 - bounce, spriteSize, spriteSize, null);

        int boxX = cx + 40;
        int boxY = cy + 194;
        int boxW = cardW - 80;
        drawPixelBox(g2, boxX, boxY, boxW, 82, DEEP_NAVY, SUN_GOLD);

        drawPixelScoreRow(g2, boxX + 16, boxY + 14, boxW - 32, "SKOR STAGE", String.format("%06d", score), Color.WHITE);
        drawPixelScoreRow(g2, boxX + 16, boxY + 36, boxW - 32, "BONUS WAKTU", "+" + timeBonus, LAGOON_GREEN);
        drawPixelScoreRow(g2, boxX + 16, boxY + 58, boxW - 32, "TOTAL SKOR", String.format("%06d", score + timeBonus), SUN_GOLD);

        String[] labels = {"LANJUT STAGE", "MENU UTAMA"};
        Color[] topColors = {LAGOON_GREEN, AQUA_GLOW};
        Color[] botColors = {LAGOON_DARK, AQUA_DARK};

        int btnW = (cardW - 88) / 2;
        int btnH = 46;
        int btnY = cy + cardH - 76;

        for (int i = 0; i < labels.length; i++) {
            Rectangle rect = new Rectangle(cx + 34 + i * (btnW + 20), btnY, btnW, btnH);
            if (outButtonBounds != null && i < outButtonBounds.length) {
                outButtonBounds[i] = rect;
            }
            drawPixelButton(g2, rect, labels[i], topColors[i], botColors[i], i == selectedIndex, timeSec);
        }

        g2.dispose();
    }

    public static void drawPixelButton(
            Graphics2D g2,
            Rectangle r,
            String label,
            Color top,
            Color bottom,
            boolean selected,
            double timeSec) {
        int lift = selected ? -2 : 0;
        int x = r.x;
        int y = r.y + lift;
        int w = r.width;
        int h = r.height;

        g2.setColor(OUTLINE);
        g2.fillRect(x + 4, y + 4, w, h);

        if (selected) {
            g2.setColor(SUN_GOLD);
            g2.fillRect(x - 4, y - 4, w + 8, h + 8);
        }

        g2.setColor(OUTLINE);
        g2.fillRect(x - 2, y - 2, w + 4, h + 4);

        g2.setColor(bottom);
        g2.fillRect(x, y, w, h);
        g2.setColor(top);
        g2.fillRect(x, y, w, h / 2);

        g2.setColor(new Color(255, 255, 255, 110));
        g2.fillRect(x + 4, y + 3, w - 8, 3);

        int scale = 2;
        int textH = PixelFontRenderer.measureHeight(scale);
        PixelFontRenderer.drawCenteredText(
                g2,
                label,
                x + w / 2,
                y + (h - textH) / 2,
                scale,
                Color.WHITE,
                OUTLINE
        );

        if (selected) {
            int offset = (int) (Math.sin(timeSec * 10.0) * 4);
            int px = x - 18 + offset;
            int py = y + h / 2;
            g2.setColor(OUTLINE);
            g2.fillRect(px - 2, py - 8, 6, 16);
            g2.fillRect(px + 4, py - 5, 4, 10);
            g2.fillRect(px + 8, py - 2, 4, 4);
            g2.setColor(SUN_GOLD);
            g2.fillRect(px, py - 6, 4, 12);
            g2.fillRect(px + 4, py - 3, 4, 6);
            g2.fillRect(px + 8, py - 1, 2, 2);
        }
    }

    public static void drawPixelCard(Graphics2D g2, int x, int y, int w, int h, Color borderColor) {
        g2.setColor(OUTLINE);
        g2.fillRect(x + 6, y + 6, w, h);
        g2.setColor(PANEL_BG);
        g2.fillRect(x, y, w, h);

        g2.setColor(borderColor);
        g2.fillRect(x, y, w, 4);
        g2.fillRect(x, y + h - 4, w, 4);
        g2.fillRect(x, y, 4, h);
        g2.fillRect(x + w - 4, y, 4, h);

        g2.setColor(new Color(255, 255, 255, 65));
        g2.drawRect(x + 8, y + 8, w - 16, h - 16);

        g2.setColor(SUN_GOLD);
        g2.fillRect(x + 6, y + 6, 6, 6);
        g2.fillRect(x + w - 12, y + 6, 6, 6);
        g2.fillRect(x + 6, y + h - 12, 6, 6);
        g2.fillRect(x + w - 12, y + h - 12, 6, 6);
    }

    public static void drawPixelBox(Graphics2D g2, int x, int y, int w, int h, Color fill, Color border) {
        g2.setColor(OUTLINE);
        g2.fillRect(x - 2, y - 2, w + 4, h + 4);
        g2.setColor(border);
        g2.fillRect(x, y, w, h);
        g2.setColor(fill);
        g2.fillRect(x + 2, y + 2, w - 4, h - 4);
    }

    private static void drawPixelKeycap(Graphics2D g2, int x, int y, String key, String caption) {
        int kw = PixelFontRenderer.measureWidth(key, 1) + 12;
        drawPixelBox(g2, x, y, kw, 18, new Color(224, 242, 254), AQUA_GLOW);
        PixelFontRenderer.drawCenteredText(g2, key, x + kw / 2, y + 5, 1, OUTLINE, null);
        PixelFontRenderer.drawTextWithShadow(g2, caption, x + kw + 6, y + 5, 1, new Color(186, 230, 253), OUTLINE);
    }

    private static void drawPixelScoreRow(Graphics2D g2, int x, int y, int width, String label, String val, Color valColor) {
        PixelFontRenderer.drawTextWithShadow(g2, label, x, y, 2, new Color(186, 230, 253), OUTLINE);
        int vw = PixelFontRenderer.measureWidth(val, 2);
        PixelFontRenderer.drawTextWithShadow(g2, val, x + width - vw, y, 2, valColor, OUTLINE);
    }

    private static void drawPixelHeart(Graphics2D g2, int x, int y, int s, boolean filled) {
        String[] heart = {
            ".##.##.",
            "#######",
            "#######",
            ".#####.",
            "..###..",
            "...#..."
        };
        for (int r = 0; r < heart.length; r++) {
            for (int c = 0; c < heart[r].length(); c++) {
                if (heart[r].charAt(c) == '#') {
                    g2.setColor(OUTLINE);
                    g2.fillRect(x + c * s - 1, y + r * s - 1, s + 2, s + 2);
                }
            }
        }
        Color main = filled ? CORAL_RED : new Color(48, 64, 96);
        for (int r = 0; r < heart.length; r++) {
            for (int c = 0; c < heart[r].length(); c++) {
                if (heart[r].charAt(c) == '#') {
                    g2.setColor(main);
                    g2.fillRect(x + c * s, y + r * s, s, s);
                }
            }
        }
        if (filled) {
            g2.setColor(new Color(255, 190, 205));
            g2.fillRect(x + s, y + s, s, s);
        }
    }

    private static BombType parseBombType(String raw) {
        if (raw == null) return BombType.NORMAL;
        String up = raw.toUpperCase();
        if (up.contains("PUMP")) return BombType.PUMPED;
        if (up.contains("REM")) return BombType.REMOTE;
        return BombType.NORMAL;
    }

    private static Graphics2D createPixelGraphics(Graphics2D g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        return g2;
    }
}