package nangorblast.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.HashMap;
import java.util.Map;

public class PixelFontRenderer {

    private static final int GLYPH_W = 5;
    private static final int GLYPH_H = 7;
    private static final int LETTER_SPACING = 1;
    private static final Map<Character, String[]> FONT_MAP = new HashMap<>();

    static {
        FONT_MAP.put('A', new String[]{
            ".###.",
            "#...#",
            "#...#",
            "#####",
            "#...#",
            "#...#",
            "#...#"
        });
        FONT_MAP.put('B', new String[]{
            "####.",
            "#...#",
            "#...#",
            "####.",
            "#...#",
            "#...#",
            "####."
        });
        FONT_MAP.put('C', new String[]{
            ".###.",
            "#...#",
            "#....",
            "#....",
            "#....",
            "#...#",
            ".###."
        });
        FONT_MAP.put('D', new String[]{
            "####.",
            "#...#",
            "#...#",
            "#...#",
            "#...#",
            "#...#",
            "####."
        });
        FONT_MAP.put('E', new String[]{
            "#####",
            "#....",
            "#....",
            "####.",
            "#....",
            "#....",
            "#####"
        });
        FONT_MAP.put('F', new String[]{
            "#####",
            "#....",
            "#....",
            "####.",
            "#....",
            "#....",
            "#...."
        });
        FONT_MAP.put('G', new String[]{
            ".###.",
            "#...#",
            "#....",
            "#..##",
            "#...#",
            "#...#",
            ".####"
        });
        FONT_MAP.put('H', new String[]{
            "#...#",
            "#...#",
            "#...#",
            "#####",
            "#...#",
            "#...#",
            "#...#"
        });
        FONT_MAP.put('I', new String[]{
            ".###.",
            "..#..",
            "..#..",
            "..#..",
            "..#..",
            "..#..",
            ".###."
        });
        FONT_MAP.put('J', new String[]{
            "..###",
            "...#.",
            "...#.",
            "...#.",
            "#..#.",
            "#..#.",
            ".##.."
        });
        FONT_MAP.put('K', new String[]{
            "#...#",
            "#..#.",
            "#.#..",
            "##...",
            "#.#..",
            "#..#.",
            "#...#"
        });
        FONT_MAP.put('L', new String[]{
            "#....",
            "#....",
            "#....",
            "#....",
            "#....",
            "#....",
            "#####"
        });
        FONT_MAP.put('M', new String[]{
            "#...#",
            "##.##",
            "#.#.#",
            "#...#",
            "#...#",
            "#...#",
            "#...#"
        });
        FONT_MAP.put('N', new String[]{
            "#...#",
            "##..#",
            "#.#.#",
            "#..##",
            "#...#",
            "#...#",
            "#...#"
        });
        FONT_MAP.put('O', new String[]{
            ".###.",
            "#...#",
            "#...#",
            "#...#",
            "#...#",
            "#...#",
            ".###."
        });
        FONT_MAP.put('P', new String[]{
            "####.",
            "#...#",
            "#...#",
            "####.",
            "#....",
            "#....",
            "#...."
        });
        FONT_MAP.put('Q', new String[]{
            ".###.",
            "#...#",
            "#...#",
            "#...#",
            "#.#.#",
            "#..#.",
            ".##.#"
        });
        FONT_MAP.put('R', new String[]{
            "####.",
            "#...#",
            "#...#",
            "####.",
            "#.#..",
            "#..#.",
            "#...#"
        });
        FONT_MAP.put('S', new String[]{
            ".####",
            "#....",
            "#....",
            ".###.",
            "....#",
            "....#",
            "####."
        });
        FONT_MAP.put('T', new String[]{
            "#####",
            "..#..",
            "..#..",
            "..#..",
            "..#..",
            "..#..",
            "..#.."
        });
        FONT_MAP.put('U', new String[]{
            "#...#",
            "#...#",
            "#...#",
            "#...#",
            "#...#",
            "#...#",
            ".###."
        });
        FONT_MAP.put('V', new String[]{
            "#...#",
            "#...#",
            "#...#",
            "#...#",
            ".#.#.",
            ".#.#.",
            "..#.."
        });
        FONT_MAP.put('W', new String[]{
            "#...#",
            "#...#",
            "#...#",
            "#...#",
            "#.#.#",
            "##.##",
            "#...#"
        });
        FONT_MAP.put('X', new String[]{
            "#...#",
            "#...#",
            ".#.#.",
            "..#..",
            ".#.#.",
            "#...#",
            "#...#"
        });
        FONT_MAP.put('Y', new String[]{
            "#...#",
            "#...#",
            ".#.#.",
            "..#..",
            "..#..",
            "..#..",
            "..#.."
        });
        FONT_MAP.put('Z', new String[]{
            "#####",
            "....#",
            "...#.",
            "..#..",
            ".#...",
            "#....",
            "#####"
        });

        FONT_MAP.put('0', new String[]{
            ".###.",
            "#..##",
            "#.#.#",
            "#.#.#",
            "##..#",
            "#...#",
            ".###."
        });
        FONT_MAP.put('1', new String[]{
            "..#..",
            ".##..",
            "..#..",
            "..#..",
            "..#..",
            "..#..",
            ".###."
        });
        FONT_MAP.put('2', new String[]{
            ".###.",
            "#...#",
            "....#",
            "..##.",
            ".#...",
            "#....",
            "#####"
        });
        FONT_MAP.put('3', new String[]{
            "####.",
            "....#",
            "....#",
            ".###.",
            "....#",
            "....#",
            "####."
        });
        FONT_MAP.put('4', new String[]{
            "#...#",
            "#...#",
            "#...#",
            "#####",
            "....#",
            "....#",
            "....#"
        });
        FONT_MAP.put('5', new String[]{
            "#####",
            "#....",
            "####.",
            "....#",
            "....#",
            "#...#",
            ".###."
        });
        FONT_MAP.put('6', new String[]{
            ".###.",
            "#....",
            "####.",
            "#...#",
            "#...#",
            "#...#",
            ".###."
        });
        FONT_MAP.put('7', new String[]{
            "#####",
            "....#",
            "...#.",
            "..#..",
            ".#...",
            ".#...",
            ".#..."
        });
        FONT_MAP.put('8', new String[]{
            ".###.",
            "#...#",
            "#...#",
            ".###.",
            "#...#",
            "#...#",
            ".###."
        });
        FONT_MAP.put('9', new String[]{
            ".###.",
            "#...#",
            "#...#",
            ".####",
            "....#",
            "....#",
            ".###."
        });

        FONT_MAP.put(':', new String[]{
            ".....",
            "..#..",
            "..#..",
            ".....",
            "..#..",
            "..#..",
            "....."
        });
        FONT_MAP.put('.', new String[]{
            ".....",
            ".....",
            ".....",
            ".....",
            ".....",
            "..#..",
            "..#.."
        });
        FONT_MAP.put(',', new String[]{
            ".....",
            ".....",
            ".....",
            ".....",
            "..#..",
            "..#..",
            ".#..."
        });
        FONT_MAP.put('-', new String[]{
            ".....",
            ".....",
            ".....",
            ".###.",
            ".....",
            ".....",
            "....."
        });
        FONT_MAP.put('+', new String[]{
            ".....",
            "..#..",
            "..#..",
            "#####",
            "..#..",
            "..#..",
            "....."
        });
        FONT_MAP.put('!', new String[]{
            "..#..",
            "..#..",
            "..#..",
            "..#..",
            "..#..",
            ".....",
            "..#.."
        });
        FONT_MAP.put('?', new String[]{
            ".###.",
            "#...#",
            "....#",
            "..##.",
            "..#..",
            ".....",
            "..#.."
        });
        FONT_MAP.put('/', new String[]{
            "....#",
            "....#",
            "...#.",
            "..#..",
            ".#...",
            "#....",
            "#...."
        });
        FONT_MAP.put('(', new String[]{
            "...#.",
            "..#..",
            ".#...",
            ".#...",
            ".#...",
            "..#..",
            "...#."
        });
        FONT_MAP.put(')', new String[]{
            ".#...",
            "..#..",
            "...#.",
            "...#.",
            "...#.",
            "..#..",
            ".#..."
        });
        FONT_MAP.put('[', new String[]{
            ".###.",
            ".#...",
            ".#...",
            ".#...",
            ".#...",
            ".#...",
            ".###."
        });
        FONT_MAP.put(']', new String[]{
            ".###.",
            "...#.",
            "...#.",
            "...#.",
            "...#.",
            "...#.",
            ".###."
        });
        FONT_MAP.put('%', new String[]{
            "##..#",
            "##.#.",
            "...#.",
            "..#..",
            ".#...",
            ".#.##",
            "#..##"
        });
        FONT_MAP.put('*', new String[]{
            ".....",
            ".#.#.",
            "..#..",
            "#####",
            "..#..",
            ".#.#.",
            "....."
        });
        FONT_MAP.put('=', new String[]{
            ".....",
            ".....",
            "#####",
            ".....",
            "#####",
            ".....",
            "....."
        });
        FONT_MAP.put('|', new String[]{
            "..#..",
            "..#..",
            "..#..",
            "..#..",
            "..#..",
            "..#..",
            "..#.."
        });
        FONT_MAP.put('_', new String[]{
            ".....",
            ".....",
            ".....",
            ".....",
            ".....",
            ".....",
            "#####"
        });
        FONT_MAP.put(' ', new String[]{
            ".....",
            ".....",
            ".....",
            ".....",
            ".....",
            ".....",
            "....."
        });
    }

