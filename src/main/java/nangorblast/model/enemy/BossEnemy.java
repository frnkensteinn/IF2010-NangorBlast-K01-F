package nangorblast.model.enemy;

import java.util.ArrayList;
import java.util.List;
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
    }

    @Override
    public void update(double deltaTime, GameMap map, List<Player> players) {
        if (defeated) return;

        Position targetPos = (players != null && !players.isEmpty() && players.get(0).getPosition() != null)
            ? players.get(0).getPosition()
            : new Position(1, 1);

        stateTimer += deltaTime;

        switch (state) {
            case IDLE:
                vulnerable = false;
                warningTiles.clear();
                activeAttackTiles.clear();
                chooseNextAttack(targetPos, map);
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
        return true;
    }

    public void executeAttackPattern() {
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