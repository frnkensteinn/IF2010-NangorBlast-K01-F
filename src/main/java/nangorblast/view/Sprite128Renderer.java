package nangorblast.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import nangorblast.model.bomb.BombType;

public class Sprite128Renderer {

    public static final int SPRITE_SIZE = 128;
    private static final int UNIT = 2;

    public enum CharacterType {
        PLAYER,
        PLAYER_COOP,
        ENEMY_PATROL,
        ENEMY_SPEEDSTER,
        ENEMY_TANK,
        ENEMY_PHANTOM,
        BOSS_LEVIATHAN
    }

    public enum Direction {
        DOWN,
        UP,
        LEFT,
        RIGHT
    }

    public enum ActionState {
        IDLE,
        WALK,
        PLACE_BOMB,
        HURT
    }

    private static final Color OUTLINE = new Color(14, 24, 46);
    private static final Color SHADOW = new Color(8, 22, 48, 95);
    private static final Color WHITE = new Color(250, 253, 255);
    private static final Color SKIN = new Color(255, 218, 182);
    private static final Color SKIN_SHADE = new Color(228, 178, 138);
    private static final Color HAIR_BROWN = new Color(68, 44, 34);
    private static final Color HAIR_LIGHT = new Color(112, 74, 54);

    private static final Color AQUA_MAIN = new Color(14, 165, 233);
    private static final Color AQUA_DARK = new Color(3, 105, 161);
    private static final Color AQUA_LIGHT = new Color(125, 211, 252);
    private static final Color SUN_GOLD = new Color(250, 204, 21);
    private static final Color SUN_GOLD_DARK = new Color(202, 138, 4);

    private static final Color COOP_MAIN = new Color(16, 185, 129);
    private static final Color COOP_DARK = new Color(4, 120, 87);
    private static final Color COOP_LIGHT = new Color(110, 231, 183);

    private static final Color CRAB_SHELL = new Color(249, 115, 22);
    private static final Color CRAB_DARK = new Color(194, 65, 12);
    private static final Color CRAB_LIGHT = new Color(253, 186, 116);

    private static final Color RAY_BODY = new Color(30, 58, 138);
    private static final Color RAY_DARK = new Color(23, 37, 84);
    private static final Color RAY_NEON = new Color(34, 211, 238);

    private static final Color REEF_STONE = new Color(71, 85, 105);
    private static final Color REEF_DARK = new Color(30, 41, 59);
    private static final Color REEF_MOSS = new Color(34, 197, 94);
    private static final Color CORAL_PINK = new Color(244, 63, 94);
    private static final Color CORAL_DARK = new Color(159, 18, 57);

    private static final Color JELLY_MAIN = new Color(168, 85, 247);
    private static final Color JELLY_DARK = new Color(107, 33, 168);
    private static final Color JELLY_GLOW = new Color(232, 121, 249);

    private static final Color LEVIATHAN_BODY = new Color(29, 78, 216);
    private static final Color LEVIATHAN_DARK = new Color(23, 37, 84);
    private static final Color LEVIATHAN_FIN = new Color(56, 189, 248);

    private static final Map<String, BufferedImage> CACHE = new HashMap<>();

    public static BufferedImage getCharacterSprite(
            CharacterType type,
            Direction dir,
            ActionState state,
            int frame) {
        int f = Math.floorMod(frame, 6);
        String key = "CHAR_" + type.name() + "_" + dir.name() + "_" + state.name() + "_" + f;
        return CACHE.computeIfAbsent(key, k -> renderCharacter(type, dir, state, f));
    }

    public static BufferedImage getBombSprite(int frame) {
        return getBombSprite(BombType.NORMAL, frame);
    }

    public static BufferedImage getBombSprite(BombType type, int frame) {
        BombType safeType = (type != null) ? type : BombType.NORMAL;
        int f = Math.floorMod(frame, 6);
        String key = "BOMB_" + safeType.name() + "_" + f;
        return CACHE.computeIfAbsent(key, k -> renderBomb(safeType, f));
    }

    public static BufferedImage getExplosionTileSprite(int frame, boolean isCenter) {
        int f = Math.floorMod(frame, 6);
        String key = "EXP_" + (isCenter ? "CENTER_" : "ARM_") + f;
        return CACHE.computeIfAbsent(key, k -> renderExplosionTile(f, isCenter));
    }

    public static BufferedImage getTileSprite(char tile, int animFrame) {
        int f = Math.floorMod(animFrame, 4);
        String key = "TILE_" + tile + "_" + f;
        return CACHE.computeIfAbsent(key, k -> renderTile(tile, f));
    }

    private static BufferedImage renderCharacter(
            CharacterType type,
            Direction dir,
            ActionState state,
            int frame) {
        BufferedImage img = new BufferedImage(SPRITE_SIZE, SPRITE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);

        switch (type) {
            case PLAYER:
                drawResortBomber(g, dir, state, frame, AQUA_MAIN, AQUA_DARK, AQUA_LIGHT, SUN_GOLD);
                break;
            case PLAYER_COOP:
                drawResortBomber(g, dir, state, frame, COOP_MAIN, COOP_DARK, COOP_LIGHT, CORAL_PINK);
                break;
            case ENEMY_PATROL:
                drawCoralCrab(g, dir, state, frame);
                break;
            case ENEMY_SPEEDSTER:
                drawJetRay(g, dir, state, frame);
                break;
            case ENEMY_TANK:
                drawReefGolem(g, dir, state, frame);
                break;
            case ENEMY_PHANTOM:
                drawAbyssalJelly(g, dir, state, frame);
                break;
            case BOSS_LEVIATHAN:
                drawLeviathanBoss(g, dir, state, frame);
                break;
        }

        g.dispose();
        return img;
    }

