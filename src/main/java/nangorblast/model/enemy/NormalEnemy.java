package nangorblast.model.enemy;

import java.util.ArrayList;
import java.util.List;
import nangorblast.model.Position;
import nangorblast.model.map.GameMap;
import nangorblast.model.player.Player;

public class NormalEnemy extends Enemy {
    public enum EnemyBehavior {
        PATROL, CHASE
    }

    private EnemyBehavior behavior;
    private List<Position> patrolPath;
    private int currentPathIndex;
    private int detectionRange = 3;
    private double moveTimer = 0.0;

    public NormalEnemy(Position position) {
        super(position, 1);
        this.behavior = EnemyBehavior.PATROL;
        this.patrolPath = new ArrayList<>();
        if (position != null) {
            int x = position.getX();
            int y = position.getY();
            this.patrolPath.add(new Position(x, y));
            this.patrolPath.add(new Position(x + 2, y));
            this.patrolPath.add(new Position(x + 2, y + 2));
            this.patrolPath.add(new Position(x, y + 2));
        }
        this.currentPathIndex = 0;
        this.scoreValue = 100;
    }

    public NormalEnemy(Position position, EnemyBehavior behavior, List<Position> patrolPath) {
        super(position, 1);
        this.behavior = behavior;
        this.patrolPath = patrolPath != null ? patrolPath : new ArrayList<>();
        this.currentPathIndex = 0;
        this.scoreValue = 100;
    }

    @Override
    public void update(double deltaTime, GameMap map, List<Player> players) {
        if (defeated || position == null) return;

        moveTimer += deltaTime;
        double moveInterval = 1.0 / speed;
        if (moveTimer < moveInterval) return;
        moveTimer = 0.0;

        Player nearest = findNearestPlayer(players);
        if (behavior == EnemyBehavior.CHASE && nearest != null) {
            int dist = Math.abs(position.getX() - nearest.getPosition().getX())
                     + Math.abs(position.getY() - nearest.getPosition().getY());
            if (dist <= detectionRange) {
                moveTowards(nearest.getPosition(), map);
                return;
            }
        }
        patrol(map);
    }

    private Player findNearestPlayer(List<Player> players) {
        if (players == null || players.isEmpty()) return null;
        Player best = null;
        int bestDist = Integer.MAX_VALUE;
        for (Player p : players) {
            if (p == null || p.getPosition() == null) continue;
            int d = Math.abs(position.getX() - p.getPosition().getX())
                  + Math.abs(position.getY() - p.getPosition().getY());
            if (d < bestDist) {
                bestDist = d;
                best = p;
            }
        }
        return best;
    }

    private void patrol(GameMap map) {
        if (patrolPath == null || patrolPath.isEmpty()) return;
        Position target = patrolPath.get(currentPathIndex);
        if (position.equals(target)) {
            currentPathIndex = (currentPathIndex + 1) % patrolPath.size();
            target = patrolPath.get(currentPathIndex);
        }
        moveTowards(target, map);
    }

    private void moveTowards(Position target, GameMap map) {
        int cx = position.getX();
        int cy = position.getY();
        int tx = target.getX();
        int ty = target.getY();

        Position next = position;
        if (tx > cx && canMoveTo(new Position(cx + 1, cy), map)) {
            next = new Position(cx + 1, cy);
        } else if (tx < cx && canMoveTo(new Position(cx - 1, cy), map)) {
            next = new Position(cx - 1, cy);
        } else if (ty > cy && canMoveTo(new Position(cx, cy + 1), map)) {
            next = new Position(cx, cy + 1);
        } else if (ty < cy && canMoveTo(new Position(cx, cy - 1), map)) {
            next = new Position(cx, cy - 1);
        }
        this.position = next;
    }

    private boolean canMoveTo(Position pos, GameMap map) {
        if (map == null) return true;
        if (!map.isInsideMap(pos)) return false;
        char sym = map.getSymbolAt(pos);
        return sym != '#' && sym != 'D' && sym != 'R' && sym != 'G';
    }
}