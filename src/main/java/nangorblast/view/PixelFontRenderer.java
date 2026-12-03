package nangorblast.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.HashMap;
import java.util.Map;

public class PixelFontRenderer {

    private static final Map<Character, String[]> GLYPHS = new HashMap<>();

    static {
        GLYPHS.put('A', new String[]{
            ".###.",
            "#...#",
            "#...#",
            "#####",
            "#...#",
            "#...#",
            "#...#"
        });
        GLYPHS.put('B', new String[]{
            "####.",
            "#...#",
            "#...#",
            "####.",
            "#...#",
            "#...#",
            "####."
        });
        GLYPHS.put('C', new String[]{
            ".###.",
            "#...#",
            "#....",
            "#....",
            "#....",
            "#...#",
            ".###."
        });
        GLYPHS.put('D', new String[]{
            "####.",
            "#...#",
            "#...#",
            "#...#",
            "#...#",
            "#...#",
            "####."
        });
        GLYPHS.put('E', new String[]{
            "#####",
            "#....",
            "#....",
            "####.",
            "#....",
            "#....",
            "#####"
        });
        GLYPHS.put('F', new String[]{
            "#####",
            "#....",
            "#....",
            "####.",
            "#....",
            "#....",
            "#...."
        });
        GLYPHS.put('G', new String[]{
            ".###.",
            "#...#",
            "#....",
            "#.###",
            "#...#",
            "#...#",
            ".####"
        });
        GLYPHS.put('H', new String[]{
            "#...#",
            "#...#",
            "#...#",
            "#####",
            "#...#",
            "#...#",
            "#...#"
        });
        GLYPHS.put('I', new String[]{
            "#####",
            "..#..",
            "..#..",
            "..#..",
            "..#..",
            "..#..",
            "#####"
        });
        GLYPHS.put('J', new String[]{
            "..###",
            "...#.",
            "...#.",
            "...#.",
            "#..#.",
            "#..#.",
            ".##.."
        });
        GLYPHS.put('K', new String[]{
            "#...#",
            "#..#.",
            "#.#..",
            "##...",
            "#.#..",
            "#..#.",
            "#...#"
        });
        GLYPHS.put('L', new String[]{
            "#....",
            "#....",
            "#....",
            "#....",
            "#....",
            "#....",
            "#####"
        });
        GLYPHS.put('M', new String[]{
            "#...#",
            "##.##",
            "#.#.#",
            "#.#.#",
            "#...#",
            "#...#",
            "#...#"
        });
        GLYPHS.put('N', new String[]{
            "#...#",
            "##..#",
            "#.#.#",
            "#..##",
            "#...#",
            "#...#",
            "#...#"
        });
        GLYPHS.put('O', new String[]{
            ".###.",
            "#...#",
            "#...#",
            "#...#",
            "#...#",
            "#...#",
            ".###."
        });
        GLYPHS.put('P', new String[]{
            "####.",
            "#...#",
            "#...#",
            "####.",
            "#....",
            "#....",
            "#...."
        });
        GLYPHS.put('Q', new String[]{
            ".###.",
            "#...#",
            "#...#",
            "#...#",
            "#.#.#",
            "#..#.",
            ".##.#"
        });
        GLYPHS.put('R', new String[]{
            "####.",
            "#...#",
            "#...#",
            "####.",
            "#.#..",
            "#..#.",
            "#...#"
        });
        GLYPHS.put('S', new String[]{
            ".####",
            "#....",
            "#....",
            ".###.",
            "....#",
            "....#",
            "####."
        });
        GLYPHS.put('T', new String[]{
            "#####",
            "..#..",
            "..#..",
            "..#..",
            "..#..",
            "..#..",
            "..#.."
        });
        GLYPHS.put('U', new String[]{
            "#...#",
            "#...#",
            "#...#",
            "#...#",
            "#...#",
            "#...#",
            ".###."
        });
        GLYPHS.put('V', new String[]{
            "#...#",
            "#...#",
            "#...#",
            "#...#",
            ".#.#.",
            ".#.#.",
            "..#.."
        });
        GLYPHS.put('W', new String[]{
            "#...#",
            "#...#",
            "#...#",
            "#.#.#",
            "#.#.#",
            "##.##",
            "#...#"
        });
        GLYPHS.put('X', new String[]{
            "#...#",
            ".#.#.",
            "..#..",
            "..#..",
            "..#..",
            ".#.#.",
            "#...#"
        });
        GLYPHS.put('Y', new String[]{
            "#...#",
            ".#.#.",
            "..#..",
            "..#..",
            "..#..",
            "..#..",
            "..#.."
        });
        GLYPHS.put('Z', new String[]{
            "#####",
            "....#",
            "...#.",
            "..#..",
            ".#...",
            "#....",
            "#####"
        });
        GLYPHS.put('0', new String[]{
            ".###.",
            "#..##",
            "#.#.#",
            "#.#.#",
            "##..#",
            "#...#",
            ".###."
        });
        GLYPHS.put('1', new String[]{
            "..#..",
            ".##..",
            "..#..",
            "..#..",
            "..#..",
            "..#..",
            ".###."
        });
        GLYPHS.put('2', new String[]{
            ".###.",
            "#...#",
            "....#",
            "..##.",
            ".#...",
            "#....",
            "#####"
        });
        GLYPHS.put('3', new String[]{
            "####.",
            "....#",
            "....#",
            ".###.",
            "....#",
            "....#",
            "####."
        });
        GLYPHS.put('4', new String[]{
            "#..#.",
            "#..#.",
            "#..#.",
            "#####",
            "...#.",
            "...#.",
            "...#."
        });
        GLYPHS.put('5', new String[]{
            "#####",
            "#....",
            "#....",
            "####.",
            "....#",
            "....#",
            "####."
        });
        GLYPHS.put('6', new String[]{
            ".###.",
            "#....",
            "#....",
            "####.",
            "#...#",
            "#...#",
            ".###."
        });
        GLYPHS.put('7', new String[]{
            "#####",
            "....#",
            "...#.",
            "..#..",
            "..#..",
            "..#..",
            "..#.."
        });
        GLYPHS.put('8', new String[]{
            ".###.",
            "#...#",
            "#...#",
            ".###.",
            "#...#",
            "#...#",
            ".###."
        });
        GLYPHS.put('9', new String[]{
            ".###.",
            "#...#",
            "#...#",
            ".####",
            "....#",
            "....#",
            ".###."
        });
        GLYPHS.put(':', new String[]{
            ".....",
            "..#..",
            "..#..",
            ".....",
            "..#..",
            "..#..",
            "....."
        });
        GLYPHS.put('-', new String[]{
            ".....",
            ".....",
            ".....",
            ".###.",
            ".....",
            ".....",
            "....."
        });
        GLYPHS.put('/', new String[]{
            "....#",
            "...#.",
            "...#.",
            "..#..",
            ".#...",
            ".#...",
            "#...."
        });
        GLYPHS.put('!', new String[]{
            "..#..",
            "..#..",
            "..#..",
            "..#..",
            "..#..",
            ".....",
            "..#.."
        });
        GLYPHS.put('+', new String[]{
            ".....",
            "..#..",
            "..#..",
            ".###.",
            "..#..",
            "..#..",
            "....."
        });
        GLYPHS.put('[', new String[]{
            ".###.",
            ".#...",
            ".#...",
            ".#...",
            ".#...",
            ".#...",
            ".###."
        });
        GLYPHS.put(']', new String[]{
            ".###.",
            "...#.",
            "...#.",
            "...#.",
            "...#.",
            "...#.",
            ".###."
        });
        GLYPHS.put('(', new String[]{
            "...#.",
            "..#..",
            ".#...",
            ".#...",
            ".#...",
            "..#..",
            "...#."
        });
        GLYPHS.put(')', new String[]{
            ".#...",
            "..#..",
            "...#.",
            "...#.",
            "...#.",
            "..#..",
            ".#..."
        });
        GLYPHS.put('>', new String[]{
            "#....",
            ".#...",
            "..#..",
            "...#.",
            "..#..",
            ".#...",
            "#...."
        });
        GLYPHS.put(' ', new String[]{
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
        int charWidth = 5 * scale;
        int spacing = Math.max(1, scale);
        return text.length() * (charWidth + spacing) - spacing;
    }

    public static int measureHeight(int scale) {
        return 7 * Math.max(1, scale);
    }

    public static void drawText(Graphics2D g, String text, int x, int y, int scale, Color color) {
        if (text == null || text.isEmpty() || color == null) return;
        String upper = text.toUpperCase();
        int cursorX = x;
        int spacing = Math.max(1, scale);

        Color topShine = new Color(
                Math.min(255, color.getRed() + 36),
                Math.min(255, color.getGreen() + 36),
                Math.min(255, color.getBlue() + 36),
                color.getAlpha()
        );

        for (int i = 0; i < upper.length(); i++) {
            char c = upper.charAt(i);
            String[] pattern = GLYPHS.getOrDefault(c, GLYPHS.get(' '));
            for (int r = 0; r < 7; r++) {
                String row = pattern[r];
                g.setColor(r <= 1 && scale >= 2 ? topShine : color);
                for (int col = 0; col < 5; col++) {
                    if (row.charAt(col) == '#') {
                        g.fillRect(cursorX + col * scale, y + r * scale, scale, scale);
                    }
                }
            }
            cursorX += (5 * scale) + spacing;
        }
    }

    public static void drawTextWithShadow(
            Graphics2D g,
            String text,
            int x,
            int y,
            int scale,
            Color mainColor,
            Color shadowColor) {
        if (shadowColor != null) {
            int offset = Math.max(1, scale);
            drawText(g, text, x + offset, y + offset, scale, shadowColor);
        }
        drawText(g, text, x, y, scale, mainColor);
    }

    public static void drawCenteredText(
            Graphics2D g,
            String text,
            int centerX,
            int y,
            int scale,
            Color mainColor,
            Color shadowColor) {
        int width = measureWidth(text, scale);
        drawTextWithShadow(g, text, centerX - (width / 2), y, scale, mainColor, shadowColor);
    }

    public static void drawOutlinedBannerText(
            Graphics2D g,
            String text,
            int centerX,
            int y,
            int scale,
            Color fillColor,
            Color rimColor,
            Color outlineColor) {
        int width = measureWidth(text, scale);
        int x = centerX - (width / 2);
        int o = Math.max(2, scale / 2);

        drawText(g, text, x - o, y, scale, outlineColor);
        drawText(g, text, x + o, y, scale, outlineColor);
        drawText(g, text, x, y - o, scale, outlineColor);
        drawText(g, text, x, y + o, scale, outlineColor);
        drawText(g, text, x + o, y + o + 1, scale, outlineColor);

        drawText(g, text, x, y + Math.max(1, o / 2), scale, rimColor);
        drawText(g, text, x, y, scale, fillColor);
    }
}