    private static void drawResortBomber(
            Graphics2D g,
            Direction dir,
            ActionState state,
            int frame,
            Color suitMain,
            Color suitDark,
            Color suitLight,
            Color accent) {
        double phase = (frame / 6.0) * Math.PI * 2.0;
        int bobY = 0;
        int stride = 0;
        int armSwing = 0;

        if (state == ActionState.IDLE) {
            bobY = (int) Math.round(Math.sin(phase));
        } else if (state == ActionState.WALK) {
            bobY = (int) Math.round(-Math.abs(Math.sin(phase)) * 2.0);
            stride = (int) Math.round(Math.sin(phase) * 4.0);
            armSwing = (int) Math.round(-Math.sin(phase) * 3.0);
        } else if (state == ActionState.PLACE_BOMB) {
            int[] crouch = {2, 5, 6, 4, 2, 0};
            bobY = crouch[frame];
        } else if (state == ActionState.HURT) {
            bobY = (frame % 2 == 0) ? -2 : 2;
        }

        px(g, 16, 56, 32, 4, SHADOW);
        px(g, 19, 55, 26, 6, SHADOW);

        if (state == ActionState.WALK && (frame == 1 || frame == 4)) {
            drawWaterSplash(g, dir == Direction.RIGHT ? 14 : 46, 56, 3);
        }

        if (dir == Direction.LEFT || dir == Direction.RIGHT) {
            drawBomberSide(g, dir == Direction.RIGHT, state, frame, bobY, stride, armSwing, suitMain, suitDark, suitLight, accent);
        } else {
            drawBomberFrontBack(g, dir == Direction.UP, state, frame, bobY, stride, armSwing, suitMain, suitDark, suitLight, accent);
        }

        if (state == ActionState.PLACE_BOMB) {
            drawHydroBombDrop(g, dir, frame, accent);
        }

        if (state == ActionState.HURT) {
            drawBubbleDaze(g, frame, 32, 9 + bobY);
        }
    }

    private static void drawBomberFrontBack(
            Graphics2D g,
            boolean isBack,
            ActionState state,
            int frame,
            int bobY,
            int stride,
            int armSwing,
            Color suitMain,
            Color suitDark,
            Color suitLight,
            Color accent) {
        int leftLegY = 47 + Math.max(0, -stride / 2);
        int rightLegY = 47 + Math.max(0, stride / 2);
        int leftBootY = 51 + (stride < 0 ? -3 : 0);
        int rightBootY = 51 + (stride > 0 ? -3 : 0);

        outlinedBox(g, 21, leftLegY + bobY / 2, 8, 7, REEF_DARK, OUTLINE);
        outlinedBox(g, 35, rightLegY + bobY / 2, 8, 7, REEF_DARK, OUTLINE);

        drawAquaBoot(g, 19, leftBootY, 11, 7, suitMain, accent);
        drawAquaBoot(g, 34, rightBootY, 11, 7, suitMain, accent);

        outlinedBox(g, 19, 32 + bobY, 26, 17, suitMain, OUTLINE);
        px(g, 22, 34 + bobY, 20, 4, suitLight);
        px(g, 28, 33 + bobY, 8, 14, REEF_DARK);
        px(g, 30, 34 + bobY, 4, 12, accent);

        outlinedBox(g, 19, 43 + bobY, 26, 4, REEF_DARK, OUTLINE);
        outlinedBox(g, 28, 42 + bobY, 8, 6, accent, OUTLINE);

        int scarfSway = (state == ActionState.WALK) ? (int) Math.round(Math.sin((frame / 6.0) * Math.PI * 2.0) * 2) : 0;
        outlinedBox(g, 18, 29 + bobY, 28, 5, accent, OUTLINE);

        if (isBack) {
            outlinedBox(g, 23, 33 + bobY, 8, 13, REEF_STONE, OUTLINE);
            outlinedBox(g, 33, 33 + bobY, 8, 13, REEF_STONE, OUTLINE);
            px(g, 25, 35 + bobY, 4, 8, suitLight);
            px(g, 35, 35 + bobY, 4, 8, suitLight);
            outlinedBox(g, 37 + scarfSway, 32 + bobY, 6, 10, accent, OUTLINE);
        }

        int leftArmY = 34 + bobY + armSwing;
        int rightArmY = 34 + bobY - armSwing;
        if (state == ActionState.PLACE_BOMB) {
            int reach = (frame <= 2) ? 6 : 2;
            leftArmY = 34 + bobY + reach;
            rightArmY = 34 + bobY + reach;
        }
        outlinedBox(g, 12, leftArmY, 7, 9, suitMain, OUTLINE);
        outlinedBox(g, 11, leftArmY + 7, 8, 7, REEF_DARK, OUTLINE);
        px(g, 12, leftArmY + 7, 6, 2, accent);

        outlinedBox(g, 45, rightArmY, 7, 9, suitMain, OUTLINE);
        outlinedBox(g, 45, rightArmY + 7, 8, 7, REEF_DARK, OUTLINE);
        px(g, 46, rightArmY + 7, 6, 2, accent);

        outlinedOval(g, 18, 12 + bobY, 28, 20, SKIN, SKIN_SHADE, WHITE, OUTLINE);

        if (isBack) {
            outlinedOval(g, 17, 9 + bobY, 30, 18, HAIR_BROWN, OUTLINE, HAIR_LIGHT, OUTLINE);
            outlinedBox(g, 17, 15 + bobY, 30, 4, REEF_DARK, OUTLINE);
            outlinedBox(g, 28, 14 + bobY, 8, 6, accent, OUTLINE);
        } else {
            drawBomberFace(g, state, 21, 18 + bobY);
            outlinedOval(g, 17, 8 + bobY, 30, 11, HAIR_BROWN, OUTLINE, HAIR_LIGHT, OUTLINE);
            drawDiveGogglesFront(g, 18, 11 + bobY, suitMain, accent);
        }
    }