    public static int measureWidth(String text, int scale) {
        if (text == null || text.isEmpty()) return 0;
        int s = Math.max(1, scale);
        return (text.length() * (GLYPH_W + LETTER_SPACING) - LETTER_SPACING) * s;
    }

    public static int measureHeight(int scale) {
        return GLYPH_H * Math.max(1, scale);
    }

    public static void drawText(Graphics2D g, String text, int x, int y, int scale, Color color) {
        drawTextWithShadow(g, text, x, y, scale, color, null);
    }

    public static void drawTextWithShadow(
            Graphics2D g,
            String text,
            int x,
            int y,
            int scale,
            Color mainColor,
            Color shadowColor) {
        if (text == null || text.isEmpty()) return;
        int s = Math.max(1, scale);
        String upper = text.toUpperCase();

        Object oldAA = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        if (shadowColor != null) {
            renderRaw(g, upper, x + s, y + s, s, shadowColor, shadowColor);
        }
        renderRaw(g, upper, x, y, s, mainColor, mainColor);

        if (oldAA != null) {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldAA);
        }
    }

    public static void drawCenteredText(
            Graphics2D g,
            String text,
            int centerX,
            int y,
            int scale,
            Color mainColor,
            Color shadowColor) {
        int w = measureWidth(text, scale);
        drawTextWithShadow(g, text, centerX - w / 2, y, scale, mainColor, shadowColor);
    }

    public static void drawOutlinedBannerText(
            Graphics2D g,
            String text,
            int centerX,
            int y,
            int scale,
            Color topHalfColor,
            Color bottomHalfColor,
            Color outlineColor) {
        if (text == null || text.isEmpty()) return;
        int s = Math.max(1, scale);
        String upper = text.toUpperCase();
        int w = measureWidth(upper, s);
        int x = centerX - w / 2;

        Object oldAA = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        if (outlineColor != null) {
            for (int ox = -s; ox <= s; ox += s) {
                for (int oy = -s; oy <= s; oy += s) {
                    if (ox != 0 || oy != 0) {
                        renderRaw(g, upper, x + ox, y + oy, s, outlineColor, outlineColor);
                    }
                }
            }
            renderRaw(g, upper, x + s, y + s * 2, s, outlineColor, outlineColor);
        }

        renderRaw(g, upper, x, y, s, topHalfColor, bottomHalfColor);

        if (oldAA != null) {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldAA);
        }
    }

    private static void renderRaw(
            Graphics2D g,
            String upper,
            int startX,
            int startY,
            int scale,
            Color topColor,
            Color bottomColor) {
        int cursorX = startX;
        int stepX = (GLYPH_W + LETTER_SPACING) * scale;

        for (int i = 0; i < upper.length(); i++) {
            char ch = upper.charAt(i);
            String[] glyph = FONT_MAP.getOrDefault(ch, FONT_MAP.get('?'));
            for (int row = 0; row < GLYPH_H; row++) {
                String line = glyph[row];
                g.setColor(row < 3 ? topColor : bottomColor);
                for (int col = 0; col < GLYPH_W; col++) {
                    if (line.charAt(col) == '#') {
                        g.fillRect(cursorX + col * scale, startY + row * scale, scale, scale);
                    }
                }
            }
            cursorX += stepX;
        }
    }
}