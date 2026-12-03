package nangorblast.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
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

    private static final Color OUTLINE = new Color(16, 12, 24);
    private static final Color SHADOW = new Color(8, 14, 28, 110);
    private static final Color WHITE = new Color(252, 252, 255);

    private static final Color P1_SUIT_MAIN = new Color(218, 168, 34);
    private static final Color P1_SUIT_SHADE = new Color(168, 118, 22);
    private static final Color P1_SUIT_LIGHT = new Color(246, 206, 74);
    private static final Color P1_GLOVE_BOOT = new Color(184, 72, 34);

    private static final Color P2_SUIT_MAIN = new Color(206, 58, 72);
    private static final Color P2_SUIT_SHADE = new Color(148, 34, 48);
    private static final Color P2_SUIT_LIGHT = new Color(242, 108, 122);
    private static final Color P2_GLOVE_BOOT = new Color(46, 134, 158);

    private static final Color HELMET_BRONZE = new Color(138, 78, 28);
    private static final Color HARNESS_BROWN = new Color(98, 66, 36);
    private static final Color TANK_STEEL = new Color(86, 94, 106);
    private static final Color TANK_LIGHT = new Color(134, 144, 158);

    private static final Color CRAB_ORANGE = new Color(236, 92, 28);
    private static final Color CRAB_LIGHT = new Color(252, 162, 68);
    private static final Color CRAB_RED = new Color(186, 38, 24);
    private static final Color CRAB_DARK = new Color(118, 22, 18);
    private static final Color CRAB_BELLY = new Color(244, 232, 198);
    private static final Color CRAB_BELLY_SHADE = new Color(182, 158, 124);

    private static final Color MANTA_TEAL = new Color(26, 134, 144);
    private static final Color MANTA_DARK = new Color(16, 86, 98);
    private static final Color MANTA_CYAN = new Color(24, 224, 252);
    private static final Color MANTA_TAIL = new Color(22, 74, 82);

    private static final Color LEV_BODY_TEAL = new Color(56, 134, 142);
    private static final Color LEV_BODY_DARK = new Color(34, 92, 104);
    private static final Color LEV_BODY_LIGHT = new Color(96, 174, 182);
    private static final Color LEV_BELLY_GOLD = new Color(238, 206, 122);
    private static final Color LEV_BELLY_SHADE = new Color(192, 146, 78);
    private static final Color LEV_EYE_RED = new Color(224, 38, 46);

    private static final Color GOLEM_MUSH_PURPLE = new Color(136, 32, 148);
    private static final Color GOLEM_MUSH_RED = new Color(226, 46, 82);
    private static final Color GOLEM_FAN_DARK = new Color(58, 46, 42);
    private static final Color GOLEM_FAN_OLIVE = new Color(102, 108, 48);
    private static final Color GOLEM_TENTACLE = new Color(118, 126, 114);
    private static final Color GOLEM_TENTACLE_LIGHT = new Color(172, 182, 164);
    private static final Color GOLEM_MOSS = new Color(76, 142, 48);
    private static final Color GOLEM_LEG_OLIVE = new Color(138, 152, 62);
    private static final Color GOLEM_ANEMONE = new Color(232, 64, 28);
    private static final Color GOLEM_CRYSTAL = new Color(132, 168, 186);
    private static final Color GOLEM_TUBE_GOLD = new Color(164, 124, 48);

    private static final Color REEF_STONE = new Color(76, 88, 106);
    private static final Color REEF_DARK = new Color(34, 42, 58);
    private static final Color CORAL_PINK = new Color(228, 54, 86);
    private static final Color CORAL_DARK = new Color(142, 20, 48);

    private static final Color JELLY_MAIN = new Color(148, 72, 224);
    private static final Color JELLY_DARK = new Color(88, 28, 148);
    private static final Color JELLY_GLOW = new Color(224, 136, 252);

    private static final Color AQUA_MAIN = new Color(14, 152, 218);
    private static final Color AQUA_DARK = new Color(6, 86, 142);
    private static final Color AQUA_LIGHT = new Color(104, 204, 248);
    private static final Color SUN_GOLD = new Color(244, 192, 24);
    private static final Color SUN_GOLD_DARK = new Color(178, 122, 8);
    private static final Color COOP_MAIN = new Color(14, 164, 114);
    private static final Color COOP_DARK = new Color(6, 98, 68);

    private static final Color CHEST_WOOD = new Color(146, 126, 82);
    private static final Color CHEST_WOOD_DARK = new Color(96, 82, 52);
    private static final Color CHEST_WOOD_LIGHT = new Color(184, 164, 116);
    private static final Color CHEST_TRIM = new Color(226, 232, 224);
    private static final Color CHEST_TRIM_SHADE = new Color(152, 162, 158);
    private static final Color CHEST_INTERIOR = new Color(20, 26, 38);

    private static final Color BOMB_BLACK = new Color(38, 38, 46);
    private static final Color BOMB_DARK = new Color(22, 22, 28);
    private static final Color BOMB_GRAY = new Color(72, 74, 84);
    private static final Color BOMB_HIGHLIGHT = new Color(116, 120, 134);
    private static final Color BOMB_CAP = new Color(196, 202, 212);
    private static final Color BOMB_CAP_SHADE = new Color(128, 134, 146);
    private static final Color FUSE_BROWN = new Color(118, 62, 34);
    private static final Color SPARK_RED = new Color(234, 42, 32);
    private static final Color SPARK_ORANGE = new Color(248, 136, 24);
    private static final Color SPARK_YELLOW = new Color(254, 224, 58);

    private static final Color DOOR_STONE = new Color(144, 168, 188);
    private static final Color DOOR_STONE_LIGHT = new Color(204, 222, 236);
    private static final Color DOOR_STONE_DARK = new Color(84, 102, 124);
    private static final Color DOOR_INNER_PURPLE = new Color(78, 56, 92);
    private static final Color DOOR_WOOD = new Color(178, 102, 48);
    private static final Color DOOR_WOOD_DARK = new Color(118, 62, 28);
    private static final Color DOOR_WOOD_LIGHT = new Color(236, 168, 72);
    private static final Color DOOR_LEAF_GREEN = new Color(34, 198, 94);
    private static final Color DOOR_LEAF_DARK = new Color(16, 128, 68);

    private static final Map<String, BufferedImage> CACHE = new HashMap<>();

    public static BufferedImage getCharacterSprite(
            CharacterType type,
            Direction dir,
            ActionState state,
            int frame) {
        int f = Math.floorMod(frame, 6);
        String key = "CHAR_V6_" + type.name() + "_" + dir.name() + "_" + state.name() + "_" + f;
        return CACHE.computeIfAbsent(key, k -> renderCharacter(type, dir, state, f));
    }

    public static BufferedImage getBombSprite(int frame) {
        return getBombSprite(BombType.NORMAL, frame);
    }

    public static BufferedImage getBombSprite(BombType type, int frame) {
        BombType safeType = (type != null) ? type : BombType.NORMAL;
        int f = Math.floorMod(frame, 6);
        String key = "BOMB_V6_" + safeType.name() + "_" + f;
        return CACHE.computeIfAbsent(key, k -> renderBomb(safeType, f));
    }

    public static BufferedImage getExplosionTileSprite(int frame, boolean isCenter) {
        int f = Math.floorMod(frame, 6);
        String key = "EXP_V6_" + (isCenter ? "CENTER_" : "ARM_") + f;
        return CACHE.computeIfAbsent(key, k -> renderExplosionTile(f, isCenter));
    }

    public static BufferedImage getTileSprite(char tile, int animFrame) {
        int f = Math.floorMod(animFrame, 4);
        String key = "TILE_V6_" + tile + "_" + f;
        return CACHE.computeIfAbsent(key, k -> renderTile(tile, f));
    }

    public static BufferedImage getSwitchPlankSprite(boolean active, int animFrame) {
        int f = Math.floorMod(animFrame, 4);
        String key = "SWITCH_PLANK_V6_" + (active ? "DOWN_" : "UP_") + f;
        return CACHE.computeIfAbsent(key, k -> renderSwitchPlank(active, f));
    }

    public static BufferedImage getRemoteCollectibleSprite(int animFrame) {
        int f = Math.floorMod(animFrame, 6);
        String key = "COLLECTIBLE_RM_V6_" + f;
        return CACHE.computeIfAbsent(key, k -> renderRemoteCollectible(f));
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
                drawClassicDiver(g, dir, state, frame, P1_SUIT_MAIN, P1_SUIT_SHADE, P1_SUIT_LIGHT, P1_GLOVE_BOOT);
                break;
            case PLAYER_COOP:
                drawClassicDiver(g, dir, state, frame, P2_SUIT_MAIN, P2_SUIT_SHADE, P2_SUIT_LIGHT, P2_GLOVE_BOOT);
                break;
            case ENEMY_PATROL:
                drawReferenceCrab(g, dir, state, frame);
                break;
            case ENEMY_SPEEDSTER:
                drawReferenceMantaRay(g, dir, state, frame);
                break;
            case ENEMY_TANK:
                drawReferenceReefGolem(g, dir, state, frame);
                break;
            case ENEMY_PHANTOM:
                drawAbyssalJelly(g, dir, state, frame);
                break;
            case BOSS_LEVIATHAN:
                drawReferenceLeviathan(g, dir, state, frame);
                break;
        }

        g.dispose();
        return img;
    }

    private static void drawClassicDiver(
            Graphics2D g,
            Direction dir,
            ActionState state,
            int frame,
            Color suitMain,
            Color suitShade,
            Color suitLight,
            Color trimColor) {
        double phase = (frame / 6.0) * Math.PI * 2.0;
        int bobY = 0;
        int idleSwayX = 0;
        double stridePhase = 0.0;
        double armPhase = 0.0;

        if (state == ActionState.IDLE) {
            int[] swaySeq = {0, 1, 2, 0, -1, -2};
            idleSwayX = swaySeq[frame];
            bobY = (frame == 1 || frame == 4) ? 1 : 0;
        } else if (state == ActionState.WALK) {
            bobY = (int) Math.round(-Math.abs(Math.sin(phase)) * 2.0);
            stridePhase = Math.sin(phase);
            armPhase = -stridePhase;
        } else if (state == ActionState.PLACE_BOMB) {
            int[] crouch = {2, 5, 6, 5, 2, 0};
            bobY = crouch[frame];
        } else if (state == ActionState.HURT) {
            bobY = (frame % 2 == 0) ? -2 : 2;
        }

        px(g, 19, 59, 26, 2, SHADOW);
        px(g, 21, 58, 22, 3, SHADOW);

        int bubbleLift = (frame * 3) % 14;
        px(g, 42 + idleSwayX, 13 - bubbleLift, 3, 3, WHITE);
        px(g, 45 + idleSwayX, 8 - bubbleLift / 2, 2, 2, new Color(224, 242, 254, 200));

        if (dir == Direction.LEFT || dir == Direction.RIGHT) {
            drawClassicDiverSide(g, dir == Direction.RIGHT, state, frame, bobY, idleSwayX, stridePhase, armPhase, suitMain, suitShade, suitLight, trimColor);
        } else {
            drawClassicDiverFrontBack(g, dir == Direction.UP, state, frame, bobY, idleSwayX, stridePhase, armPhase, suitMain, suitShade, suitLight, trimColor);
        }

        if (state == ActionState.PLACE_BOMB) {
            drawDiverBombDrop(g, dir, frame);
        }
        if (state == ActionState.HURT) {
            drawBubbleDaze(g, frame, 32 + idleSwayX, 6 + bobY);
        }
    }

    private static void drawClassicDiverFrontBack(
            Graphics2D g,
            boolean isBack,
            ActionState state,
            int frame,
            int bobY,
            int swayX,
            double stridePhase,
            double armPhase,
            Color suitMain,
            Color suitShade,
            Color suitLight,
            Color trimColor) {
        int leftLift = (state == ActionState.WALK) ? (int) Math.max(0, Math.round(stridePhase * 4.5)) : 0;
        int rightLift = (state == ActionState.WALK) ? (int) Math.max(0, Math.round(-stridePhase * 4.5)) : 0;

        int leftLegY = 43 + bobY / 2 - leftLift / 2;
        int rightLegY = 43 + bobY / 2 - rightLift / 2;
        int leftBootY = 53 - leftLift;
        int rightBootY = 53 - rightLift;

        px(g, 23, leftLegY, 7, 10 - leftLift / 2, OUTLINE);
        px(g, 24, leftLegY, 5, 10 - leftLift / 2, leftLift > 0 ? suitLight : suitMain);
        px(g, 24, leftLegY, 5, 4, HARNESS_BROWN);
        px(g, 24, leftLegY + Math.max(4, 7 - leftLift / 2), 5, 3, HARNESS_BROWN);

        px(g, 34, rightLegY, 7, 10 - rightLift / 2, OUTLINE);
        px(g, 35, rightLegY, 5, 10 - rightLift / 2, rightLift > 0 ? suitLight : suitMain);
        px(g, 35, rightLegY, 5, 4, HARNESS_BROWN);
        px(g, 35, rightLegY + Math.max(4, 7 - rightLift / 2), 5, 3, HARNESS_BROWN);

        px(g, 21, leftBootY, 9, 6, OUTLINE);
        px(g, 22, leftBootY + 1, 7, 4, trimColor);
        px(g, 22, leftBootY + 4, 7, 1, HARNESS_BROWN);

        px(g, 34, rightBootY, 9, 6, OUTLINE);
        px(g, 35, rightBootY + 1, 7, 4, trimColor);
        px(g, 35, rightBootY + 4, 7, 1, HARNESS_BROWN);

        px(g, 21 + swayX, 25 + bobY, 22, 18, OUTLINE);
        px(g, 22 + swayX, 26 + bobY, 20, 16, suitMain);
        px(g, 23 + swayX, 27 + bobY, 4, 12, suitLight);
        px(g, 37 + swayX, 27 + bobY, 4, 12, suitShade);

        px(g, 20 + swayX, 24 + bobY, 24, 3, TANK_LIGHT);
        px(g, 22 + swayX, 39 + bobY, 20, 3, HARNESS_BROWN);
        px(g, 30 + swayX, 38 + bobY, 4, 5, TANK_STEEL);

        if (isBack) {
            px(g, 25 + swayX, 25 + bobY, 6, 15, OUTLINE);
            px(g, 26 + swayX, 26 + bobY, 4, 13, TANK_STEEL);
            px(g, 27 + swayX, 27 + bobY, 1, 10, TANK_LIGHT);
            px(g, 27 + swayX, 23 + bobY, 2, 2, OUTLINE);

            px(g, 33 + swayX, 25 + bobY, 6, 15, OUTLINE);
            px(g, 34 + swayX, 26 + bobY, 4, 13, TANK_STEEL);
            px(g, 35 + swayX, 27 + bobY, 1, 10, TANK_LIGHT);
            px(g, 35 + swayX, 23 + bobY, 2, 2, OUTLINE);
        } else {
            px(g, 25 + swayX, 26 + bobY, 2, 13, HARNESS_BROWN);
            px(g, 37 + swayX, 26 + bobY, 2, 13, HARNESS_BROWN);
            px(g, 29 + swayX, 28 + bobY, 6, 7, HARNESS_BROWN);
            px(g, 30 + swayX, 29 + bobY, 4, 5, suitLight);
        }

        if (state == ActionState.PLACE_BOMB) {
            int reach = (frame == 1 || frame == 2 || frame == 3) ? 4 : 1;
            px(g, 19 + swayX, 29 + bobY, 5, 11 + reach, OUTLINE);
            px(g, 20 + swayX, 30 + bobY, 3, 6 + reach, suitLight);
            px(g, 20 + swayX, 36 + bobY + reach, 4, 4, trimColor);

            px(g, 40 + swayX, 29 + bobY, 5, 11 + reach, OUTLINE);
            px(g, 41 + swayX, 30 + bobY, 3, 6 + reach, suitLight);
            px(g, 40 + swayX, 36 + bobY + reach, 4, 4, trimColor);
        } else {
            int lArmSwing = (int) Math.round(armPhase * 4.0);
            int rArmSwing = -lArmSwing;
            int lArmY = 27 + bobY + lArmSwing;
            int rArmY = 27 + bobY + rArmSwing;

            px(g, 16 + swayX, lArmY, 6, 14, OUTLINE);
            px(g, 17 + swayX, lArmY + 1, 4, 8, lArmSwing < 0 ? suitLight : suitMain);
            px(g, 17 + swayX, lArmY + 9, 4, 4, trimColor);

            px(g, 42 + swayX, rArmY, 6, 14, OUTLINE);
            px(g, 43 + swayX, rArmY + 1, 4, 8, rArmSwing < 0 ? suitLight : suitShade);
            px(g, 43 + swayX, rArmY + 9, 4, 4, trimColor);
        }

        outlinedOval(g, 22 + swayX, 8 + bobY, 20, 18, suitMain, suitShade, suitLight, OUTLINE);
        px(g, 21 + swayX, 22 + bobY, 22, 4, OUTLINE);
        px(g, 22 + swayX, 23 + bobY, 20, 2, suitShade);

        if (!isBack) {
            px(g, 26 + swayX, 11 + bobY, 12, 10, OUTLINE);
            px(g, 27 + swayX, 12 + bobY, 10, 8, HELMET_BRONZE);
            px(g, 28 + swayX, 13 + bobY, 8, 6, WHITE);
            px(g, 30 + swayX, 13 + bobY, 1, 6, HELMET_BRONZE);
            px(g, 33 + swayX, 13 + bobY, 1, 6, HELMET_BRONZE);
            px(g, 28 + swayX, 13 + bobY, 2, 2, AQUA_LIGHT);
        } else {
            px(g, 27 + swayX, 13 + bobY, 10, 6, suitShade);
            px(g, 25 + swayX, 15 + bobY, 14, 2, HARNESS_BROWN);
        }
    }

    private static void drawClassicDiverSide(
            Graphics2D g,
            boolean facingRight,
            ActionState state,
            int frame,
            int bobY,
            int swayX,
            double stridePhase,
            double armPhase,
            Color suitMain,
            Color suitShade,
            Color suitLight,
            Color trimColor) {
        int dirSign = facingRight ? 1 : -1;
        int stepOffset = (state == ActionState.WALK) ? (int) Math.round(stridePhase * 5.5) : 0;
        int backLift = (state == ActionState.WALK) ? (int) Math.max(0, Math.round(-stridePhase * 3.5)) : 0;
        int frontLift = (state == ActionState.WALK) ? (int) Math.max(0, Math.round(stridePhase * 3.5)) : 0;

        int backLegX = 29 - stepOffset * dirSign;
        int frontLegX = 29 + stepOffset * dirSign;

        if (state == ActionState.WALK) {
            int backArmX = 29 + swayX - (int) Math.round(armPhase * 5.0) * dirSign;
            px(g, backArmX, 27 + bobY, 5, 13, OUTLINE);
            px(g, backArmX + 1, 28 + bobY, 3, 7, suitShade);
            px(g, backArmX + 1, 35 + bobY, 3, 4, trimColor);
        }

        px(g, backLegX, 43 + bobY / 2 - backLift / 2, 6, 10, OUTLINE);
        px(g, backLegX + 1, 43 + bobY / 2 - backLift / 2, 4, 10, suitShade);
        px(g, backLegX + 1, 43 + bobY / 2 - backLift / 2, 4, 4, HARNESS_BROWN);
        px(g, backLegX - (facingRight ? 0 : 2), 53 - backLift, 8, 5, OUTLINE);
        px(g, backLegX + 1 - (facingRight ? 0 : 2), 54 - backLift, 6, 3, trimColor);

        int tankX = (facingRight ? 18 : 39) + swayX;
        px(g, tankX, 24 + bobY, 7, 16, OUTLINE);
        px(g, tankX + 1, 25 + bobY, 5, 14, TANK_STEEL);
        px(g, tankX + 2, 26 + bobY, 2, 11, TANK_LIGHT);
        px(g, tankX + 2, 21 + bobY, 3, 3, OUTLINE);
        px(g, (facingRight ? 23 : 36) + swayX, 22 + bobY, 5, 2, HARNESS_BROWN);

        px(g, 24 + swayX, 25 + bobY, 16, 18, OUTLINE);
        px(g, 25 + swayX, 26 + bobY, 14, 16, suitMain);
        px(g, (facingRight ? 25 : 35) + swayX, 26 + bobY, 4, 16, suitShade);
        px(g, 24 + swayX, 24 + bobY, 16, 3, TANK_LIGHT);
        px(g, 25 + swayX, 39 + bobY, 14, 3, HARNESS_BROWN);
        px(g, (facingRight ? 33 : 27) + swayX, 38 + bobY, 4, 5, TANK_STEEL);

        px(g, frontLegX, 43 + bobY / 2 - frontLift / 2, 6, 10, OUTLINE);
        px(g, frontLegX + 1, 43 + bobY / 2 - frontLift / 2, 4, 10, suitMain);
        px(g, frontLegX + 1, 43 + bobY / 2 - frontLift / 2, 4, 4, HARNESS_BROWN);
        px(g, frontLegX + 1, 50 + bobY / 2 - frontLift / 2, 4, 3, HARNESS_BROWN);

        int fBootY = 53 - frontLift;
        px(g, frontLegX - (facingRight ? 0 : 3), fBootY, 9, 6, OUTLINE);
        px(g, frontLegX + 1 - (facingRight ? 0 : 3), fBootY + 1, 7, 4, trimColor);

        outlinedOval(g, 22 + swayX, 8 + bobY, 20, 18, suitMain, suitShade, suitLight, OUTLINE);
        px(g, 22 + swayX, 22 + bobY, 20, 4, OUTLINE);
        px(g, 23 + swayX, 23 + bobY, 18, 2, suitShade);

        int visorX = (facingRight ? 32 : 23) + swayX;
        px(g, visorX, 11 + bobY, 9, 10, OUTLINE);
        px(g, visorX + 1, 12 + bobY, 7, 8, HELMET_BRONZE);
        px(g, visorX + 2, 13 + bobY, 5, 6, WHITE);
        px(g, visorX + 4, 13 + bobY, 1, 6, HELMET_BRONZE);

        if (state == ActionState.PLACE_BOMB) {
            int reachX = (facingRight ? 33 : 19) + swayX;
            drawThickSegment(g, 31 + swayX, 29 + bobY, reachX + (facingRight ? 6 : 0), 39 + bobY, 4, suitLight, OUTLINE);
            outlinedBox(g, reachX + (facingRight ? 4 : -2), 37 + bobY, 5, 5, trimColor, OUTLINE);
        } else {
            int swingX = (int) Math.round(armPhase * 5.0) * dirSign;
            int armY = 27 + bobY - Math.abs(swingX) / 3;
            drawThickSegment(g, 31 + swayX, 28 + bobY, 31 + swayX + swingX, armY + 10, 4, suitLight, OUTLINE);
            outlinedBox(g, 29 + swayX + swingX, armY + 9, 5, 5, trimColor, OUTLINE);
        }
    }

    private static void drawDiverBombDrop(Graphics2D g, Direction dir, int frame) {
        int bx = 26;
        int by = 43;
        if (dir == Direction.LEFT) bx = 11;
        else if (dir == Direction.RIGHT) bx = 41;
        else if (dir == Direction.UP) by = 36;

        int[] drop = {-5, -1, 3, 5, 4, 4};
        by += drop[frame];

        outlinedOval(g, bx, by, 12, 12, BOMB_BLACK, BOMB_DARK, BOMB_GRAY, OUTLINE);
        px(g, bx + 5, by - 3, 2, 3, FUSE_BROWN);
        px(g, bx + 4, by - 5, 4, 2, (frame % 2 == 0) ? SPARK_YELLOW : SPARK_RED);
    }

    private static void drawReferenceCrab(Graphics2D g, Direction dir, ActionState state, int frame) {
        double phase = (frame / 6.0) * Math.PI * 2.0;
        double stepWave = Math.sin(phase);
        int bob = (int) Math.round(stepWave * 1.5);
        int legAltA = (int) Math.round(stepWave * 3.5);
        int legAltB = -legAltA;
        int clawGrip = (frame % 2 == 0) ? 0 : 2;

        int lookX = (dir == Direction.RIGHT) ? 3 : (dir == Direction.LEFT ? -3 : 0);
        int lookY = (dir == Direction.UP) ? -2 : (dir == Direction.DOWN ? 1 : 0);

        px(g, 11 + lookX / 2, 56, 42, 4, SHADOW);

        drawThickSegment(g, 14 + lookX, 32 + bob, 6 + lookX / 2, 35 + bob + legAltA, 4, CRAB_ORANGE, OUTLINE);
        drawThickSegment(g, 6 + lookX / 2, 35 + bob + legAltA, 4 + lookX / 2, 49 + legAltA, 3, CRAB_RED, OUTLINE);

        drawThickSegment(g, 13 + lookX, 37 + bob, 8 + lookX / 2, 42 + bob + legAltB, 4, CRAB_RED, OUTLINE);
        drawThickSegment(g, 8 + lookX / 2, 42 + bob + legAltB, 9 + lookX / 2, 53 + legAltB, 3, CRAB_DARK, OUTLINE);

        drawThickSegment(g, 50 + lookX, 32 + bob, 58 + lookX / 2, 35 + bob + legAltB, 4, CRAB_ORANGE, OUTLINE);
        drawThickSegment(g, 58 + lookX / 2, 35 + bob + legAltB, 60 + lookX / 2, 49 + legAltB, 3, CRAB_RED, OUTLINE);

        drawThickSegment(g, 51 + lookX, 37 + bob, 56 + lookX / 2, 42 + bob + legAltA, 4, CRAB_RED, OUTLINE);
        drawThickSegment(g, 56 + lookX / 2, 42 + bob + legAltA, 55 + lookX / 2, 53 + legAltA, 3, CRAB_DARK, OUTLINE);

        if (dir == Direction.UP) {
            outlinedOval(g, 11, 31 + bob, 10, 9, CRAB_RED, CRAB_DARK, CRAB_ORANGE, OUTLINE);
            outlinedOval(g, 43, 31 + bob, 10, 9, CRAB_RED, CRAB_DARK, CRAB_ORANGE, OUTLINE);

            Polygon backShell = new Polygon(
                    new int[]{20 * UNIT, 44 * UNIT, 53 * UNIT, 49 * UNIT, 15 * UNIT, 11 * UNIT},
                    new int[]{(19 + bob) * UNIT, (19 + bob) * UNIT, (27 + bob) * UNIT, (39 + bob) * UNIT, (39 + bob) * UNIT, (27 + bob) * UNIT},
                    6
            );
            fillOutlinedPoly(g, backShell, CRAB_ORANGE, OUTLINE);
            px(g, 22, 21 + bob, 20, 4, CRAB_LIGHT);
            px(g, 16, 26 + bob, 32, 4, CRAB_RED);
            px(g, 18, 32 + bob, 28, 5, CRAB_DARK);

            px(g, 21, 15 + bob, 5, 6, OUTLINE);
            px(g, 22, 16 + bob, 3, 4, CRAB_BELLY);
            px(g, 38, 15 + bob, 5, 6, OUTLINE);
            px(g, 39, 16 + bob, 3, 4, CRAB_BELLY);
            return;
        }

        Polygon dome = new Polygon(
                new int[]{
                    (22 + lookX) * UNIT,
                    (42 + lookX) * UNIT,
                    (52 + lookX) * UNIT,
                    (48 + lookX) * UNIT,
                    (16 + lookX) * UNIT,
                    (12 + lookX) * UNIT
                },
                new int[]{
                    (18 + bob + lookY) * UNIT,
                    (18 + bob + lookY) * UNIT,
                    (25 + bob + lookY) * UNIT,
                    (33 + bob + lookY) * UNIT,
                    (33 + bob + lookY) * UNIT,
                    (25 + bob + lookY) * UNIT
                },
                6
        );
        fillOutlinedPoly(g, dome, CRAB_ORANGE, OUTLINE);

        px(g, 24 + lookX, 19 + bob + lookY, 16, 3, CRAB_LIGHT);
        px(g, 18 + lookX, 22 + bob + lookY, 28, 3, CRAB_ORANGE);
        px(g, 14 + lookX, 26 + bob + lookY, 36, 3, CRAB_RED);

        for (int dx = 20; dx <= 42; dx += 4) {
            px(g, dx + lookX, 21 + bob + lookY, 2, 1, CRAB_LIGHT);
            px(g, dx + 1 + lookX, 25 + bob + lookY, 2, 1, CRAB_DARK);
        }

        Polygon underBelly = new Polygon(
                new int[]{
                    (16 + lookX) * UNIT,
                    (48 + lookX) * UNIT,
                    (44 + lookX) * UNIT,
                    (20 + lookX) * UNIT
                },
                new int[]{
                    (29 + bob + lookY) * UNIT,
                    (29 + bob + lookY) * UNIT,
                    (42 + bob + lookY) * UNIT,
                    (42 + bob + lookY) * UNIT
                },
                4
        );
        fillOutlinedPoly(g, underBelly, CRAB_BELLY, OUTLINE);

        px(g, 18 + lookX, 31 + bob + lookY, 7, 6, CRAB_BELLY_SHADE);
        px(g, 39 + lookX, 31 + bob + lookY, 7, 6, CRAB_BELLY_SHADE);
        px(g, 26 + lookX, 30 + bob + lookY, 12, 12, OUTLINE);
        px(g, 27 + lookX, 32 + bob + lookY, 4, 3, CRAB_BELLY);
        px(g, 33 + lookX, 32 + bob + lookY, 4, 3, CRAB_BELLY);
        px(g, 28 + lookX, 36 + bob + lookY, 8, 4, CRAB_BELLY_SHADE);

        int eyeShiftX = (dir == Direction.RIGHT) ? 2 : (dir == Direction.LEFT ? -2 : 0);
        px(g, 21 + lookX + eyeShiftX, 17 + bob + lookY, 5, 7, OUTLINE);
        px(g, 22 + lookX + eyeShiftX, 18 + bob + lookY, 3, 5, CRAB_BELLY);
        px(g, 21 + lookX + eyeShiftX, 16 + bob + lookY, 5, 4, OUTLINE);
        px(g, 22 + lookX + eyeShiftX, 17 + bob + lookY, 3, 2, CRAB_DARK);
        px(g, 23 + lookX + eyeShiftX + (eyeShiftX / 2), 17 + bob + lookY, 1, 1, WHITE);

        px(g, 38 + lookX + eyeShiftX, 17 + bob + lookY, 5, 7, OUTLINE);
        px(g, 39 + lookX + eyeShiftX, 18 + bob + lookY, 3, 5, CRAB_BELLY);
        px(g, 38 + lookX + eyeShiftX, 16 + bob + lookY, 5, 4, OUTLINE);
        px(g, 39 + lookX + eyeShiftX, 17 + bob + lookY, 3, 2, CRAB_DARK);
        px(g, 40 + lookX + eyeShiftX + (eyeShiftX / 2), 17 + bob + lookY, 1, 1, WHITE);

        int lClawFwd = (dir == Direction.LEFT) ? -2 : 0;
        int rClawFwd = (dir == Direction.RIGHT) ? 2 : 0;

        outlinedOval(g, 11 + lookX + lClawFwd, 31 + bob, 10, 9, CRAB_ORANGE, CRAB_RED, CRAB_LIGHT, OUTLINE);
        outlinedOval(g, 11 + lookX + lClawFwd, 38 + bob, 12, 13, CRAB_ORANGE, CRAB_RED, CRAB_LIGHT, OUTLINE);
        px(g, 14 + lookX + lClawFwd, 40 + bob, 4, 3, WHITE);
        outlinedOval(g, 17 + lookX + lClawFwd, 45 + bob + clawGrip, 13, 10, CRAB_RED, CRAB_DARK, CRAB_ORANGE, OUTLINE);
        px(g, 23 + lookX + lClawFwd, 46 + bob, 5, 3, OUTLINE);

        outlinedOval(g, 43 + lookX + rClawFwd, 31 + bob, 10, 9, CRAB_ORANGE, CRAB_RED, CRAB_LIGHT, OUTLINE);
        outlinedOval(g, 41 + lookX + rClawFwd, 38 + bob, 12, 13, CRAB_ORANGE, CRAB_RED, CRAB_LIGHT, OUTLINE);
        px(g, 45 + lookX + rClawFwd, 40 + bob, 4, 3, WHITE);
        outlinedOval(g, 34 + lookX + rClawFwd, 45 + bob - clawGrip, 13, 10, CRAB_RED, CRAB_DARK, CRAB_ORANGE, OUTLINE);
        px(g, 36 + lookX + rClawFwd, 46 + bob, 5, 3, OUTLINE);
    }

    private static void drawReferenceMantaRay(Graphics2D g, Direction dir, ActionState state, int frame) {
        double phase = (frame / 6.0) * Math.PI * 2.0;
        double swimWave = Math.sin(phase);
        double wingWave = Math.cos(phase);
        int glide = (int) Math.round(swimWave * 2.5);
        int wingMid = (int) Math.round(wingWave * 3.0);
        int wingTip = (int) Math.round(Math.sin(phase - 0.8) * 5.0);
        int tailSway = (int) Math.round(Math.sin(phase - 1.4) * 3.0);

        if (dir == Direction.LEFT || dir == Direction.RIGHT) {
            boolean right = (dir == Direction.RIGHT);
            int s = right ? 1 : -1;
            int cx = 32;

            px(g, right ? 6 : 38, 31 + glide + tailSway / 2, 20, 2, MANTA_TAIL);
            px(g, right ? 22 : 38, 31 + glide, 4, 2, MANTA_CYAN);

            Polygon sideBody = new Polygon(
                    new int[]{
                        (cx + 22 * s) * UNIT,
                        (cx + 12 * s) * UNIT,
                        (cx - 8 * s) * UNIT,
                        (cx - 12 * s) * UNIT,
                        (cx - 2 * s) * UNIT,
                        (cx + 14 * s) * UNIT
                    },
                    new int[]{
                        (29 + glide) * UNIT,
                        (21 + glide + wingMid / 2) * UNIT,
                        (18 + glide + wingTip) * UNIT,
                        (23 + glide + wingTip) * UNIT,
                        (37 + glide - wingMid / 2) * UNIT,
                        (35 + glide) * UNIT
                    },
                    6
            );
            fillOutlinedPoly(g, sideBody, MANTA_TEAL, OUTLINE);

            Polygon sideHorn = new Polygon(
                    new int[]{(cx + 18 * s) * UNIT, (cx + 27 * s) * UNIT, (cx + 26 * s) * UNIT, (cx + 17 * s) * UNIT},
                    new int[]{(26 + glide) * UNIT, (23 + glide) * UNIT, (26 + glide) * UNIT, (29 + glide) * UNIT},
                    4
            );
            fillOutlinedPoly(g, sideHorn, MANTA_TEAL, OUTLINE);
            px(g, right ? cx + 22 : cx - 26, 24 + glide, 4, 2, MANTA_CYAN);

            px(g, right ? cx - 4 : cx - 14, 26 + glide, 18, 2, MANTA_CYAN);
            px(g, right ? cx - 8 : cx - 4, 22 + glide + wingTip / 2, 12, 2, MANTA_CYAN);
            px(g, right ? cx + 12 : cx - 15, 27 + glide, 3, 3, OUTLINE);
            px(g, right ? cx + 13 : cx - 14, 28 + glide, 2, 2, WHITE);

            int rippleX = right ? 10 - (frame * 2) % 8 : 48 + (frame * 2) % 8;
            px(g, rippleX, 24 + glide, 5, 1, new Color(24, 224, 252, 160));
            px(g, rippleX + 2, 38 + glide, 5, 1, new Color(24, 224, 252, 160));
            return;
        }

        boolean facingDown = (dir == Direction.DOWN);
        int vDir = facingDown ? 1 : -1;
        int cy = 30;

        int tailStartY = cy - 12 * vDir + glide;
        int tailEndY = tailStartY - 19 * vDir;
        drawThickSegment(g, 32, tailStartY, 32 + tailSway, tailEndY, 2, MANTA_TAIL, OUTLINE);
        px(g, 31, Math.min(tailStartY, tailStartY - 4 * vDir), 2, 4, MANTA_CYAN);

        Polygon manta = new Polygon(
                new int[]{
                    32 * UNIT,
                    38 * UNIT,
                    59 * UNIT,
                    57 * UNIT,
                    43 * UNIT,
                    32 * UNIT,
                    21 * UNIT,
                    7 * UNIT,
                    5 * UNIT,
                    26 * UNIT
                },
                new int[]{
                    (cy + 16 * vDir + glide) * UNIT,
                    (cy + 16 * vDir + glide) * UNIT,
                    (cy + 1 * vDir + glide + wingTip) * UNIT,
                    (cy - 3 * vDir + glide + wingTip) * UNIT,
                    (cy - 3 * vDir + glide + wingMid) * UNIT,
                    (cy - 12 * vDir + glide) * UNIT,
                    (cy - 3 * vDir + glide + wingMid) * UNIT,
                    (cy - 3 * vDir + glide + wingTip) * UNIT,
                    (cy + 1 * vDir + glide + wingTip) * UNIT,
                    (cy + 16 * vDir + glide) * UNIT
                },
                10
        );
        fillOutlinedPoly(g, manta, MANTA_TEAL, OUTLINE);

        Polygon leftHorn = new Polygon(
                new int[]{25 * UNIT, 27 * UNIT, 29 * UNIT, 28 * UNIT},
                new int[]{
                    (cy + 14 * vDir + glide) * UNIT,
                    (cy + 23 * vDir + glide) * UNIT,
                    (cy + 23 * vDir + glide) * UNIT,
                    (cy + 15 * vDir + glide) * UNIT
                },
                4
        );
        fillOutlinedPoly(g, leftHorn, MANTA_TEAL, OUTLINE);
        px(g, 27, cy + 19 * vDir + glide - (facingDown ? 0 : 2), 2, 3, MANTA_CYAN);

        Polygon rightHorn = new Polygon(
                new int[]{39 * UNIT, 37 * UNIT, 35 * UNIT, 36 * UNIT},
                new int[]{
                    (cy + 14 * vDir + glide) * UNIT,
                    (cy + 23 * vDir + glide) * UNIT,
                    (cy + 23 * vDir + glide) * UNIT,
                    (cy + 15 * vDir + glide) * UNIT
                },
                4
        );
        fillOutlinedPoly(g, rightHorn, MANTA_TEAL, OUTLINE);
        px(g, 35, cy + 19 * vDir + glide - (facingDown ? 0 : 2), 2, 3, MANTA_CYAN);

        for (int step = 0; step < 4; step++) {
            int wy = cy + (10 - step * 3) * vDir + glide;
            int span = 6 + step * 6;
            px(g, 31 - span, wy, 4, 2, MANTA_DARK);
            px(g, 31 + span - 2, wy, 4, 2, MANTA_DARK);
        }

        px(g, 29, cy + (facingDown ? 4 : -15) + glide, 2, 12, MANTA_CYAN);
        px(g, 33, cy + (facingDown ? 4 : -15) + glide, 2, 12, MANTA_CYAN);
        px(g, 31, cy - 10 + glide, 2, 20, MANTA_CYAN);

        px(g, 21, cy + 2 * vDir + glide + wingMid / 2, 7, 2, MANTA_CYAN);
        px(g, 36, cy + 2 * vDir + glide + wingMid / 2, 7, 2, MANTA_CYAN);

        px(g, 11, cy + 2 * vDir + glide + wingTip, 2, 2, MANTA_CYAN);
        px(g, 51, cy + 2 * vDir + glide + wingTip, 2, 2, MANTA_CYAN);

        if (facingDown) {
            px(g, 25, cy + 10 + glide, 3, 3, OUTLINE);
            px(g, 26, cy + 11 + glide, 2, 2, WHITE);
            px(g, 36, cy + 10 + glide, 3, 3, OUTLINE);
            px(g, 36, cy + 11 + glide, 2, 2, WHITE);
        }

        int wakeOffset = (frame * 3) % 10;
        px(g, 16, cy - (8 + wakeOffset) * vDir, 2, 3, new Color(24, 224, 252, 150));
        px(g, 46, cy - (8 + wakeOffset) * vDir, 2, 3, new Color(24, 224, 252, 150));
    }

    private static void drawReferenceReefGolem(Graphics2D g, Direction dir, ActionState state, int frame) {
        double slowPhase = (frame / 6.0) * Math.PI;
        double heavyWave = Math.sin(slowPhase);
        int stomp = (int) Math.round(Math.abs(heavyWave) * 2.0);
        int leftStep = (frame < 3) ? (frame == 1 ? 3 : 1) : 0;
        int rightStep = (frame >= 3) ? (frame == 4 ? 3 : 1) : 0;
        int armDrag = (int) Math.round(Math.cos(slowPhase) * 2.5);
        int lookX = (dir == Direction.RIGHT) ? 3 : (dir == Direction.LEFT ? -3 : 0);

        px(g, 11 + lookX / 2, 57, 42, 4, SHADOW);

        Polygon fanBase = new Polygon(
                new int[]{
                    (36 + lookX / 2) * UNIT,
                    (52 + lookX / 2) * UNIT,
                    (60 + lookX / 2) * UNIT,
                    (54 + lookX / 2) * UNIT,
                    (39 + lookX / 2) * UNIT
                },
                new int[]{
                    (20 + stomp) * UNIT,
                    (5 + stomp) * UNIT,
                    (11 + stomp) * UNIT,
                    (26 + stomp) * UNIT,
                    (27 + stomp) * UNIT
                },
                5
        );
        fillOutlinedPoly(g, fanBase, GOLEM_FAN_DARK, OUTLINE);
        px(g, 47 + lookX / 2, 9 + stomp, 4, 10, GOLEM_FAN_OLIVE);
        px(g, 52 + lookX / 2, 13 + stomp, 4, 9, GOLEM_FAN_OLIVE);
        px(g, 49 + lookX / 2, 11 + stomp, 2, 2, AQUA_LIGHT);
        px(g, 53 + lookX / 2, 16 + stomp, 2, 2, AQUA_LIGHT);

        drawTriangle(g, 15 + lookX / 2, 21 + stomp, 13 + lookX / 2, 10 + stomp, 20 + lookX / 2, 19 + stomp, GOLEM_CRYSTAL, OUTLINE);
        drawTriangle(g, 19 + lookX / 2, 20 + stomp, 19 + lookX / 2, 8 + stomp, 25 + lookX / 2, 19 + stomp, TAN_SHADE(), OUTLINE);
        drawTriangle(g, 23 + lookX / 2, 20 + stomp, 25 + lookX / 2, 11 + stomp, 28 + lookX / 2, 20 + stomp, GOLEM_CRYSTAL, OUTLINE);

        px(g, 19 + lookX / 2, 41 - leftStep / 2, 10, 16 - leftStep / 2, OUTLINE);
        px(g, 20 + lookX / 2, 42 - leftStep / 2, 8, 14 - leftStep / 2, REEF_DARK);
        px(g, 21 + lookX / 2, 43 - leftStep / 2, 3, 6, GOLEM_MUSH_PURPLE);
        px(g, 24 + lookX / 2, 48 - leftStep / 2, 3, 5, GOLEM_MOSS);
        px(g, 17 + lookX / 2, 55 - leftStep, 12, 4, OUTLINE);
        px(g, 18 + lookX / 2, 56 - leftStep, 10, 2, HARNESS_BROWN);

        px(g, 35 + lookX / 2, 41 - rightStep / 2, 10, 16 - rightStep / 2, OUTLINE);
        px(g, 36 + lookX / 2, 42 - rightStep / 2, 8, 14 - rightStep / 2, GOLEM_LEG_OLIVE);
        px(g, 37 + lookX / 2, 43 - rightStep / 2, 3, 12 - rightStep / 2, CRAB_BELLY);
        px(g, 41 + lookX / 2, 46 - rightStep / 2, 2, 6, GOLEM_MOSS);
        px(g, 35 + lookX / 2, 55 - rightStep, 12, 4, OUTLINE);
        px(g, 36 + lookX / 2, 56 - rightStep, 10, 2, GOLEM_LEG_OLIVE);

        Polygon torso = new Polygon(
                new int[]{
                    (17 + lookX / 2) * UNIT,
                    (46 + lookX / 2) * UNIT,
                    (43 + lookX / 2) * UNIT,
                    (20 + lookX / 2) * UNIT
                },
                new int[]{
                    (20 + stomp) * UNIT,
                    (20 + stomp) * UNIT,
                    (42 + stomp) * UNIT,
                    (42 + stomp) * UNIT
                },
                4
        );
        fillOutlinedPoly(g, torso, REEF_DARK, OUTLINE);
        px(g, 22 + lookX / 2, 24 + stomp, 6, 6, GOLEM_MOSS);
        px(g, 32 + lookX / 2, 26 + stomp, 7, 6, AQUA_DARK);
        px(g, 25 + lookX / 2, 32 + stomp, 10, 7, GOLEM_TENTACLE);
        px(g, 28 + lookX / 2, 28 + stomp, 4, 4, GOLEM_MUSH_RED);

        drawThickSegment(g, 16 + lookX / 2, 25 + stomp, 9 + lookX / 2, 40 + stomp + armDrag, 5, GOLEM_TENTACLE, OUTLINE);
        drawThickSegment(g, 9 + lookX / 2, 40 + stomp + armDrag, 12 + lookX / 2, 54 + armDrag, 4, GOLEM_TENTACLE_LIGHT, OUTLINE);
        px(g, 11 + lookX / 2, 47 + armDrag, 2, 5, GOLEM_MOSS);

        px(g, 11 + lookX / 2, 21 + stomp, 11, 4, OUTLINE);
        px(g, 12 + lookX / 2, 22 + stomp, 9, 2, GOLEM_MOSS);
        for (int ax = 10; ax <= 20; ax += 3) {
            px(g, ax + lookX / 2, 24 + stomp, 2, 6, OUTLINE);
            px(g, ax + lookX / 2, 25 + stomp, 2, 4, GOLEM_ANEMONE);
        }

        drawThickSegment(g, 46 + lookX / 2, 24 + stomp, 50 + lookX / 2, 41 + stomp - armDrag, 5, GOLEM_TENTACLE, OUTLINE);
        drawThickSegment(g, 50 + lookX / 2, 41 + stomp - armDrag, 58 + lookX / 2, 37 + stomp - armDrag, 4, GOLEM_TENTACLE_LIGHT, OUTLINE);
        outlinedOval(g, 55 + lookX / 2, 34 + stomp - armDrag, 5, 5, CRAB_BELLY, REEF_DARK, WHITE, OUTLINE);

        px(g, 37 + lookX / 2, 16 + stomp, 13, 7, OUTLINE);
        for (int tx = 38; tx <= 47; tx += 3) {
            px(g, tx + lookX / 2, 16 + stomp, 2, 5, GOLEM_TUBE_GOLD);
        }
        px(g, 36 + lookX / 2, 21 + stomp, 15, 4, OUTLINE);
        px(g, 37 + lookX / 2, 22 + stomp, 13, 2, GOLEM_MOSS);

        int headX = 24 + lookX;
        int headY = 10 + stomp;
        outlinedOval(g, headX, headY, 15, 5, GOLEM_MUSH_PURPLE, OUTLINE, GOLEM_MUSH_RED, OUTLINE);
        outlinedOval(g, headX + 1, headY + 4, 13, 5, GOLEM_MUSH_RED, GOLEM_MUSH_PURPLE, CORAL_PINK, OUTLINE);
        outlinedOval(g, headX + 2, headY + 8, 11, 5, GOLEM_MUSH_PURPLE, OUTLINE, GOLEM_MUSH_RED, OUTLINE);

        if (dir != Direction.UP) {
            int eyeShift = (dir == Direction.RIGHT) ? 2 : (dir == Direction.LEFT ? -2 : 0);
            px(g, headX + 4 + eyeShift, headY + 6, 2, 2, SUN_GOLD);
            px(g, headX + 9 + eyeShift, headY + 6, 2, 2, SUN_GOLD);
        }
    }

    private static Color TAN_SHADE() {
        return new Color(168, 156, 138);
    }

    private static void drawReferenceLeviathan(Graphics2D g, Direction dir, ActionState state, int frame) {
        double phase = (frame / 6.0) * Math.PI * 2.0;
        double slitherWave = Math.sin(phase);
        double counterWave = Math.cos(phase);

        int bodySwayX = (int) Math.round(slitherWave * 4.5);
        int midSwayX = (int) Math.round(-slitherWave * 5.0);
        int headSwayX = (int) Math.round(slitherWave * 4.0);
        int bobY = (int) Math.round(counterWave * 1.5);

        boolean skillActive = (state == ActionState.PLACE_BOMB || state == ActionState.HURT);
        int jawOpen = skillActive ? 7 : ((frame == 2 || frame == 3) ? 2 : 0);

        boolean facingLeft = (state == ActionState.IDLE) ? (frame >= 3) : (dir == Direction.LEFT);
        int hDir = facingLeft ? -1 : 1;
        int cx = 32;
        int cy = 34 + bobY;

        px(g, 13 + bodySwayX / 2, 57, 38, 4, SHADOW);

        Color streamMain = new Color(56, 189, 248, 175);
        Color streamBright = new Color(224, 242, 254, 210);
        int flowShift = (frame * 3) % 12;

        g.setColor(streamMain);
        g.setStroke(new BasicStroke(2 * UNIT, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawArc((10 + midSwayX) * UNIT, (24 + bobY) * UNIT, 44 * UNIT, 26 * UNIT, 150 + flowShift * 3, 75);
        g.drawArc((12 + bodySwayX) * UNIT, (14 + bobY) * UNIT, 40 * UNIT, 24 * UNIT, 330 - flowShift * 3, 70);

        px(g, 8 + midSwayX, 34 + bobY - (flowShift % 6), 5, 2, streamBright);
        px(g, 51 - midSwayX, 30 + bobY + (flowShift % 6), 5, 2, streamBright);
        px(g, 14 + bodySwayX, 46 + bobY, 6, 2, streamMain);
        px(g, 45 - bodySwayX, 20 + bobY, 6, 2, streamMain);
        px(g, 48 + headSwayX, 12 - (flowShift % 5), 3, 3, streamBright);
        px(g, 12 - headSwayX, 22 + (flowShift % 5), 2, 2, streamBright);

        int tailBaseX = cx + 10 * hDir + bodySwayX;
        int tailTipX = cx + 19 * hDir - midSwayX;
        int tailTipY = cy + 11;
        drawThickSegment(g, tailBaseX, cy + 18, tailTipX, tailTipY, 4, LEV_BODY_TEAL, OUTLINE);
        drawThickSegment(g, tailTipX, tailTipY, cx + 14 * hDir - bodySwayX / 2, cy + 4, 2, LEV_BODY_LIGHT, OUTLINE);

        int loopCenterX = cx - 8 * hDir + bodySwayX;
        g.setColor(OUTLINE);
        g.setStroke(new BasicStroke(11 * UNIT, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawOval((loopCenterX - 9) * UNIT, (cy + 4) * UNIT, 22 * UNIT, 18 * UNIT);

        g.setColor(LEV_BODY_TEAL);
        g.setStroke(new BasicStroke(8 * UNIT, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawOval((loopCenterX - 9) * UNIT, (cy + 4) * UNIT, 22 * UNIT, 18 * UNIT);

        int neckMidX = cx - 8 * hDir + midSwayX;
        int neckMidY = cy - 4;
        int neckTopX = cx - 3 * hDir + headSwayX;
        int neckTopY = cy - 17;

        drawThickSegment(g, cx + 8 * hDir + bodySwayX, cy + 18, neckMidX, neckMidY, 8, LEV_BODY_TEAL, OUTLINE);
        drawThickSegment(g, neckMidX, neckMidY, neckTopX, neckTopY, 6, LEV_BODY_TEAL, OUTLINE);

        drawThickSegment(g, cx + 9 * hDir + bodySwayX, cy + 16, neckMidX + 2 * hDir, neckMidY + 1, 3, LEV_BELLY_GOLD, LEV_BELLY_SHADE);

        for (int i = 0; i < 6; i++) {
            double t = i / 5.0;
            int sx = (int) Math.round((cx + 7 * hDir + bodySwayX) * (1.0 - t) + neckTopX * t);
            int sy = (int) Math.round((cy + 15) * (1.0 - t) + neckTopY * t);
            px(g, sx - 1, sy, 2, 2, LEV_BODY_DARK);
            if (i == 2 || i == 4) {
                drawTriangle(g, sx - 3 * hDir, sy, sx - 8 * hDir, sy - 2, sx - 4 * hDir, sy + 3, LEV_BODY_LIGHT, OUTLINE);
            }
        }

        int headX = neckTopX;
        int headY = neckTopY;

        drawTriangle(
                g,
                headX - 2 * hDir,
                headY - 2,
                headX - 9 * hDir,
                headY - 9,
                headX + 3 * hDir,
                headY - 4,
                LEV_BODY_LIGHT,
                OUTLINE
        );

        int upperPitch = skillActive ? -3 : 0;
        Polygon snout = new Polygon(
                new int[]{
                    (headX - 3 * hDir) * UNIT,
                    (headX + 16 * hDir) * UNIT,
                    (headX + 16 * hDir) * UNIT,
                    (headX + 3 * hDir) * UNIT,
                    (headX - 2 * hDir) * UNIT
                },
                new int[]{
                    (headY - 4) * UNIT,
                    (headY - 2 + upperPitch) * UNIT,
                    (headY + 2 + upperPitch) * UNIT,
                    (headY + 2) * UNIT,
                    (headY + 3) * UNIT
                },
                5
        );
        fillOutlinedPoly(g, snout, LEV_BODY_TEAL, OUTLINE);

        if (jawOpen >= 4) {
            int mLeft = Math.min(headX + 2 * hDir, headX + 14 * hDir);
            px(g, mLeft, headY + 2, 12, jawOpen + 1, new Color(56, 22, 48));
            int orbX = headX + (facingLeft ? -11 : 7);
            int orbR = (frame % 2 == 0) ? 6 : 5;
            outlinedOval(g, orbX, headY + 2, orbR, orbR, MANTA_CYAN, AQUA_MAIN, WHITE, OUTLINE);
        }

        Polygon lowerJaw = new Polygon(
                new int[]{
                    (headX + 2 * hDir) * UNIT,
                    (headX + 14 * hDir) * UNIT,
                    (headX + 14 * hDir) * UNIT,
                    (headX + 1 * hDir) * UNIT
                },
                new int[]{
                    (headY + 3 + jawOpen) * UNIT,
                    (headY + 3 + jawOpen) * UNIT,
                    (headY + 6 + jawOpen) * UNIT,
                    (headY + 6 + jawOpen) * UNIT
                },
                4
        );
        fillOutlinedPoly(g, lowerJaw, LEV_BODY_DARK, OUTLINE);

        for (int f = 0; f < 3; f++) {
            int fx = headX + (5 + f * 4) * hDir;
            px(g, fx, headY + 2 + upperPitch / 2, 1, 2, WHITE);
            px(g, fx + hDir, headY + 2 + jawOpen, 1, 2, WHITE);
        }

        int eyeX = facingLeft ? headX - 5 : headX + 3;
        px(g, eyeX, headY - 2, 3, 2, skillActive ? SUN_GOLD : LEV_EYE_RED);
    }

    private static void drawAbyssalJelly(Graphics2D g, Direction dir, ActionState state, int frame) {
        double phase = (frame / 6.0) * Math.PI * 2.0;
        int hover = (int) Math.round(Math.sin(phase) * 3.0);
        int pulseW = (frame == 1 || frame == 2) ? 2 : 0;
        int driftX = (dir == Direction.RIGHT) ? 3 : (dir == Direction.LEFT ? -3 : 0);

        px(g, 20 + driftX / 2, 57, 24, 3, new Color(88, 28, 148, 85));

        int[] tx = {19, 25, 32, 39, 45};
        for (int i = 0; i < tx.length; i++) {
            int wave1 = (int) Math.round(Math.sin(phase + i * 1.1) * 3.5) - driftX;
            int wave2 = (int) Math.round(Math.cos(phase + i * 1.1) * 4.5) - driftX * 2;
            int len = (i == 2) ? 58 : (i % 2 == 0 ? 54 : 56);
            Color tc = (i % 2 == 0) ? JELLY_GLOW : JELLY_DARK;
            drawThickSegment(g, tx[i] + driftX / 2, 31 + hover, tx[i] + wave1, 43 + hover, 2, tc, OUTLINE);
            drawThickSegment(g, tx[i] + wave1, 43 + hover, tx[i] + wave2, len, 2, JELLY_MAIN, OUTLINE);
        }

        Polygon bell = new Polygon(
                new int[]{
                    (32 + driftX) * UNIT,
                    (46 + pulseW + driftX) * UNIT,
                    (49 + pulseW + driftX) * UNIT,
                    (42 + driftX) * UNIT,
                    (36 + driftX) * UNIT,
                    (32 + driftX) * UNIT,
                    (28 + driftX) * UNIT,
                    (22 + driftX) * UNIT,
                    (15 - pulseW + driftX) * UNIT,
                    (18 - pulseW + driftX) * UNIT
                },
                new int[]{
                    (10 + hover) * UNIT,
                    (16 + hover) * UNIT,
                    (29 + hover) * UNIT,
                    (32 + hover) * UNIT,
                    (29 + hover) * UNIT,
                    (32 + hover) * UNIT,
                    (29 + hover) * UNIT,
                    (32 + hover) * UNIT,
                    (29 + hover) * UNIT,
                    (16 + hover) * UNIT
                },
                10
        );
        fillOutlinedPoly(g, bell, JELLY_MAIN, OUTLINE);

        px(g, 25 + driftX, 16 + hover, 14, 7, JELLY_DARK);
        px(g, 27 + driftX, 17 + hover, 4, 5, JELLY_GLOW);
        px(g, 33 + driftX, 17 + hover, 4, 5, JELLY_GLOW);
        px(g, 23 + driftX, 13 + hover, 18, 2, WHITE);

        if (dir != Direction.UP) {
            int eyeShift = (dir == Direction.RIGHT) ? 3 : (dir == Direction.LEFT ? -3 : 0);
            px(g, 24 + driftX + eyeShift, 24 + hover, 4, 4, OUTLINE);
            px(g, 36 + driftX + eyeShift, 24 + hover, 4, 4, OUTLINE);
            px(g, 25 + driftX + eyeShift, 25 + hover, 2, 2, MANTA_CYAN);
            px(g, 37 + driftX + eyeShift, 25 + hover, 2, 2, MANTA_CYAN);
        }
    }

    private static BufferedImage renderBomb(BombType type, int frame) {
        BufferedImage img = new BufferedImage(SPRITE_SIZE, SPRITE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        int[] pulses = {0, 1, 2, 2, 1, 0};
        int pulse = pulses[frame];

        px(g, 15 - pulse, 55, 30 + pulse * 2, 3, new Color(148, 172, 184, 150));
        px(g, 20 - pulse, 58, 20 + pulse * 2, 2, SHADOW);

        if (type == BombType.PUMPED) {
            int p = pulse + 2;
            int bx = 11 - p;
            int by = 18 - p;
            int bw = 38 + p * 2;
            int bh = 37 + p * 2;

            Color main = (frame >= 4) ? new Color(126, 34, 206) : new Color(88, 28, 135);
            Color shade = new Color(46, 16, 101);
            Color hi = new Color(192, 132, 252);

            outlinedOval(g, bx, by, bw, bh, main, shade, hi, OUTLINE);
            px(g, bx + 4, by + bh / 2 - 2, bw - 8, 5, OUTLINE);
            px(g, bx + 5, by + bh / 2 - 1, bw - 10, 3, SUN_GOLD);
            px(g, bx + bw / 2 - 3, by + bh / 2 - 3, 6, 7, SPARK_RED);

            outlinedBox(g, 25, by - 5, 10, 6, SUN_GOLD, OUTLINE);
            px(g, 26, by - 4, 4, 2, WHITE);

            drawCurvedFuseAndSpark(g, 30, by - 5, frame, new Color(216, 180, 254), JELLY_MAIN, SUN_GOLD);
        } else if (type == BombType.REMOTE) {
            int bx = 13 - pulse;
            int by = 20 - pulse;
            int bw = 34 + pulse * 2;
            int bh = 34 + pulse * 2;

            Color main = (frame >= 4) ? new Color(185, 28, 28) : new Color(127, 29, 29);
            Color shade = new Color(69, 10, 10);
            Color hi = new Color(248, 113, 113);

            outlinedOval(g, bx, by, bw, bh, main, shade, hi, OUTLINE);
            px(g, bx + 6, by + bh / 2 - 3, bw - 12, 7, OUTLINE);
            px(g, bx + 7, by + bh / 2 - 2, bw - 14, 5, BOMB_CAP_SHADE);
            px(g, bx + 9, by + bh / 2 - 1, 6, 3, (frame % 2 == 0) ? MANTA_CYAN : SPARK_YELLOW);
            px(g, bx + bw - 15, by + bh / 2 - 1, 6, 3, (frame % 2 == 0) ? SPARK_RED : MANTA_CYAN);

            outlinedBox(g, 25, by - 6, 10, 7, BOMB_CAP, OUTLINE);
            px(g, 26, by - 5, 4, 3, WHITE);

            outlinedBox(g, 28, by - 14, 4, 9, BOMB_CAP_SHADE, OUTLINE);
            Color beacon = (frame % 2 == 0) ? MANTA_CYAN : SPARK_RED;
            outlinedOval(g, 26, by - 18, 8, 6, beacon, OUTLINE, WHITE, OUTLINE);
            if (frame % 2 == 0) {
                px(g, 22, by - 16, 3, 2, MANTA_CYAN);
                px(g, 35, by - 16, 3, 2, MANTA_CYAN);
            }
        } else {
            int bx = 13 - pulse;
            int by = 20 - pulse;
            int bw = 34 + pulse * 2;
            int bh = 34 + pulse * 2;

            outlinedOval(g, bx, by, bw, bh, BOMB_BLACK, BOMB_DARK, BOMB_GRAY, OUTLINE);
            px(g, bx + 6, by + 6, 6, 6, BOMB_GRAY);
            px(g, bx + 7, by + 7, 3, 3, BOMB_HIGHLIGHT);
            px(g, bx + 11, by + 5, 2, 2, BOMB_HIGHLIGHT);
            px(g, bx + 5, by + 11, 2, 2, BOMB_HIGHLIGHT);

            outlinedBox(g, 25, by - 5, 10, 6, BOMB_CAP, OUTLINE);
            px(g, 26, by - 4, 4, 4, WHITE);
            px(g, 31, by - 4, 3, 4, BOMB_CAP_SHADE);

            drawCurvedFuseAndSpark(g, 30, by - 5, frame, SPARK_YELLOW, SPARK_ORANGE, SPARK_RED);
        }

        g.dispose();
        return img;
    }

    private static void drawCurvedFuseAndSpark(
            Graphics2D g,
            int startX,
            int startY,
            int frame,
            Color coreCol,
            Color midCol,
            Color outerCol) {
        px(g, startX - 1, startY - 4, 4, 4, OUTLINE);
        px(g, startX, startY - 3, 2, 3, FUSE_BROWN);

        px(g, startX + 1, startY - 7, 6, 4, OUTLINE);
        px(g, startX + 2, startY - 6, 4, 2, FUSE_BROWN);

        px(g, startX + 5, startY - 6, 5, 4, OUTLINE);
        px(g, startX + 6, startY - 5, 3, 2, FUSE_BROWN);

        int sx = startX + 11;
        int sy = startY - 5;
        int flick = (frame % 2 == 0) ? 0 : 1;

        px(g, sx - 4 - flick, sy - 4, 9 + flick * 2, 9, outerCol);
        px(g, sx - 2, sy - 6 - flick, 5, 13 + flick * 2, outerCol);

        px(g, sx - 3, sy - 3, 7, 7, midCol);
        px(g, sx - 5, sy - 1, 11, 3, midCol);

        px(g, sx - 2, sy - 2, 5, 5, coreCol);
        px(g, sx - 1, sy - 1, 3, 3, WHITE);

        px(g, sx - 6, sy + 5 + flick, 2, 2, midCol);
        px(g, sx + 6, sy - 5 - flick, 2, 2, outerCol);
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
                px(g, 2, 2, 60, 60, new Color(28, 56, 108));
                px(g, 2, 2, 60, 7, new Color(125, 211, 252));
                px(g, 2, 2, 6, 60, new Color(56, 189, 248));
                px(g, 2, 55, 60, 7, new Color(12, 22, 46));
                px(g, 56, 2, 6, 60, new Color(12, 22, 46));
                px(g, 8, 30, 48, 3, OUTLINE);
                px(g, 31, 9, 3, 21, OUTLINE);
                px(g, 18, 33, 3, 22, OUTLINE);
                px(g, 44, 33, 3, 22, OUTLINE);
                px(g, 9, 9, 4, 4, SUN_GOLD);
                px(g, 51, 9, 4, 4, SUN_GOLD);
                px(g, 9, 51, 4, 4, SUN_GOLD);
                px(g, 51, 51, 4, 4, SUN_GOLD);
                break;

            case 'D':
                drawAnimatedTreasureChest(g, frame);
                break;

            case 'R':
                px(g, 0, 0, 64, 64, new Color(14, 34, 70));
                px(g, 6, 10, 52, 46, OUTLINE);
                px(g, 8, 12, 48, 42, REEF_STONE);
                px(g, 10, 12, 44, 10, new Color(148, 163, 184));
                px(g, 10, 46, 44, 8, REEF_DARK);
                px(g, 42, 16, 8, 6, CORAL_PINK);
                break;

            case 'W':
                px(g, 0, 0, 64, 64, new Color(2, 104, 174));
                px(g, 2, 2, 60, 60, new Color(14, 165, 233));
                int shift = frame * 4;
                px(g, (6 + shift) % 44, 14, 16, 4, AQUA_LIGHT);
                px(g, (10 + shift) % 44, 12, 8, 2, WHITE);
                px(g, (36 - shift + 44) % 44, 32, 18, 4, AQUA_LIGHT);
                px(g, (14 + shift) % 44, 48, 14, 4, AQUA_LIGHT);
                break;

            case 'S':
                drawSwitchPlankOnto(g, false, frame);
                break;

            case 'G':
                px(g, 0, 0, 64, 64, new Color(14, 34, 70));
                px(g, 4, 4, 56, 56, OUTLINE);
                px(g, 6, 6, 52, 52, new Color(92, 42, 14));
                for (int bx = 10; bx <= 48; bx += 12) {
                    px(g, bx, 6, 6, 52, SUN_GOLD_DARK);
                    px(g, bx + 1, 6, 3, 52, SUN_GOLD);
                }
                px(g, 6, 26, 52, 12, OUTLINE);
                px(g, 8, 28, 48, 8, AQUA_DARK);
                px(g, 26, 24, 12, 16, SUN_GOLD);
                break;

            case 'X':
                drawReferenceExitDoor(g, frame);
                break;

            default:
                px(g, 0, 0, 64, 64, new Color(14, 32, 68));
                px(g, 1, 1, 62, 62, new Color(20, 48, 96));
                px(g, 2, 2, 60, 2, new Color(32, 72, 134));
                px(g, 2, 2, 2, 60, new Color(32, 72, 134));
                px(g, 58, 4, 4, 58, new Color(15, 36, 76));
                px(g, 4, 58, 58, 4, new Color(15, 36, 76));
                px(g, 14, 14, 3, 3, new Color(46, 94, 168));
                px(g, 46, 44, 3, 3, new Color(46, 94, 168));
                break;
        }

        g.dispose();
        return img;
    }

    private static void drawReferenceExitDoor(Graphics2D g, int frame) {
        px(g, 0, 0, 64, 64, new Color(14, 32, 68));
        px(g, 1, 1, 62, 62, new Color(20, 48, 96));

        int leafFloat = (frame == 1 || frame == 2) ? -1 : 0;

        drawTriangle(g, 5, 38, 12, 29, 13, 45, DOOR_LEAF_GREEN, OUTLINE);
        drawTriangle(g, 59, 38, 52, 29, 51, 45, DOOR_LEAF_GREEN, OUTLINE);
        px(g, 7, 36, 3, 7, DOOR_LEAF_DARK);
        px(g, 54, 36, 3, 7, DOOR_LEAF_DARK);

        drawTriangle(g, 9, 16 + leafFloat, 12, 9 + leafFloat, 14, 17 + leafFloat, DOOR_LEAF_GREEN, OUTLINE);
        drawTriangle(g, 16, 12 - leafFloat, 19, 6 - leafFloat, 20, 13 - leafFloat, DOOR_LEAF_GREEN, OUTLINE);
        drawTriangle(g, 55, 16 + leafFloat, 52, 9 + leafFloat, 50, 17 + leafFloat, DOOR_LEAF_GREEN, OUTLINE);
        drawTriangle(g, 48, 12 - leafFloat, 45, 6 - leafFloat, 44, 13 - leafFloat, DOOR_LEAF_GREEN, OUTLINE);

        Polygon archOuter = new Polygon(
                new int[]{13 * UNIT, 22 * UNIT, 42 * UNIT, 51 * UNIT, 51 * UNIT, 13 * UNIT},
                new int[]{23 * UNIT, 11 * UNIT, 11 * UNIT, 23 * UNIT, 54 * UNIT, 54 * UNIT},
                6
        );
        fillOutlinedPoly(g, archOuter, DOOR_STONE, OUTLINE);

        Polygon archInner = new Polygon(
                new int[]{18 * UNIT, 25 * UNIT, 39 * UNIT, 46 * UNIT, 46 * UNIT, 18 * UNIT},
                new int[]{25 * UNIT, 16 * UNIT, 16 * UNIT, 25 * UNIT, 54 * UNIT, 54 * UNIT},
                6
        );
        fillOutlinedPoly(g, archInner, DOOR_INNER_PURPLE, OUTLINE);

        px(g, 11, 21, 9, 34, OUTLINE);
        px(g, 12, 22, 7, 32, DOOR_STONE);
        px(g, 12, 22, 2, 32, DOOR_STONE_LIGHT);
        px(g, 10, 20, 11, 6, OUTLINE);
        px(g, 11, 21, 9, 4, DOOR_STONE_LIGHT);

        px(g, 44, 21, 9, 34, OUTLINE);
        px(g, 45, 22, 7, 32, DOOR_STONE);
        px(g, 45, 22, 2, 32, DOOR_STONE_LIGHT);
        px(g, 43, 20, 11, 6, OUTLINE);
        px(g, 44, 21, 9, 4, DOOR_STONE_LIGHT);

        Polygon woodDoor = new Polygon(
                new int[]{22 * UNIT, 27 * UNIT, 37 * UNIT, 42 * UNIT, 42 * UNIT, 22 * UNIT},
                new int[]{25 * UNIT, 20 * UNIT, 20 * UNIT, 25 * UNIT, 53 * UNIT, 53 * UNIT},
                6
        );
        fillOutlinedPoly(g, woodDoor, DOOR_WOOD, OUTLINE);

        px(g, 25, 23, 2, 29, DOOR_WOOD_DARK);
        px(g, 31, 21, 2, 31, DOOR_WOOD_DARK);
        px(g, 37, 23, 2, 29, DOOR_WOOD_DARK);
        px(g, 28, 40, 6, 12, DOOR_WOOD_LIGHT);
        px(g, 23, 51, 18, 2, SUN_GOLD);

        px(g, 37, 36, 4, 6, OUTLINE);
        px(g, 38, 37, 2, 4, SUN_GOLD);
        px(g, 36, 38, 3, 2, SUN_GOLD);

        Polygon crest = new Polygon(
                new int[]{32 * UNIT, 38 * UNIT, 32 * UNIT, 26 * UNIT},
                new int[]{5 * UNIT, 11 * UNIT, 17 * UNIT, 11 * UNIT},
                4
        );
        fillOutlinedPoly(g, crest, SUN_GOLD, OUTLINE);
        Color gemCol = (frame % 2 == 0) ? MANTA_CYAN : WHITE;
        px(g, 30, 9, 4, 4, gemCol);

        px(g, 6, 54, 52, 7, OUTLINE);
        px(g, 7, 55, 50, 5, DOOR_STONE);
        px(g, 8, 55, 48, 2, DOOR_STONE_LIGHT);
        px(g, 3, 58, 58, 4, OUTLINE);
        px(g, 4, 59, 56, 2, DOOR_STONE_DARK);

        px(g, 19, 30, 26, 11, new Color(16, 12, 24, 215));
        px(g, 20, 31, 24, 9, new Color(28, 20, 36, 220));
        PixelFontRenderer.drawCenteredText(g, "EXIT", 32 * UNIT, 33 * UNIT, 2, SUN_GOLD, OUTLINE);
    }

    private static BufferedImage renderSwitchPlank(boolean active, int frame) {
        BufferedImage img = new BufferedImage(SPRITE_SIZE, SPRITE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        drawSwitchPlankOnto(g, active, frame);
        g.dispose();
        return img;
    }

    private static void drawSwitchPlankOnto(Graphics2D g, boolean active, int frame) {
        px(g, 0, 0, 64, 64, new Color(14, 32, 68));
        px(g, 1, 1, 62, 62, new Color(20, 48, 96));

        px(g, 10, 42, 44, 14, SHADOW);

        px(g, 10, 38, 44, 15, OUTLINE);
        px(g, 12, 40, 40, 11, CHEST_WOOD);
        px(g, 12, 40, 40, 3, CHEST_WOOD_LIGHT);
        px(g, 12, 48, 40, 3, CHEST_WOOD_DARK);

        px(g, 11, 39, 4, 13, TANK_STEEL);
        px(g, 49, 39, 4, 13, TANK_STEEL);
        px(g, 12, 41, 2, 2, WHITE);
        px(g, 50, 41, 2, 2, WHITE);

        px(g, 23, 35, 18, 8, OUTLINE);
        px(g, 25, 36, 14, 6, TANK_LIGHT);
        px(g, 27, 37, 10, 3, OUTLINE);

        int tipX = active ? 43 : 21;
        int tipY = active ? 26 : 16;
        drawThickSegment(g, 32, 38, tipX, tipY, 3, TANK_LIGHT, OUTLINE);

        Color knobFill = active ? COOP_MAIN : CORAL_PINK;
        Color knobShade = active ? COOP_DARK : CORAL_DARK;
        outlinedOval(g, tipX - 5, tipY - 5, 10, 10, knobFill, knobShade, WHITE, OUTLINE);

        int glowPulse = (frame % 2 == 0) ? 1 : 0;
        px(g, 29, 44, 6, 3, active ? MANTA_CYAN : (glowPulse == 0 ? SUN_GOLD : CORAL_PINK));
    }

    private static BufferedImage renderRemoteCollectible(int frame) {
        BufferedImage img = new BufferedImage(SPRITE_SIZE, SPRITE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        int[] ringExpand = {0, 2, 4, 5, 3, 1};
        int expand = ringExpand[frame];
        int bob = (frame == 2 || frame == 3) ? -2 : 0;

        int ringSize = 44 + expand * 2;
        int ringPos = 32 - ringSize / 2;

        g.setColor(new Color(168, 85, 247, 70));
        g.fillOval((ringPos - 2) * UNIT, (ringPos - 2) * UNIT, (ringSize + 4) * UNIT, (ringSize + 4) * UNIT);

        g.setColor(OUTLINE);
        g.setStroke(new BasicStroke(3 * UNIT));
        g.drawOval(ringPos * UNIT, ringPos * UNIT, ringSize * UNIT, ringSize * UNIT);

        g.setColor((frame % 2 == 0) ? MANTA_CYAN : JELLY_GLOW);
        g.setStroke(new BasicStroke(2 * UNIT));
        g.drawOval((ringPos + 1) * UNIT, (ringPos + 1) * UNIT, (ringSize - 2) * UNIT, (ringSize - 2) * UNIT);

        int bx = 18;
        int by = 22 + bob;
        outlinedBox(g, bx, by, 28, 25, new Color(185, 28, 28), OUTLINE);
        px(g, bx + 2, by + 2, 24, 4, new Color(252, 165, 165));

        outlinedBox(g, bx + 11, by - 9, 6, 10, TANK_LIGHT, OUTLINE);
        outlinedOval(g, bx + 9, by - 14, 10, 7, (frame % 2 == 0) ? MANTA_CYAN : CORAL_PINK, CORAL_DARK, WHITE, OUTLINE);

        px(g, bx + 3, by + 7, 22, 14, REEF_DARK);
        px(g, bx + 4, by + 8, 20, 12, new Color(24, 34, 56));

        int tx = (bx + 6) * UNIT;
        int ty = (by + 10) * UNIT;
        PixelFontRenderer.drawTextWithShadow(g, "RM", tx, ty, 3, SUN_GOLD, OUTLINE);

        g.dispose();
        return img;
    }

    private static void drawAnimatedTreasureChest(Graphics2D g, int frame) {
        px(g, 0, 0, 64, 64, new Color(14, 32, 68));
        px(g, 1, 1, 62, 62, new Color(20, 48, 96));

        double tiltAngle = (frame == 1) ? -0.055 : (frame == 3 ? 0.055 : 0.0);
        int lidLift = (frame == 1 || frame == 3) ? 2 : (frame == 2 ? 3 : 0);

        px(g, 8, 54, 48, 5, SHADOW);

        AffineTransform oldTx = g.getTransform();
        g.rotate(tiltAngle, 32 * UNIT, 52 * UNIT);

        px(g, 10, 31, 44, 24, OUTLINE);
        px(g, 11, 32, 42, 22, CHEST_TRIM);
        px(g, 38, 32, 15, 22, CHEST_TRIM_SHADE);

        px(g, 14, 35, 23, 16, OUTLINE);
        px(g, 15, 36, 21, 14, CHEST_WOOD);
        px(g, 15, 39, 21, 2, CHEST_WOOD_DARK);
        px(g, 15, 44, 21, 2, CHEST_WOOD_DARK);
        px(g, 15, 49, 21, 1, CHEST_WOOD_DARK);

        px(g, 41, 35, 9, 16, OUTLINE);
        px(g, 42, 36, 7, 14, CHEST_WOOD_DARK);
        px(g, 42, 39, 7, 2, OUTLINE);
        px(g, 42, 44, 7, 2, OUTLINE);

        px(g, 12, 33, 2, 2, WHITE);
        px(g, 12, 51, 2, 2, WHITE);
        px(g, 36, 33, 2, 2, WHITE);
        px(g, 36, 51, 2, 2, WHITE);
        px(g, 50, 33, 2, 2, CHEST_TRIM);
        px(g, 50, 51, 2, 2, CHEST_TRIM);

        if (lidLift > 0) {
            px(g, 12, 31 - lidLift, 40, lidLift + 1, OUTLINE);
            px(g, 15, 31 - lidLift, 34, lidLift, SUN_GOLD);
            px(g, 20, 31 - lidLift, 24, Math.max(1, lidLift - 1), WHITE);
        }

        int ly = -lidLift;
        Polygon lidOuter = new Polygon(
                new int[]{13 * UNIT, 47 * UNIT, 54 * UNIT, 54 * UNIT, 10 * UNIT, 10 * UNIT},
                new int[]{
                    (12 + ly) * UNIT,
                    (12 + ly) * UNIT,
                    (19 + ly) * UNIT,
                    (31 + ly) * UNIT,
                    (31 + ly) * UNIT,
                    (19 + ly) * UNIT
                },
                6
        );
        fillOutlinedPoly(g, lidOuter, CHEST_TRIM, OUTLINE);

        Polygon lidPlanks = new Polygon(
                new int[]{16 * UNIT, 36 * UNIT, 41 * UNIT, 13 * UNIT},
                new int[]{
                    (14 + ly) * UNIT,
                    (14 + ly) * UNIT,
                    (28 + ly) * UNIT,
                    (28 + ly) * UNIT
                },
                4
        );
        fillOutlinedPoly(g, lidPlanks, CHEST_WOOD_LIGHT, OUTLINE);
        px(g, 15, 17 + ly, 21, 2, CHEST_WOOD_DARK);
        px(g, 14, 21 + ly, 24, 2, CHEST_WOOD_DARK);
        px(g, 14, 25 + ly, 26, 2, CHEST_WOOD_DARK);

        Polygon archSide = new Polygon(
                new int[]{42 * UNIT, 51 * UNIT, 51 * UNIT, 42 * UNIT},
                new int[]{
                    (17 + ly) * UNIT,
                    (21 + ly) * UNIT,
                    (29 + ly) * UNIT,
                    (29 + ly) * UNIT
                },
                4
        );
        fillOutlinedPoly(g, archSide, CHEST_INTERIOR, OUTLINE);
        px(g, 42, 26 + ly, 9, 3, CHEST_TRIM_SHADE);

        px(g, 22, 29 + ly, 7, 9, OUTLINE);
        px(g, 23, 30 + ly, 5, 7, WHITE);
        px(g, 24, 32 + ly, 3, 4, SUN_GOLD);
        px(g, 25, 33 + ly, 1, 2, OUTLINE);

        if (frame == 1 || frame == 2) {
            int sx = 24;
            int sy = 24 + ly;
            px(g, sx - 4, sy, 9, 2, SUN_GOLD);
            px(g, sx, sy - 4, 2, 9, SUN_GOLD);
            px(g, sx - 2, sy - 2, 5, 5, WHITE);
        }

        g.setTransform(oldTx);
    }

    private static void drawBubbleDaze(Graphics2D g, int frame, int cx, int cy) {
        double a = (frame / 6.0) * Math.PI * 2.0;
        int ox = (int) Math.round(Math.cos(a) * 12);
        int oy = (int) Math.round(Math.sin(a) * 3);
        outlinedOval(g, cx + ox - 3, cy + oy - 3, 6, 6, AQUA_LIGHT, AQUA_MAIN, WHITE, OUTLINE);
        outlinedOval(g, cx - ox - 3, cy - oy - 2, 6, 6, SUN_GOLD, SUN_GOLD_DARK, WHITE, OUTLINE);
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
        fillOutlinedPoly(g, p, fill, outline);
    }

    private static void fillOutlinedPoly(Graphics2D g, Polygon p, Color fill, Color outline) {
        g.setColor(fill);
        g.fillPolygon(p);
        g.setColor(outline);
        g.setStroke(new BasicStroke(UNIT));
        g.drawPolygon(p);
    }

    private static void drawThickSegment(
            Graphics2D g,
            int x1,
            int y1,
            int x2,
            int y2,
            int thickness,
            Color fill,
            Color outline) {
        g.setColor(outline);
        g.setStroke(new BasicStroke((thickness + 2) * UNIT, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(x1 * UNIT, y1 * UNIT, x2 * UNIT, y2 * UNIT);

        g.setColor(fill);
        g.setStroke(new BasicStroke(thickness * UNIT, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(x1 * UNIT, y1 * UNIT, x2 * UNIT, y2 * UNIT);
    }
}