    private static void drawBomberSide(
            Graphics2D g,
            boolean facingRight,
            ActionState state,
            int frame,
            int bobY,
            int stride,
            int armSwing,
            Color suitMain,
            Color suitDark,
            Color suitLight,
            Color accent) {
        int dirSign = facingRight ? 1 : -1;
        int backLegX = 28 - stride * dirSign;
        int frontLegX = 28 + stride * dirSign;

        outlinedBox(g, backLegX, 46 + bobY / 2, 8, 8, REEF_DARK, OUTLINE);
        drawAquaBoot(g, backLegX - (facingRight ? 1 : 3), 51 - Math.abs(stride / 3), 12, 7, suitDark, accent);

        int tankX = facingRight ? 15 : 40;
        outlinedBox(g, tankX, 32 + bobY, 9, 14, REEF_STONE, OUTLINE);
        px(g, tankX + 2, 34 + bobY, 5, 8, suitLight);

        outlinedBox(g, 22, 32 + bobY, 20, 16, suitMain, OUTLINE);
        px(g, 24, 34 + bobY, 16, 4, suitLight);
        outlinedBox(g, 22, 43 + bobY, 20, 4, REEF_DARK, OUTLINE);
        outlinedBox(g, facingRight ? 34 : 24, 42 + bobY, 6, 6, accent, OUTLINE);

        outlinedBox(g, frontLegX, 46 + bobY / 2, 8, 8, REEF_DARK, OUTLINE);
        drawAquaBoot(g, frontLegX - (facingRight ? 1 : 3), 52 - (stride * dirSign > 0 ? 3 : 0), 12, 7, suitMain, accent);

        outlinedBox(g, 20, 29 + bobY, 24, 5, accent, OUTLINE);

        outlinedOval(g, 20, 12 + bobY, 24, 20, SKIN, SKIN_SHADE, WHITE, OUTLINE);

        int eyeX = facingRight ? 35 : 23;
        if (state == ActionState.HURT) {
            px(g, eyeX, 21 + bobY, 6, 2, OUTLINE);
            px(g, eyeX + 2, 19 + bobY, 2, 6, OUTLINE);
        } else {
            outlinedBox(g, eyeX, 18 + bobY, 6, 8, WHITE, OUTLINE);
            px(g, facingRight ? eyeX + 3 : eyeX + 1, 20 + bobY, 3, 5, suitDark);
            px(g, facingRight ? eyeX + 3 : eyeX + 2, 19 + bobY, 2, 2, WHITE);
        }

        outlinedOval(g, 19, 8 + bobY, 26, 12, HAIR_BROWN, OUTLINE, HAIR_LIGHT, OUTLINE);
        outlinedBox(g, 19, 13 + bobY, 26, 4, REEF_DARK, OUTLINE);
        int goggleX = facingRight ? 34 : 18;
        outlinedBox(g, goggleX, 11 + bobY, 12, 7, accent, OUTLINE);
        px(g, goggleX + 2, 12 + bobY, 8, 4, AQUA_LIGHT);
        px(g, goggleX + 3, 12 + bobY, 3, 2, WHITE);

        int armX = 27 + armSwing * dirSign;
        int armY = 34 + bobY;
        if (state == ActionState.PLACE_BOMB) {
            armX = facingRight ? 35 : 19;
            armY = 38 + bobY;
        }
        outlinedBox(g, armX, armY, 8, 9, suitLight, OUTLINE);
        outlinedBox(g, armX - 1, armY + 7, 9, 7, REEF_DARK, OUTLINE);
    }

    private static void drawBomberFace(Graphics2D g, ActionState state, int x, int y) {
        if (state == ActionState.HURT) {
            px(g, x + 3, y + 2, 6, 2, OUTLINE);
            px(g, x + 5, y, 2, 6, OUTLINE);
            px(g, x + 13, y + 2, 6, 2, OUTLINE);
            px(g, x + 15, y, 2, 6, OUTLINE);
            outlinedBox(g, x + 8, y + 8, 6, 4, CORAL_PINK, OUTLINE);
            return;
        }
        outlinedBox(g, x + 3, y, 6, 8, WHITE, OUTLINE);
        outlinedBox(g, x + 13, y, 6, 8, WHITE, OUTLINE);
        px(g, x + 5, y + 2, 3, 5, AQUA_DARK);
        px(g, x + 14, y + 2, 3, 5, AQUA_DARK);
        px(g, x + 5, y + 2, 2, 2, WHITE);
        px(g, x + 14, y + 2, 2, 2, WHITE);
        px(g, x + 8, y + 9, 6, 2, CORAL_PINK);
    }

    private static void drawDiveGogglesFront(Graphics2D g, int x, int y, Color frameColor, Color accent) {
        outlinedBox(g, x, y + 1, 28, 6, accent, OUTLINE);
        outlinedBox(g, x + 2, y, 10, 8, frameColor, OUTLINE);
        outlinedBox(g, x + 16, y, 10, 8, frameColor, OUTLINE);
        px(g, x + 4, y + 2, 6, 4, AQUA_LIGHT);
        px(g, x + 18, y + 2, 6, 4, AQUA_LIGHT);
        px(g, x + 5, y + 2, 2, 2, WHITE);
        px(g, x + 19, y + 2, 2, 2, WHITE);
    }

