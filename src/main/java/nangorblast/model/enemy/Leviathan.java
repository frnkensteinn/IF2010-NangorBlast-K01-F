package nangorblast.model.enemy;

import java.util.Random;
import nangorblast.model.Position;
import nangorblast.model.map.GameMap;

public class Leviathan extends BossEnemy {
    private boolean phaseTwoUnlocked = false;
    private final Random random = new Random();

    private static final String[] SKILLS = {
        "TAIL_SPLASH", "ANGLER_SMASH", "BUBBLE_ATTACK", "TSUNAMI"
    };

    public Leviathan(Position position) {
        super(position, 8);
    }

    @Override
    protected void enterPhaseTwo() {
        super.enterPhaseTwo();
        this.phaseTwoUnlocked = true;
    }

    @Override
    protected void chooseNextAttack(Position targetPos, GameMap map) {
        String chosen;
        do {
            chosen = SKILLS[random.nextInt(SKILLS.length)];
        } while (chosen.equals(lastAttackPattern));

        this.attackPattern = chosen;
        this.lastAttackPattern = chosen;
        updateFacingDirection(targetPos);

        switch (chosen) {
            case "TAIL_SPLASH":
                tailSplash(map);
                break;
            case "ANGLER_SMASH":
                anglerSmash(map);
                break;
            case "BUBBLE_ATTACK":
                bubbleAttack(targetPos, map);
                break;
            case "TSUNAMI":
                tsunami(targetPos, map);
                break;
        }
    }

    @Override
    protected boolean isVulnerableAfterCurrentAttack() {
        return "TAIL_SPLASH".equals(attackPattern) || "TSUNAMI".equals(attackPattern);
    }

    public void tailSplash(GameMap map) {
        this.currentAttackDuration = (currentPhase == 2) ? 0.5 : 1.0;
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (dx == 0 && dy == 0) continue;
                addIfValidTile(new Position(position.getX() + dx, position.getY() + dy), map);
            }
        }
    }

    public void anglerSmash(GameMap map) {
        this.currentAttackDuration = 1.0;
        int range = (currentPhase == 2) ? 4 : 3;
        int dx = direction.equals("LEFT") ? -1 : (direction.equals("RIGHT") ? 1 : 0);
        int dy = direction.equals("UP") ? -1 : (direction.equals("DOWN") ? 1 : 0);

        for (int i = 1; i <= range; i++) {
            Position p = new Position(position.getX() + dx * i, position.getY() + dy * i);
            if (isBlocked(p, map)) break;
            warningTiles.add(p);
        }
    }

    public void bubbleAttack(Position targetPos, GameMap map) {
        this.currentAttackDuration = 0.75;
        int maxW = (map != null) ? map.getWidth() : 14;
        int maxH = (map != null) ? map.getHeight() : 10;

        addProjectilePath(targetPos, map);
        if (currentPhase == 2) {
            int altX = Math.max(1, Math.min(maxW - 2, targetPos.getX() + (random.nextBoolean() ? 2 : -2)));
            int altY = Math.max(1, Math.min(maxH - 2, targetPos.getY() + (random.nextBoolean() ? 1 : -1)));
            addProjectilePath(new Position(altX, altY), map);
        }
    }

    public void tsunami(Position targetPos, GameMap map) {
        this.currentAttackDuration = 1.5;
        int maxW = (map != null) ? map.getWidth() : 14;
        int maxH = (map != null) ? map.getHeight() : 10;

        boolean horizontal = random.nextBoolean();
        if (horizontal) {
            addRowTiles(targetPos.getY(), map);
            if (currentPhase == 2 && targetPos.getY() + 1 < maxH - 1) {
                addRowTiles(targetPos.getY() + 1, map);
            }
        } else {
            addColTiles(targetPos.getX(), map);
            if (currentPhase == 2 && targetPos.getX() + 1 < maxW - 1) {
                addColTiles(targetPos.getX() + 1, map);
            }
        }
    }

    private void updateFacingDirection(Position targetPos) {
        int diffX = targetPos.getX() - position.getX();
        int diffY = targetPos.getY() - position.getY();
        if (Math.abs(diffX) >= Math.abs(diffY)) {
            this.direction = (diffX >= 0) ? "RIGHT" : "LEFT";
        } else {
            this.direction = (diffY >= 0) ? "DOWN" : "UP";
        }
    }

    private void addProjectilePath(Position targetPos, GameMap map) {
        int maxW = (map != null) ? map.getWidth() : 14;
        int maxH = (map != null) ? map.getHeight() : 10;
        int x = position.getX();
        int y = position.getY();

        if (Math.abs(targetPos.getX() - x) >= Math.abs(targetPos.getY() - y)) {
            int step = (targetPos.getX() >= x) ? 1 : -1;
            for (int cx = x + step; cx != targetPos.getX() + step && cx > 0 && cx < maxW - 1; cx += step) {
                Position p = new Position(cx, y);
                if (isBlocked(p, map)) break;
                warningTiles.add(p);
            }
        } else {
            int step = (targetPos.getY() >= y) ? 1 : -1;
            for (int cy = y + step; cy != targetPos.getY() + step && cy > 0 && cy < maxH - 1; cy += step) {
                Position p = new Position(x, cy);
                if (isBlocked(p, map)) break;
                warningTiles.add(p);
            }
        }
    }

    private void addRowTiles(int row, GameMap map) {
        int maxW = (map != null) ? map.getWidth() : 14;
        for (int col = 1; col < maxW - 1; col++) {
            Position p = new Position(col, row);
            if (!isBlocked(p, map)) warningTiles.add(p);
        }
    }

    private void addColTiles(int col, GameMap map) {
        int maxH = (map != null) ? map.getHeight() : 10;
        for (int row = 1; row < maxH - 1; row++) {
            Position p = new Position(col, row);
            if (!isBlocked(p, map)) warningTiles.add(p);
        }
    }

    private void addIfValidTile(Position p, GameMap map) {
        if (!isBlocked(p, map)) {
            warningTiles.add(p);
        }
    }

    private boolean isBlocked(Position p, GameMap map) {
        if (map != null) {
            if (!map.isInsideMap(p)) return true;
            char sym = map.getSymbolAt(p);
            return sym == '#' || sym == 'D' || sym == 'R' || sym == 'G';
        }
        return p.getX() <= 0 || p.getX() >= 13 || p.getY() <= 0 || p.getY() >= 9;
    }
}