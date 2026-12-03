package nangorblast.model.enemy;

import java.util.List;
import nangorblast.model.Position;
import nangorblast.model.map.GameMap;
import nangorblast.model.player.Player;

public class Enemy {
    protected Position position;
    protected int health;
    protected double speed;
    protected int scoreValue;
    protected boolean defeated;

    public Enemy(Position position) {
        this(position, 1);
    }

    public Enemy(Position position, int health) {
        this.position = position;
        this.health = Math.max(1, health);
        this.speed = 1.0;
        this.scoreValue = 100;
        this.defeated = false;
    }

    public Position getPosition() { return position; }
    public int getHealth() { return health; }
    public boolean isDefeated() { return defeated; }
    public int getScoreValue() { return scoreValue; }

    public void takeDamage(int damage) {
        if (!defeated) {
            health -= Math.max(1, damage);
            if (health <= 0) {
                health = 0;
                defeated = true;
            }
        }
    }

    public boolean onExplosion(int bombDamage) {
        takeDamage(bombDamage);
        return defeated;
    }

    public void update(double deltaTime, GameMap map, List<Player> players) {
    }

    public char getSymbol() {
        return 'E';
    }
}