    private static void drawAquaBoot(Graphics2D g, int x, int y, int w, int h, Color main, Color accent) {
        outlinedBox(g, x, y, w, h, main, OUTLINE);
        px(g, x + 1, y + h - 2, w - 2, 2, WHITE);
        px(g, x + 2, y + 1, w - 4, 2, accent);
    }

    private static void drawHydroBombDrop(Graphics2D g, Direction dir, int frame, Color accent) {
        int bx = 25;
        int by = 41;
        if (dir == Direction.LEFT) {
            bx = 8;
            by = 42;
        } else if (dir == Direction.RIGHT) {
            bx = 42;
            by = 42;
        } else if (dir == Direction.UP) {
            bx = 25;
            by = 34;
        }
        int[] drop = {-5, 0, 4, 5, 4, 4};
        by += drop[frame];

        outlinedOval(g, bx, by, 14, 14, REEF_DARK, OUTLINE, AQUA_MAIN, OUTLINE);
        outlinedOval(g, bx + 4, by + 4, 6, 6, AQUA_LIGHT, AQUA_DARK, WHITE, OUTLINE);
        outlinedBox(g, bx + 5, by - 2, 4, 3, accent, OUTLINE);
        px(g, bx + 6, by - 6, 2, 4, WHITE);
        px(g, bx + 5, by - 8, 4, 3, (frame % 2 == 0) ? SUN_GOLD : CORAL_PINK);

        if (frame == 2 || frame == 3) {
            drawWaterSplash(g, bx - 2, by + 11, 3);
            drawWaterSplash(g, bx + 14, by + 11, 3);
        }
    }

    private static void drawCoralCrab(Graphics2D g, Direction dir, ActionState state, int frame) {
        double phase = (frame / 6.0) * Math.PI * 2.0;
        int bob = (int) Math.round(Math.sin(phase) * 2.0);
        int legShift = (state == ActionState.WALK) ? (int) Math.round(Math.cos(phase) * 3.0) : 0;

        px(g, 13, 55, 38, 5, SHADOW);

        outlinedBox(g, 13, 44 + legShift, 5, 11, CRAB_DARK, OUTLINE);
        outlinedBox(g, 21, 45 - legShift, 5, 11, CRAB_DARK, OUTLINE);
        outlinedBox(g, 38, 45 + legShift, 5, 11, CRAB_DARK, OUTLINE);
        outlinedBox(g, 46, 44 - legShift, 5, 11, CRAB_DARK, OUTLINE);

        int clawLift = (frame % 2 == 0) ? -2 : 1;
        outlinedOval(g, 5, 24 + bob + clawLift, 13, 14, CRAB_SHELL, CRAB_DARK, CRAB_LIGHT, OUTLINE);
        px(g, 9, 24 + bob + clawLift, 3, 6, OUTLINE);
        outlinedOval(g, 46, 24 + bob - clawLift, 13, 14, CRAB_SHELL, CRAB_DARK, CRAB_LIGHT, OUTLINE);
        px(g, 52, 24 + bob - clawLift, 3, 6, OUTLINE);

        outlinedOval(g, 12, 20 + bob, 40, 28, CRAB_SHELL, CRAB_DARK, CRAB_LIGHT, OUTLINE);
        px(g, 18, 40 + bob, 28, 5, SUN_GOLD);

        outlinedBox(g, 21, 11 + bob, 4, 11, CRAB_DARK, OUTLINE);
        outlinedBox(g, 39, 11 + bob, 4, 11, CRAB_DARK, OUTLINE);
        outlinedOval(g, 18, 7 + bob, 10, 10, WHITE, AQUA_LIGHT, WHITE, OUTLINE);
        outlinedOval(g, 36, 7 + bob, 10, 10, WHITE, AQUA_LIGHT, WHITE, OUTLINE);

        if (dir != Direction.UP) {
            int lookX = (dir == Direction.RIGHT) ? 2 : (dir == Direction.LEFT ? -2 : 0);
            px(g, 22 + lookX, 10 + bob, 3, 4, OUTLINE);
            px(g, 40 + lookX, 10 + bob, 3, 4, OUTLINE);
            outlinedBox(g, 23 + lookX, 32 + bob, 18, 6, REEF_DARK, OUTLINE);
            px(g, 25 + lookX, 33 + bob, 3, 3, WHITE);
            px(g, 31 + lookX, 33 + bob, 3, 3, WHITE);
            px(g, 36 + lookX, 33 + bob, 3, 3, WHITE);
        }
    }

    private static void drawJetRay(Graphics2D g, Direction dir, ActionState state, int frame) {
        double phase = (frame / 6.0) * Math.PI * 2.0;
        int hover = (int) Math.round(Math.sin(phase) * 3.0);
        int wingFlap = (int) Math.round(Math.cos(phase) * 4.0);

        px(g, 17, 56, 30, 4, SHADOW);

        drawTriangle(g, 32, 38 + hover, 26, 56 + hover, 38, 56 + hover, RAY_DARK, OUTLINE);
        px(g, 30, 52 + hover, 4, 5, (frame % 2 == 0) ? RAY_NEON : WHITE);

        drawTriangle(g, 6, 28 + hover + wingFlap, 22, 18 + hover, 22, 40 + hover, RAY_BODY, OUTLINE);
        drawTriangle(g, 58, 28 + hover + wingFlap, 42, 18 + hover, 42, 40 + hover, RAY_BODY, OUTLINE);
        px(g, 11, 28 + hover + wingFlap, 8, 3, RAY_NEON);
        px(g, 45, 28 + hover + wingFlap, 8, 3, RAY_NEON);

        outlinedOval(g, 16, 14 + hover, 32, 30, RAY_BODY, RAY_DARK, AQUA_MAIN, OUTLINE);
        drawTriangle(g, 32, 7 + hover, 26, 18 + hover, 38, 18 + hover, RAY_NEON, OUTLINE);

        if (dir != Direction.UP) {
            int shift = (dir == Direction.RIGHT) ? 4 : (dir == Direction.LEFT ? -4 : 0);
            outlinedBox(g, 20 + shift, 23 + hover, 24, 9, REEF_DARK, OUTLINE);
            px(g, 22 + shift, 25 + hover, 8, 5, RAY_NEON);
            px(g, 34 + shift, 25 + hover, 8, 5, RAY_NEON);
            px(g, 24 + shift, 26 + hover, 3, 2, WHITE);
            px(g, 36 + shift, 26 + hover, 3, 2, WHITE);
        }

        if (state == ActionState.WALK) {
            drawWaterSplash(g, 12, 46, 3);
            drawWaterSplash(g, 52, 46, 3);
        }
    }

