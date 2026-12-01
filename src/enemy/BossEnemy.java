package enemy;

import java.util.ArrayList;
import java.util.List;

public abstract class BossEnemy extends Enemy {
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
    protected List<int[]> warningTiles;
    protected List<int[]> activeAttackTiles;

    public BossEnemy(int x, int y, int maxHealth, int scoreValue) {
        super(x, y, maxHealth, 1.0, scoreValue);
        this.maxHealth = maxHealth;
        this.currentPhase = 1;
        this.direction = "DOWN";
        this.attackCooldown = 5.0;
        this.vulnerable = false;
        this.state = BossState.IDLE;
        this.stateTimer = 0.0;
        this.warningTiles = new ArrayList<>();
        this.activeAttackTiles = new ArrayList<>();
    }

    @Override
    public void update(double deltaTime, int playerX, int playerY, char[][] mapGrid) {
        if (!active) return;

        stateTimer += deltaTime;

        switch (state) {
            case IDLE:
                vulnerable = false;
                warningTiles.clear();
                activeAttackTiles.clear();
                chooseNextAttack(playerX, playerY, mapGrid);
                state = BossState.WARNING;
                stateTimer = 0.0;
                break;

            case WARNING:
                if (stateTimer >= 1.0) {
                    activeAttackTiles.clear();
                    activeAttackTiles.addAll(warningTiles);
                    warningTiles.clear();
                    executeAttackPattern();
                    state = BossState.ATTACKING;
                    stateTimer = 0.0;
                }
                break;

            case ATTACKING:
                if (stateTimer >= currentAttackDuration) {
                    activeAttackTiles.clear();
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

    @Override
    public void takeDamage(int damage) {
        if (!vulnerable || !active) return;
        super.takeDamage(damage);
        if (this.health <= this.maxHealth / 2 && this.currentPhase == 1) {
            enterPhaseTwo();
        }
    }

    protected void enterPhaseTwo() {
        this.currentPhase = 2;
    }

    protected abstract void chooseNextAttack(int playerX, int playerY, char[][] mapGrid);
    protected abstract boolean isVulnerableAfterCurrentAttack();
    public abstract void executeAttackPattern();

    public boolean isVulnerable() { return vulnerable; }
    public void setVulnerable(boolean status) { this.vulnerable = status; }
    public int getCurrentPhase() { return currentPhase; }
    public List<int[]> getWarningTiles() { return warningTiles; }
    public List<int[]> getActiveAttackTiles() { return activeAttackTiles; }
}