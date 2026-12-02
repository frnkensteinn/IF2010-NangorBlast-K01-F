package nangorblast.model.enemy;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import nangorblast.model.Position;
import nangorblast.model.map.GameMap;
import nangorblast.model.player.Player;

public class BossEnemy extends Enemy {
    public enum BossState {
        IDLE, WARNING, ATTACKING, COOLDOWN
    }

    protected int maxHealth;
    protected int currentPhase;
    protected String direction;
    protected String attackPattern;
    protected String lastAttackPattern;
    protected double attackCooldown;
    protected boolean vulnerable;

    protected BossState state;
    protected double stateTimer;
    protected double currentAttackDuration;
    protected List<Position> warningTiles;
    protected List<Position> activeAttackTiles;
    protected Set<Player> damagedPlayersThisAttack;

    public BossEnemy(Position position) {
        this(position, 8);
    }

    public BossEnemy(Position position, int maxHealth) {
        super(position, maxHealth);
        this.maxHealth = maxHealth;
        this.currentPhase = 1;
        this.direction = "DOWN";
        this.attackCooldown = 5.0;
        this.vulnerable = false;
        this.scoreValue = 500;
        this.state = BossState.IDLE;
        this.stateTimer = 0.0;
        this.warningTiles = new ArrayList<>();
        this.activeAttackTiles = new ArrayList<>();
        this.damagedPlayersThisAttack = new HashSet<>();
    }

    @Override
    public void update(double deltaTime, GameMap map, List<Player> players) {
        if (defeated) return;

        Position targetPos = findTargetPlayerPosition(players);
        stateTimer += deltaTime;

        switch (state) {
            case IDLE:
                vulnerable = false;
                warningTiles.clear();
                activeAttackTiles.clear();
                damagedPlayersThisAttack.clear();
                chooseNextAttack(targetPos, map);
                state = BossState.WARNING;
                stateTimer = 0.0;
                break;

            case WARNING:
                if (stateTimer >= 1.0) {
                    activeAttackTiles.clear();
                    activeAttackTiles.addAll(warningTiles);
                    warningTiles.clear();
                    executeAttackPattern(players);
                    state = BossState.ATTACKING;
                    stateTimer = 0.0;
                }
                break;

            case ATTACKING:
                executeAttackPattern(players);
                if (stateTimer >= currentAttackDuration) {
                    activeAttackTiles.clear();
                    damagedPlayersThisAttack.clear();
                    state = BossState.COOLDOWN;
                    stateTimer = 0.0;
                    vulnerable = isVulnerableAfterCurrentAttack();
                }
                break;

            case COOLDOWN:
                if (stateTimer >= 4.0) {
                    vulnerable = false;
                }
                if (stateTimer >= attackCooldown) {
                    state = BossState.IDLE;
                    stateTimer = 0.0;
                }
                break;
        }
    }

    private Position findTargetPlayerPosition(List<Player> players) {
        if (players == null || players.isEmpty() || position == null) {
            return new Position(1, 1);
        }
        Position nearest = null;
        int bestDist = Integer.MAX_VALUE;
        for (Player p : players) {
            if (p == null || p.getPosition() == null) continue;
            int dist = Math.abs(position.getX() - p.getPosition().getX())
                     + Math.abs(position.getY() - p.getPosition().getY());
            if (dist < bestDist) {
                bestDist = dist;
                nearest = p.getPosition();
            }
        }
        return nearest != null ? nearest : new Position(1, 1);
    }

    @Override
    public void takeDamage(int damage) {
        if (!vulnerable || defeated) return;
        super.takeDamage(damage);
        if (this.health <= this.maxHealth / 2 && this.currentPhase == 1) {
            enterPhaseTwo();
        }
    }

    protected void enterPhaseTwo() {
        this.currentPhase = 2;
    }

    protected void chooseNextAttack(Position targetPos, GameMap map) {
    }

    protected boolean isVulnerableAfterCurrentAttack() {
        return false;
    }

    public void executeAttackPattern() {
    }

    public void executeAttackPattern(List<Player> players) {
        executeAttackPattern();
        if (players == null || activeAttackTiles.isEmpty()) return;
        for (Player player : players) {
            if (player == null || player.getPosition() == null || damagedPlayersThisAttack.contains(player)) {
                continue;
            }
            if (activeAttackTiles.contains(player.getPosition())) {
                player.takeDamage();
                damagedPlayersThisAttack.add(player);
            }
        }
    }

    @Override
    public char getSymbol() { return 'B'; }

    public boolean isVulnerable() { return vulnerable; }
    public void setVulnerable(boolean status) { this.vulnerable = status; }
    public int getCurrentPhase() { return currentPhase; }
    public int getMaxHealth() { return maxHealth; }
    public List<Position> getWarningTiles() { return warningTiles; }
    public List<Position> getActiveAttackTiles() { return activeAttackTiles; }
}