    private static void drawReefGolem(Graphics2D g, Direction dir, ActionState state, int frame) {
        double phase = (frame / 6.0) * Math.PI * 2.0;
        int stomp = (state == ActionState.WALK) ? (int) Math.abs(Math.sin(phase) * 2.0) : 0;
        int leftFoot = (state == ActionState.WALK) ? (int) Math.round(Math.sin(phase) * 3.0) : 0;

        px(g, 10, 55, 44, 6, SHADOW);

        outlinedBox(g, 14, 46 + Math.max(0, leftFoot), 13, 10, REEF_DARK, OUTLINE);
        outlinedBox(g, 37, 46 + Math.max(0, -leftFoot), 13, 10, REEF_DARK, OUTLINE);

        outlinedOval(g, 10, 16 + stomp, 44, 34, REEF_STONE, REEF_DARK, AQUA_LIGHT, OUTLINE);
        outlinedOval(g, 13, 14 + stomp, 38, 13, REEF_MOSS, COOP_DARK, COOP_LIGHT, OUTLINE);

        drawTriangle(g, 18, 9 + stomp, 14, 19 + stomp, 24, 19 + stomp, CORAL_PINK, OUTLINE);
        drawTriangle(g, 46, 9 + stomp, 40, 19 + stomp, 50, 19 + stomp, SUN_GOLD, OUTLINE);

        outlinedBox(g, 6, 27 + stomp, 10, 15, REEF_STONE, OUTLINE);
        outlinedBox(g, 48, 27 + stomp, 10, 15, REEF_STONE, OUTLINE);

        if (dir != Direction.UP) {
            int shift = (dir == Direction.RIGHT) ? 4 : (dir == Direction.LEFT ? -4 : 0);
            outlinedBox(g, 19 + shift, 25 + stomp, 26, 14, REEF_DARK, OUTLINE);
            px(g, 22 + shift, 28 + stomp, 7, 5, RAY_NEON);
            px(g, 35 + shift, 28 + stomp, 7, 5, RAY_NEON);
            px(g, 24 + shift, 29 + stomp, 3, 2, WHITE);
            px(g, 37 + shift, 29 + stomp, 3, 2, WHITE);
        }
    }

    private static void drawAbyssalJelly(Graphics2D g, Direction dir, ActionState state, int frame) {
        double phase = (frame / 6.0) * Math.PI * 2.0;
        int hover = (int) Math.round(Math.sin(phase) * 3.0);
        int sway = (int) Math.round(Math.cos(phase) * 3.0);

        px(g, 18, 56, 28, 4, new Color(107, 33, 168, 80));

        outlinedBox(g, 18 + sway, 38 + hover, 4, 16, JELLY_DARK, OUTLINE);
        outlinedBox(g, 26 - sway, 40 + hover, 4, 18, JELLY_GLOW, OUTLINE);
        outlinedBox(g, 34 + sway, 40 + hover, 4, 18, JELLY_GLOW, OUTLINE);
        outlinedBox(g, 42 - sway, 38 + hover, 4, 16, JELLY_DARK, OUTLINE);

        outlinedOval(g, 13, 13 + hover, 38, 30, JELLY_MAIN, JELLY_DARK, JELLY_GLOW, OUTLINE);
        px(g, 20, 18 + hover, 24, 4, WHITE);

        if (dir != Direction.UP) {
            int shift = (dir == Direction.RIGHT) ? 4 : (dir == Direction.LEFT ? -4 : 0);
            outlinedOval(g, 20 + shift, 24 + hover, 9, 9, WHITE, AQUA_LIGHT, WHITE, OUTLINE);
            outlinedOval(g, 35 + shift, 24 + hover, 9, 9, WHITE, AQUA_LIGHT, WHITE, OUTLINE);
            px(g, 24 + shift, 27 + hover, 3, 4, OUTLINE);
            px(g, 37 + shift, 27 + hover, 3, 4, OUTLINE);
        }
    }

