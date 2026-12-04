package nangorblast.model.enemy;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import nangorblast.game.Game;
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
        this.patrolPath = new ArrayList<>();
        this.currentPathIndex = 0;
        this.scoreValue = 100;
        configureBlueResortPreset(position);
    }

    public NormalEnemy(Position position, EnemyBehavior behavior, List<Position> patrolPath) {
        super(position, 1);
        this.behavior = behavior;
        this.patrolPath = patrolPath != null ? patrolPath : new ArrayList<>();
        this.currentPathIndex = 0;
        this.scoreValue = 100;
    }

    private void configureBlueResortPreset(Position pos) {
        if (pos == null) {
            this.behavior = EnemyBehavior.PATROL;
            return;
        }
        int x = pos.getX();
        int y = pos.getY();

        if (x == 11 && y == 2) {
            this.behavior = EnemyBehavior.PATROL;
            patrolPath.add(new Position(11, 2));
            patrolPath.add(new Position(11, 4));
            patrolPath.add(new Position(12, 4));
            patrolPath.add(new Position(12, 2));
        } else if (x == 2 && y == 5) {
            this.behavior = EnemyBehavior.PATROL;
            patrolPath.add(new Position(2, 5));
            patrolPath.add(new Position(3, 5));
            patrolPath.add(new Position(3, 7));
            patrolPath.add(new Position(1, 7));
            patrolPath.add(new Position(1, 5));
        } else if (x == 1 && y == 8) {
            this.behavior = EnemyBehavior.PATROL;
            patrolPath.add(new Position(1, 8));
            patrolPath.add(new Position(5, 8));
        } else if (x == 6 && y == 7) {
            this.behavior = EnemyBehavior.CHASE;
            patrolPath.add(new Position(6, 7));
            patrolPath.add(new Position(5, 7));
            patrolPath.add(new Position(5, 5));
            patrolPath.add(new Position(7, 5));
            patrolPath.add(new Position(7, 7));
        } else if (x == 12 && y == 8) {
            this.behavior = EnemyBehavior.CHASE;
            patrolPath.add(new Position(12, 8));
            patrolPath.add(new Position(9, 8));
            patrolPath.add(new Position(9, 7));
            patrolPath.add(new Position(12, 7));
        } else {
            // posisi dari Map Maker: jalur dibuat saat update pertama karena butuh map
            this.behavior = (x + y) % 2 == 0 ? EnemyBehavior.CHASE : EnemyBehavior.PATROL;
        }
    }

    // bolak-balik di garis lurus terpanjang (horizontal atau vertikal) dari posisi spawn
    private void buildAutoPatrolPath(GameMap map) {
        Position[] horizontal = farthestEnds(map, 1, 0);
        Position[] vertical = farthestEnds(map, 0, 1);
        Position[] ends = span(horizontal) >= span(vertical) ? horizontal : vertical;

        patrolPath.add(ends[0]);
        if (!ends[1].equals(ends[0])) patrolPath.add(ends[1]);
    }

    private Position[] farthestEnds(GameMap map, int dx, int dy) {
        Position start = position;
        while (canMoveTo(new Position(start.getX() - dx, start.getY() - dy), map))
            start = new Position(start.getX() - dx, start.getY() - dy);

        Position end = position;
        while (canMoveTo(new Position(end.getX() + dx, end.getY() + dy), map))
            end = new Position(end.getX() + dx, end.getY() + dy);

        return new Position[] { start, end };
    }

    private int span(Position[] ends) {
        return Math.abs(ends[0].getX() - ends[1].getX()) + Math.abs(ends[0].getY() - ends[1].getY());
    }

    @Override
    public void update(double deltaTime, GameMap map, List<Player> players) {
        if (defeated || position == null) return;
        if (patrolPath.isEmpty() && map != null) buildAutoPatrolPath(map);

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
        // terhalang enemy lain: putar balik ke titik berikutnya supaya tidak saling tunggu
        if (!moveTowards(target, map)) {
            currentPathIndex = (currentPathIndex + 1) % patrolPath.size();
        }
    }

    // true kalau enemy berhasil maju satu tile
    private boolean moveTowards(Position target, GameMap map) {
        if (target == null || position.equals(target)) return false;

        Queue<Position> queue = new ArrayDeque<>();
        Map<Position, Position> parent = new HashMap<>();
        queue.add(position);
        parent.put(position, null);

        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        Position found = null;

        while (!queue.isEmpty()) {
            Position curr = queue.poll();
            if (curr.equals(target)) {
                found = curr;
                break;
            }
            for (int[] d : dirs) {
                Position next = new Position(curr.getX() + d[0], curr.getY() + d[1]);
                if (!parent.containsKey(next) && (next.equals(target) || canMoveTo(next, map))) {
                    parent.put(next, curr);
                    queue.add(next);
                }
            }
        }

        if (found != null) {
            Position step = found;
            while (parent.get(step) != null && !parent.get(step).equals(position)) {
                step = parent.get(step);
            }
            // tidak boleh masuk ke tile enemy lain atau boss
            if (canMoveTo(step, map) && !Game.getInstance().isEnemyAt(step)) {
                this.position = step;
                return true;
            }
        }
        return false;
    }

    private boolean canMoveTo(Position pos, GameMap map) {
        try {
            if (Game.getInstance().hasBombAt(pos)) return false;
        } catch (Exception ignored) {
        }
        if (map == null) return true;
        if (!map.isInsideMap(pos)) return false;
        char sym = map.getSymbolAt(pos);
        return sym != '#' && sym != 'D' && sym != 'R' && sym != 'G';
    }
}