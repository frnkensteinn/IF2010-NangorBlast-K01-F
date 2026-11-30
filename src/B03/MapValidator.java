// Memvalidasi apakah map yang dibuat memenuhi syarat.

public class MapValidator {

    public boolean validateMap(GameMap map) {
        return map != null
            && canReachExit(map)
            && hasPathToBoss(map);
    }

    public boolean canReachExit(GameMap map) {
        if (map == null || map.getPlayerSpawns().isEmpty()
                || map.getExitPosition() == null) {
            return false;
        }

        return findPath(
            map,
            map.getPlayerSpawns().get(0),
            map.getExitPosition()
        );
    }

    public boolean hasPathToBoss(GameMap map) {
        if (map == null || map.getPlayerSpawns().isEmpty()
                || map.getBossSpawn() == null) {
            return false;
        }

        return findPath(
            map,
            map.getPlayerSpawns().get(0),
            map.getBossSpawn()
        );
    }

    private boolean findPath(GameMap map, Position start, Position target) {
        boolean[][] visited = new boolean[10][14];

        java.util.Queue<Position> queue =
            new java.util.LinkedList<Position>();

        queue.add(start);
        visited[start.getY()][start.getX()] = true;

        int[] dx = {0, 0, -1, 1};
        int[] dy = {-1, 1, 0, 0};

        while (!queue.isEmpty()) {
            Position current = queue.remove();

            if (current.equals(target)) {
                return true;
            }

            for (int i = 0; i < 4; i++) {
                int x = current.getX() + dx[i];
                int y = current.getY() + dy[i];

                Position next = new Position(x, y);

                if (x >= 0 && x < 14 && y >= 0 && y < 10
                        && !visited[y][x]
                        && map.isWalkable(next)) {

                    visited[y][x] = true;
                    queue.add(next);
                }
            }
        }

        return false;
    }
}