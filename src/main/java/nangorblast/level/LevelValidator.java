// LevelValidator mengecek apakah map bisa diselesaikan (F00.3).
// Namanya bukan MapValidator karena nama itu sudah dipakai Map Maker di B03.

package nangorblast.level;

import nangorblast.model.Position;
import nangorblast.model.block.Block;
import nangorblast.model.map.GameMap;
import nangorblast.model.map.GateTile;
import nangorblast.model.map.SwitchTile;
import nangorblast.model.map.Tile;

public class LevelValidator {

    // Memeriksa titik spawn dan jalur menuju boss, exit, dan semua Enemy.
    public void validate(GameMap map) throws InvalidMapException {
        java.util.List<Position> spawns = new java.util.ArrayList<Position>(map.getPlayerSpawns()); // Semua titik spawn pada map.
        spawns.addAll(map.getEnemySpawns());
        spawns.add(map.getBossSpawn());

        for (int i = 0; i < spawns.size(); i++) {
            if (!map.isWalkable(spawns.get(i)))
                throw new InvalidMapException("Titik spawn " + text(spawns.get(i)) + " tidak bisa dilalui");

            if (spawns.lastIndexOf(spawns.get(i)) != i)
                throw new InvalidMapException("Ada dua titik spawn di " + text(spawns.get(i)));
        }

        java.util.Set<Position> reachable = explore(map, map.getPlayerSpawns().get(0)); // Tile yang bisa didatangi Player.

        requirePath(reachable, map.getBossSpawn(), "area boss");
        requirePath(reachable, map.getExitPosition(), "pintu keluar");

        for (Position enemy : map.getEnemySpawns())
            requirePath(reachable, enemy, "Enemy");
    }

    // Memeriksa keterjangkauan satu target dengan aturan block dan Switch/Gate yang sama.
    public boolean canReach(GameMap map, Position target) {
        if (map == null || target == null || map.getPlayerSpawns().isEmpty()) return false;
        return explore(map, map.getPlayerSpawns().get(0)).contains(target);
    }

    // BFS dari titik spawn Player.
    // Kondisi Gate ikut dicatat karena tile yang sama bisa punya jalur berbeda saat Gate terbuka.
    private java.util.Set<Position> explore(GameMap map, Position start) {
        boolean[][][] visited = new boolean[map.getHeight()][map.getWidth()][2]; // Indeks terakhir: 0 Gate tertutup, 1 Gate terbuka.
        java.util.Set<Position> reachable = new java.util.HashSet<Position>();
        java.util.Queue<int[]> queue = new java.util.LinkedList<int[]>(); // Isinya {x, y, kondisi Gate}.

        queue.add(new int[] {start.getX(), start.getY(), 0});
        visited[start.getY()][start.getX()][0] = true;

        int[] dx = {0, 0, -1, 1};
        int[] dy = {-1, 1, 0, 0};

        while (!queue.isEmpty()) {
            int[] now = queue.remove();
            reachable.add(new Position(now[0], now[1]));

            for (int i = 0; i < 4; i++) {
                int x = now[0] + dx[i];
                int y = now[1] + dy[i];
                Tile tile = map.getTile(new Position(x, y));

                if (tile == null || !canPass(tile, now[2] == 1)) continue;

                int gate = tile instanceof SwitchTile ? 1 - now[2] : now[2]; // Menginjak Switch membalik kondisi Gate.

                if (!visited[y][x][gate]) {
                    visited[y][x][gate] = true;
                    queue.add(new int[] {x, y, gate});
                }
            }
        }

        return reachable;
    }

    // Block yang bisa dihancurkan dianggap bisa dilewati, soalnya nanti dibom.
    private boolean canPass(Tile tile, boolean gateOpen) {
        if (tile instanceof GateTile) return gateOpen;
        if (tile instanceof Block) return ((Block) tile).isDestructible();

        return tile.isWalkable();
    }

    // Menolak map jika posisi yang diminta tidak ada di hasil BFS.
    private void requirePath(java.util.Set<Position> reachable, Position pos, String name) throws InvalidMapException {
        if (!reachable.contains(pos))
            throw new InvalidMapException("Tidak ada jalur ke " + name + " di " + text(pos));
    }

    // Mengubah posisi menjadi teks. Ditambah 1 supaya cocok dengan nomor kolom di spesifikasi.
    private String text(Position pos) {
        return "kolom " + (pos.getX() + 1) + " baris " + (pos.getY() + 1);
    }
}
