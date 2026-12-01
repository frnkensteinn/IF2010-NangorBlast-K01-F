package enemy;

import java.util.Random;

public class Leviathan extends BossEnemy {
    private boolean phaseTwoUnlocked = false;
    private final Random random = new Random();

    private static final String[] SKILLS = {
        "TAIL_SPLASH", "ANGLER_SMASH", "BUBBLE_ATTACK", "TSUNAMI"
    };

    public Leviathan(int x, int y) {
        super(x, y, 8, 500);
    }

    @Override
    protected void enterPhaseTwo() {
        super.enterPhaseTwo();
        this.phaseTwoUnlocked = true;
    }

    @Override
    protected void chooseNextAttack(int playerX, int playerY, char[][] mapGrid) {
        String chosen;
        do {
            chosen = SKILLS[random.nextInt(SKILLS.length)];
        } while (chosen.equals(lastAttackPattern));

        this.attackPattern = chosen;
        this.lastAttackPattern = chosen;
        updateFacingDirection(playerX, playerY);

        switch (chosen) {
            case "TAIL_SPLASH":
                tailSplash(mapGrid);
                break;
            case "ANGLER_SMASH":
                anglerSmash(mapGrid);
                break;
            case "BUBBLE_ATTACK":
                bubbleAttack(playerX, playerY, mapGrid);
                break;
            case "TSUNAMI":
                tsunami(playerX, playerY, mapGrid);
                break;
        }
    }

    @Override
    public void executeAttackPattern() {
    }

    @Override
    protected boolean isVulnerableAfterCurrentAttack() {
        return "TAIL_SPLASH".equals(attackPattern) || "TSUNAMI".equals(attackPattern);
    }

    public void tailSplash(char[][] mapGrid) {
        this.currentAttackDuration = (currentPhase == 2) ? 0.5 : 1.0;
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (dx == 0 && dy == 0) continue;
                addIfValidTile(x + dx, y + dy, mapGrid);
            }
        }
    }

    public void anglerSmash(char[][] mapGrid) {
        this.currentAttackDuration = 1.0;
        int range = (currentPhase == 2) ? 4 : 3;
        int dx = direction.equals("LEFT") ? -1 : (direction.equals("RIGHT") ? 1 : 0);
        int dy = direction.equals("UP") ? -1 : (direction.equals("DOWN") ? 1 : 0);

        for (int i = 1; i <= range; i++) {
            int tx = x + dx * i;
            int ty = y + dy * i;
            if (isBlocked(tx, ty, mapGrid)) break;
            warningTiles.add(new int[]{tx, ty});
        }
    }

    public void bubbleAttack(int playerX, int playerY, char[][] mapGrid) {
        this.currentAttackDuration = 0.75;
        addProjectilePath(playerX, playerY, mapGrid);
        if (currentPhase == 2) {
            int altX = Math.max(1, Math.min(12, playerX + (random.nextBoolean() ? 2 : -2)));
            int altY = Math.max(1, Math.min(8, playerY + (random.nextBoolean() ? 1 : -1)));
            addProjectilePath(altX, altY, mapGrid);
        }
    }

    public void tsunami(int playerX, int playerY, char[][] mapGrid) {
        this.currentAttackDuration = 1.5;
        boolean horizontal = random.nextBoolean();
        if (horizontal) {
            addRowTiles(playerY, mapGrid);
            if (currentPhase == 2 && playerY + 1 < 9) addRowTiles(playerY + 1, mapGrid);
        } else {
            addColTiles(playerX, mapGrid);
            if (currentPhase == 2 && playerX + 1 < 13) addColTiles(playerX + 1, mapGrid);
        }
    }

    private void updateFacingDirection(int playerX, int playerY) {
        int diffX = playerX - this.x;
        int diffY = playerY - this.y;
        if (Math.abs(diffX) >= Math.abs(diffY)) {
            this.direction = (diffX >= 0) ? "RIGHT" : "LEFT";
        } else {
            this.direction = (diffY >= 0) ? "DOWN" : "UP";
        }
    }

    private void addProjectilePath(int targetX, int targetY, char[][] mapGrid) {
        if (Math.abs(targetX - x) >= Math.abs(targetY - y)) {
            int step = (targetX >= x) ? 1 : -1;
            for (int cx = x + step; cx != targetX + step && cx > 0 && cx < 13; cx += step) {
                if (isBlocked(cx, y, mapGrid)) break;
                warningTiles.add(new int[]{cx, y});
            }
        } else {
            int step = (targetY >= y) ? 1 : -1;
            for (int cy = y + step; cy != targetY + step && cy > 0 && cy < 9; cy += step) {
                if (isBlocked(x, cy, mapGrid)) break;
                warningTiles.add(new int[]{x, cy});
            }
        }
    }

    private void addRowTiles(int row, char[][] mapGrid) {
        for (int col = 1; col <= 12; col++) {
            if (!isBlocked(col, row, mapGrid)) warningTiles.add(new int[]{col, row});
        }
    }

    private void addColTiles(int col, char[][] mapGrid) {
        for (int row = 1; row <= 8; row++) {
            if (!isBlocked(col, row, mapGrid)) warningTiles.add(new int[]{col, row});
        }
    }

    private void addIfValidTile(int tx, int ty, char[][] mapGrid) {
        if (!isBlocked(tx, ty, mapGrid)) {
            warningTiles.add(new int[]{tx, ty});
        }
    }

    private boolean isBlocked(int tx, int ty, char[][] mapGrid) {
        if (tx <= 0 || tx >= 13 || ty <= 0 || ty >= 9) return true;
        if (mapGrid == null) return false;
        char tile = mapGrid[ty][tx];
        return tile == '#' || tile == 'D' || tile == 'R' || tile == 'G';
    }
}