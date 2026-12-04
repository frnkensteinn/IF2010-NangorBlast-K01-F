package nangorblast.model.enemy;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import nangorblast.model.Position;
import nangorblast.model.map.GameMap;
import nangorblast.model.player.Player;

public class Leviathan extends BossEnemy {
    private boolean phaseTwoUnlocked = false;
    private final Random random = new Random();
    private final List<Position> bubbleProjectiles = new ArrayList<>();
    private final List<Position> bubbleTargets = new ArrayList<>();
    private double bubbleStepTimer = 0.0;
    // F05.3.1: seluruh jalur gelembung, ditampilkan sebagai peringatan sebelum serangan aktif
    private final List<Position> bubblePath = new ArrayList<>();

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
        bubbleProjectiles.clear();
        bubbleTargets.clear();
        bubblePath.clear();
        bubbleStepTimer = 0.0;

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
    public void update(double deltaTime, GameMap map, List<Player> players) {
        super.update(deltaTime, map, players);
        if (!defeated && state == BossState.ATTACKING && "BUBBLE_ATTACK".equals(attackPattern)) {
            bubbleStepTimer += deltaTime;
            if (bubbleStepTimer >= 0.15) {
                bubbleStepTimer = 0.0;
                advanceBubbles(map);
            }
        }
    }

    // Hanya tampilan peringatan yang memakai jalur penuh.
    // warningTiles tetap berisi langkah pertama, karena BossEnemy menyalakan isinya sebagai area serangan.
    @Override
    public List<Position> getWarningTiles() {
        if (state == BossState.WARNING && "BUBBLE_ATTACK".equals(attackPattern) && !bubblePath.isEmpty())
            return new ArrayList<>(bubblePath);
        return super.getWarningTiles();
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
        int maxW = (map != null) ? map.getWidth() : 14;
        int maxH = (map != null) ? map.getHeight() : 10;

        spawnSingleBubble(targetPos, map);
        if (currentPhase == 2) {
            int altX = Math.max(1, Math.min(maxW - 2, targetPos.getX() + (random.nextBoolean() ? 2 : -2)));
            int altY = Math.max(1, Math.min(maxH - 2, targetPos.getY() + (random.nextBoolean() ? 1 : -1)));
            spawnSingleBubble(new Position(altX, altY), map);
        }

        int dist = Math.abs(targetPos.getX() - position.getX()) + Math.abs(targetPos.getY() - position.getY());
        this.currentAttackDuration = Math.max(0.75, dist * 0.16);
    }

    private void spawnSingleBubble(Position targetPos, GameMap map) {
        Position firstStep = getNextBubbleStep(position, targetPos, map);
        if (firstStep != null) {
            warningTiles.add(firstStep);
            bubbleProjectiles.add(firstStep);
            bubbleTargets.add(targetPos);
        }
        // jalur dihitung dengan langkah yang sama seperti advanceBubbles, jadi tile yang diberi ! sama dengan yang nanti kena
        Position step = firstStep;
        for (int i = 0; step != null && i < 50; i++) {
            if (!bubblePath.contains(step)) bubblePath.add(step);
            if (step.equals(targetPos)) break;
            step = getNextBubbleStep(step, targetPos, map);
        }
    }

    private void advanceBubbles(GameMap map) {
        List<Position> nextActive = new ArrayList<>();
        for (int i = 0; i < bubbleProjectiles.size(); i++) {
            Position curr = bubbleProjectiles.get(i);
            Position target = bubbleTargets.get(i);
            if (curr == null || curr.equals(target)) {
                bubbleProjectiles.set(i, null);
                continue;
            }
            Position next = getNextBubbleStep(curr, target, map);
            if (next != null) {
                bubbleProjectiles.set(i, next);
                nextActive.add(next);
            } else {
                bubbleProjectiles.set(i, null);
            }
        }
        activeAttackTiles.clear();
        activeAttackTiles.addAll(nextActive);
    }

    private Position getNextBubbleStep(Position from, Position target, GameMap map) {
        int dx = Integer.compare(target.getX(), from.getX());
        int dy = Integer.compare(target.getY(), from.getY());

        if (Math.abs(target.getX() - from.getX()) >= Math.abs(target.getY() - from.getY()) && dx != 0) {
            Position horiz = new Position(from.getX() + dx, from.getY());
            if (!isBlocked(horiz, map)) return horiz;
            if (dy != 0) {
                Position vert = new Position(from.getX(), from.getY() + dy);
                if (!isBlocked(vert, map)) return vert;
            }
        } else if (dy != 0) {
            Position vert = new Position(from.getX(), from.getY() + dy);
            if (!isBlocked(vert, map)) return vert;
            if (dx != 0) {
                Position horiz = new Position(from.getX() + dx, from.getY());
                if (!isBlocked(horiz, map)) return horiz;
            }
        }
        return null;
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