    private static void drawLeviathanBoss(Graphics2D g, Direction dir, ActionState state, int frame) {
        double phase = (frame / 6.0) * Math.PI * 2.0;
        int pulse = (int) Math.round(Math.sin(phase) * 2.0);

        px(g, 9, 55, 46, 6, SHADOW);

        drawTriangle(g, 32, 3 + pulse, 24, 18 + pulse, 40, 18 + pulse, LEVIATHAN_FIN, OUTLINE);
        drawTriangle(g, 10, 14 + pulse, 6, 32 + pulse, 20, 26 + pulse, LEVIATHAN_FIN, OUTLINE);
        drawTriangle(g, 54, 14 + pulse, 58, 32 + pulse, 44, 26 + pulse, LEVIATHAN_FIN, OUTLINE);

        outlinedOval(g, 10, 14 + pulse, 44, 40, LEVIATHAN_BODY, LEVIATHAN_DARK, LEVIATHAN_FIN, OUTLINE);
        outlinedBox(g, 18, 38 + pulse, 28, 12, AQUA_LIGHT, OUTLINE);
        px(g, 21, 41 + pulse, 22, 3, WHITE);

        int shift = (dir == Direction.RIGHT) ? 4 : (dir == Direction.LEFT ? -4 : 0);
        outlinedBox(g, 18 + shift, 22 + pulse, 11, 8, SUN_GOLD, OUTLINE);
        outlinedBox(g, 35 + shift, 22 + pulse, 11, 8, SUN_GOLD, OUTLINE);
        px(g, 22 + shift, 24 + pulse, 4, 5, CORAL_PINK);
        px(g, 38 + shift, 24 + pulse, 4, 5, CORAL_PINK);

        outlinedBox(g, 20 + shift, 32 + pulse, 24, 6, OUTLINE, OUTLINE);
        px(g, 22 + shift, 33 + pulse, 3, 4, WHITE);
        px(g, 28 + shift, 33 + pulse, 3, 4, WHITE);
        px(g, 34 + shift, 33 + pulse, 3, 4, WHITE);
        px(g, 40 + shift, 33 + pulse, 3, 4, WHITE);
    }

