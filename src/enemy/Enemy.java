package enemy;

public abstract class Enemy {
    protected int x;
    protected int y;
    protected int health;
    protected double speed;
    protected int scoreValue;
    protected boolean active;

    public Enemy(int x, int y, int health, double speed, int scoreValue) {
        this.x = x;
        this.y = y;
        this.health = health;
        this.speed = speed;
        this.scoreValue = scoreValue;
        this.active = true;
    }

    public abstract void update(double deltaTime, int playerX, int playerY, char[][] mapGrid);

    public void takeDamage(int damage) {
        if (!active) return;
        this.health -= damage;
        if (this.health <= 0) {
            this.health = 0;
            this.active = false;
        }
    }

    public boolean onExplosion(int bombDamage) {
        takeDamage(bombDamage);
        return !active;
    }

    public boolean isActive() {
        return active;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getHealth() { return health; }
    public int getScoreValue() { return scoreValue; }
}