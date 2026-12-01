package enemy;

import java.util.List;

public class NormalEnemy extends Enemy {
    public enum EnemyBehavior {
        PATROL, CHASE
    }

    private EnemyBehavior behavior;
    private List<int[]> patrolPath;
    private int currentPathIndex;
    private int detectionRange = 3;
    private double moveTimer = 0.0;

    public NormalEnemy(int x, int y, EnemyBehavior behavior, List<int[]> patrolPath) {
        super(x, y, 1, 1.0, 100);
        this.behavior = behavior;
        this.patrolPath = patrolPath;
        this.currentPathIndex = 0;
    }

    @Override
    public void update(double deltaTime, int playerX, int playerY, char[][] mapGrid) {
        if (!active) return;

        moveTimer += deltaTime;
        double moveInterval = 1.0 / speed;
        if (moveTimer < moveInterval) return;
        moveTimer = 0.0;

        int distanceToPlayer = Math.abs(this.x - playerX) + Math.abs(this.y - playerY);

        if (behavior == EnemyBehavior.CHASE && distanceToPlayer <= detectionRange) {
            chase(playerX, playerY, mapGrid);
        } else {
            patrol(mapGrid);
        }
    }

    private void patrol(char[][] mapGrid) {
        if (patrolPath == null || patrolPath.isEmpty()) return;

        int[] target = patrolPath.get(currentPathIndex);
        if (this.x == target[0] && this.y == target[1]) {
            currentPathIndex = (currentPathIndex + 1) % patrolPath.size();
            target = patrolPath.get(currentPathIndex);
        }
        moveTowards(target[0], target[1], mapGrid);
    }

    private void chase(int playerX, int playerY, char[][] mapGrid) {
        moveTowards(playerX, playerY, mapGrid);
    }

    private void moveTowards(int targetX, int targetY, char[][] mapGrid) {
        int nextX = this.x;
        int nextY = this.y;

        if (targetX > this.x && isWalkable(this.x + 1, this.y, mapGrid)) {
            nextX++;
        } else if (targetX < this.x && isWalkable(this.x - 1, this.y, mapGrid)) {
            nextX--;
        } else if (targetY > this.y && isWalkable(this.x, this.y + 1, mapGrid)) {
            nextY++;
        } else if (targetY < this.y && isWalkable(this.x, this.y - 1, mapGrid)) {
            nextY--;
        }

        this.x = nextX;
        this.y = nextY;
    }

    private boolean isWalkable(int checkX, int checkY, char[][] mapGrid) {
        if (mapGrid == null) return true;
        if (checkY < 0 || checkY >= mapGrid.length || checkX < 0 || checkX >= mapGrid[0].length) {
            return false;
        }
        char tile = mapGrid[checkY][checkX];
        return tile != '#' && tile != 'D' && tile != 'R' && tile != 'G';
    }
}