    private static BufferedImage renderBomb(BombType type, int frame) {
        BufferedImage img = new BufferedImage(SPRITE_SIZE, SPRITE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        int[] pulses = {0, 1, 2, 3, 2, 1};
        int pulse = pulses[frame];

        px(g, 15 - pulse, 55, 34 + pulse * 2, 5, SHADOW);

        if (type == BombType.PUMPED) {
            int p = pulse + 2;
            Color body = (frame >= 4) ? JELLY_MAIN : new Color(76, 29, 149);
            Color hi = (frame >= 4) ? JELLY_GLOW : new Color(167, 139, 250);
            outlinedOval(g, 11 - p, 17 - p, 42 + p * 2, 42 + p * 2, body, OUTLINE, hi, OUTLINE);
            outlinedBox(g, 13 - p, 33, 38 + p * 2, 8, SUN_GOLD, OUTLINE);
            px(g, 16, 35, 6, 4, OUTLINE);
            px(g, 29, 35, 6, 4, OUTLINE);
            px(g, 42, 35, 6, 4, OUTLINE);
            Color core = (frame % 2 == 0) ? CORAL_PINK : SUN_GOLD;
            outlinedOval(g, 25, 29, 14, 14, core, JELLY_DARK, WHITE, OUTLINE);
            outlinedBox(g, 25, 11 - p, 14, 7, SUN_GOLD, OUTLINE);
            outlinedBox(g, 29, 5 - p, 6, 7, WHITE, OUTLINE);
            int sx = 32;
            int sy = 4 - p;
            px(g, sx - 5, sy - 1, 10, 3, (frame % 2 == 0) ? SUN_GOLD : CORAL_PINK);
            px(g, sx - 1, sy - 4, 3, 8, WHITE);
        } else if (type == BombType.REMOTE) {
            Color body = (frame >= 4) ? new Color(185, 28, 28) : new Color(127, 29, 29);
            Color hi = (frame >= 4) ? new Color(252, 165, 165) : CORAL_PINK;
            outlinedBox(g, 14 - pulse, 20 - pulse, 36 + pulse * 2, 34 + pulse * 2, body, OUTLINE);
            px(g, 16 - pulse, 22 - pulse, 32 + pulse * 2, 5, hi);
            outlinedBox(g, 18, 28, 28, 18, REEF_DARK, OUTLINE);
            Color led = (frame % 2 == 0) ? RAY_NEON : CORAL_PINK;
            px(g, 21, 31, 9, 6, led);
            px(g, 34, 31, 9, 6, SUN_GOLD);
            px(g, 21, 40, 22, 3, AQUA_LIGHT);
            outlinedBox(g, 29, 9 - pulse, 6, 12, REEF_STONE, OUTLINE);
            outlinedOval(g, 27, 3 - pulse, 10, 8, led, CORAL_DARK, WHITE, OUTLINE);
        } else {
            Color body = (frame >= 4) ? AQUA_DARK : REEF_DARK;
            Color hi = (frame >= 4) ? AQUA_LIGHT : new Color(100, 124, 172);
            outlinedOval(g, 14 - pulse, 20 - pulse, 36 + pulse * 2, 36 + pulse * 2, body, OUTLINE, hi, OUTLINE);
            px(g, 21 - pulse / 2, 26 - pulse / 2, 6, 6, WHITE);
            px(g, 20 - pulse / 2, 33 - pulse / 2, 3, 3, WHITE);
            Color core = (frame % 2 == 0) ? RAY_NEON : SUN_GOLD;
            outlinedOval(g, 26, 32, 12, 12, core, AQUA_DARK, WHITE, OUTLINE);
            outlinedBox(g, 26, 14 - pulse, 12, 7, SUN_GOLD, OUTLINE);
            px(g, 28, 16 - pulse, 8, 2, WHITE);
            outlinedBox(g, 30, 8 - pulse, 4, 7, WHITE, OUTLINE);
            outlinedBox(g, 33, 6 - pulse, 6, 3, WHITE, OUTLINE);

            int sx = 39;
            int sy = 6 - pulse;
            int sparkSize = (frame % 2 == 0) ? 8 : 5;
            Color outer = (frame % 2 == 0) ? CORAL_PINK : SUN_GOLD;
            outlinedOval(g, sx - sparkSize / 2, sy - sparkSize / 2, sparkSize, sparkSize, outer, CRAB_DARK, WHITE, OUTLINE);
            px(g, sx - 1, sy - 6, 2, 3, SUN_GOLD);
            px(g, sx + 4, sy - 1, 3, 2, RAY_NEON);
            px(g, sx - 1, sy + 4, 2, 3, CORAL_PINK);
        }

        g.dispose();
        return img;
    }

    private static BufferedImage renderExplosionTile(int frame, boolean isCenter) {
        BufferedImage img = new BufferedImage(SPRITE_SIZE, SPRITE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        int[] shrink = {6, 2, 0, 2, 6, 12};
        int pad = shrink[frame];
        int size = 64 - pad * 2;

        Color outer = (frame < 4) ? CORAL_PINK : new Color(190, 24, 93, 190);
        Color mid = (frame < 4) ? SUN_GOLD : new Color(245, 158, 11, 200);
        Color inner = (frame < 3) ? AQUA_LIGHT : new Color(224, 242, 254, 180);

        px(g, pad + 4, pad, size - 8, size, OUTLINE);
        px(g, pad, pad + 4, size, size - 8, OUTLINE);

        px(g, pad + 5, pad + 2, size - 10, size - 4, outer);
        px(g, pad + 2, pad + 5, size - 4, size - 10, outer);

        int mPad = pad + 7;
        int mSize = Math.max(8, 64 - mPad * 2);
        px(g, mPad + 3, mPad, mSize - 6, mSize, mid);
        px(g, mPad, mPad + 3, mSize, mSize - 6, mid);

        if (frame < 5) {
            int iPad = pad + (isCenter ? 13 : 15);
            int iSize = Math.max(6, 64 - iPad * 2);
            px(g, iPad + 2, iPad, iSize - 4, iSize, inner);
            px(g, iPad, iPad + 2, iSize, iSize - 4, inner);
            if (frame < 3) {
                px(g, iPad + 4, iPad + 4, Math.max(4, iSize - 8), Math.max(4, iSize - 8), WHITE);
            }
        }

        int sp = frame * 3;
        px(g, Math.max(2, 10 - sp), Math.max(2, 10 - sp), 4, 4, SUN_GOLD);
        px(g, Math.min(58, 50 + sp), Math.max(2, 10 - sp), 4, 4, RAY_NEON);
        px(g, Math.max(2, 10 - sp), Math.min(58, 50 + sp), 4, 4, RAY_NEON);
        px(g, Math.min(58, 50 + sp), Math.min(58, 50 + sp), 4, 4, SUN_GOLD);

        g.dispose();
        return img;
    }

    private static BufferedImage renderTile(char tile, int frame) {
        BufferedImage img = new BufferedImage(SPRITE_SIZE, SPRITE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        switch (tile) {
            case '#':
                px(g, 0, 0, 64, 64, OUTLINE);
                px(g, 2, 2, 60, 60, new Color(30, 58, 110));
                px(g, 2, 2, 60, 6, new Color(125, 211, 252));
                px(g, 2, 2, 6, 60, new Color(56, 189, 248));
                px(g, 2, 56, 60, 6, new Color(15, 23, 42));
                px(g, 56, 2, 6, 60, new Color(15, 23, 42));
                px(g, 8, 30, 48, 3, OUTLINE);
                px(g, 31, 8, 3, 22, OUTLINE);
                px(g, 18, 33, 3, 23, OUTLINE);
                px(g, 44, 33, 3, 23, OUTLINE);
                px(g, 9, 9, 4, 4, SUN_GOLD);
                px(g, 51, 9, 4, 4, SUN_GOLD);
                px(g, 9, 51, 4, 4, SUN_GOLD);
                px(g, 51, 51, 4, 4, SUN_GOLD);
                break;

            case 'D':
                px(g, 0, 0, 64, 64, new Color(15, 36, 74));
                px(g, 3, 3, 58, 58, OUTLINE);
                px(g, 5, 5, 54, 54, new Color(180, 118, 56));
                px(g, 5, 5, 54, 6, new Color(238, 186, 122));
                px(g, 5, 53, 54, 6, new Color(120, 68, 28));
                px(g, 5, 19, 54, 3, new Color(120, 68, 28));
                px(g, 5, 33, 54, 3, new Color(120, 68, 28));
                px(g, 5, 47, 54, 3, new Color(120, 68, 28));
                px(g, 6, 6, 10, 10, REEF_STONE);
                px(g, 48, 6, 10, 10, REEF_STONE);
                px(g, 6, 48, 10, 10, REEF_STONE);
                px(g, 48, 48, 10, 10, REEF_STONE);
                px(g, 9, 9, 4, 4, SUN_GOLD);
                px(g, 51, 9, 4, 4, SUN_GOLD);
                px(g, 9, 51, 4, 4, SUN_GOLD);
                px(g, 51, 51, 4, 4, SUN_GOLD);
                break;

            case 'R':
                px(g, 0, 0, 64, 64, new Color(15, 36, 74));
                px(g, 6, 10, 52, 46, OUTLINE);
                px(g, 8, 12, 48, 42, REEF_STONE);
                px(g, 10, 12, 44, 10, new Color(148, 163, 184));
                px(g, 14, 15, 14, 5, AQUA_LIGHT);
                px(g, 10, 46, 44, 8, REEF_DARK);
                px(g, 20, 28, 12, 4, OUTLINE);
                px(g, 36, 36, 10, 4, OUTLINE);
                break;

            case 'W':
                px(g, 0, 0, 64, 64, new Color(2, 112, 184));
                px(g, 2, 2, 60, 60, new Color(14, 165, 233));
                int shift = frame * 4;
                px(g, (6 + shift) % 44, 14, 16, 4, AQUA_LIGHT);
                px(g, (10 + shift) % 44, 12, 8, 2, WHITE);
                px(g, (36 - shift + 44) % 44, 32, 18, 4, AQUA_LIGHT);
                px(g, (40 - shift + 44) % 44, 30, 8, 2, WHITE);
                px(g, (14 + shift) % 44, 48, 14, 4, AQUA_LIGHT);
                break;

            case 'S':
                px(g, 0, 0, 64, 64, new Color(15, 36, 74));
                px(g, 8, 8, 48, 48, OUTLINE);
                px(g, 10, 10, 44, 44, SUN_GOLD_DARK);
                px(g, 12, 12, 40, 40, SUN_GOLD);
                px(g, 20, 20, 24, 24, OUTLINE);
                px(g, 22, 22, 20, 20, (frame % 2 == 0) ? RAY_NEON : CORAL_PINK);
                px(g, 25, 25, 6, 6, WHITE);
                break;

            case 'G':
                px(g, 0, 0, 64, 64, new Color(15, 36, 74));
                px(g, 4, 4, 56, 56, OUTLINE);
                px(g, 6, 6, 52, 52, new Color(92, 42, 14));
                for (int bx = 10; bx <= 48; bx += 12) {
                    px(g, bx, 6, 6, 52, SUN_GOLD_DARK);
                    px(g, bx + 1, 6, 3, 52, SUN_GOLD);
                }
                px(g, 6, 26, 52, 12, OUTLINE);
                px(g, 8, 28, 48, 8, AQUA_DARK);
                px(g, 26, 24, 12, 16, SUN_GOLD);
                px(g, 30, 29, 4, 6, RAY_NEON);
                break;

            case 'X':
                px(g, 0, 0, 64, 64, new Color(15, 36, 74));
                int ring = (frame % 2 == 0) ? 0 : 2;
                px(g, 6 - ring, 6 - ring, 52 + ring * 2, 52 + ring * 2, OUTLINE);
                px(g, 8 - ring, 8 - ring, 48 + ring * 2, 48 + ring * 2, COOP_DARK);
                px(g, 12, 12, 40, 40, COOP_MAIN);
                px(g, 18, 18, 28, 28, RAY_NEON);
                px(g, 24, 24, 16, 16, WHITE);
                break;

            default:
                px(g, 0, 0, 64, 64, new Color(14, 34, 70));
                px(g, 1, 1, 62, 62, new Color(20, 48, 96));
                px(g, 2, 2, 60, 2, new Color(30, 68, 128));
                px(g, 2, 2, 2, 60, new Color(30, 68, 128));
                px(g, 16, 16, 2, 2, new Color(42, 88, 158));
                px(g, 46, 46, 2, 2, new Color(42, 88, 158));
                break;
        }

        g.dispose();
        return img;
    }

    private static void drawBubbleDaze(Graphics2D g, int frame, int cx, int cy) {
        double a = (frame / 6.0) * Math.PI * 2.0;
        int ox = (int) Math.round(Math.cos(a) * 12);
        int oy = (int) Math.round(Math.sin(a) * 3);
        outlinedOval(g, cx + ox - 3, cy + oy - 3, 6, 6, AQUA_LIGHT, AQUA_MAIN, WHITE, OUTLINE);
        outlinedOval(g, cx - ox - 3, cy - oy - 2, 6, 6, SUN_GOLD, SUN_GOLD_DARK, WHITE, OUTLINE);
    }

    private static void drawWaterSplash(Graphics2D g, int x, int y, int r) {
        px(g, x - r, y - r, r * 2, r * 2, new Color(186, 230, 253, 210));
    }

    private static void px(Graphics2D g, int x, int y, int w, int h, Color c) {
        g.setColor(c);
        g.fillRect(x * UNIT, y * UNIT, w * UNIT, h * UNIT);
    }

    private static void outlinedBox(Graphics2D g, int x, int y, int w, int h, Color fill, Color outline) {
        g.setColor(outline);
        g.fillRect(x * UNIT, (y + 1) * UNIT, w * UNIT, (h - 2) * UNIT);
        g.fillRect((x + 1) * UNIT, y * UNIT, (w - 2) * UNIT, h * UNIT);
        g.setColor(fill);
        g.fillRect((x + 1) * UNIT, (y + 1) * UNIT, (w - 2) * UNIT, (h - 2) * UNIT);
    }

    private static void outlinedOval(
            Graphics2D g,
            int x,
            int y,
            int w,
            int h,
            Color fill,
            Color shade,
            Color highlight,
            Color outline) {
        g.setColor(outline);
        g.fillOval(x * UNIT, y * UNIT, w * UNIT, h * UNIT);
        g.setColor(shade);
        g.fillOval((x + 1) * UNIT, (y + 1) * UNIT, (w - 2) * UNIT, (h - 2) * UNIT);
        g.setColor(fill);
        g.fillOval((x + 1) * UNIT, (y + 1) * UNIT, (w - 2) * UNIT, Math.max(2, (h - 4) * UNIT));
        g.setColor(highlight);
        g.fillOval((x + w / 5) * UNIT, (y + h / 6) * UNIT, Math.max(2, (w / 3) * UNIT), Math.max(2, (h / 5) * UNIT));
    }

    private static void drawTriangle(
            Graphics2D g,
            int x1,
            int y1,
            int x2,
            int y2,
            int x3,
            int y3,
            Color fill,
            Color outline) {
        Polygon p = new Polygon(
                new int[]{x1 * UNIT, x2 * UNIT, x3 * UNIT},
                new int[]{y1 * UNIT, y2 * UNIT, y3 * UNIT},
                3
        );
        g.setColor(fill);
        g.fillPolygon(p);
        g.setColor(outline);
        g.setStroke(new BasicStroke(UNIT));
        g.drawPolygon(p);
    }
}