// F07 - GAMEMAP
// Menyimpan tile dan posisi penting pada map Blue Resort.

public class GameMap {

    private int width = 14;
    private int height = 10;
    private Tile[][] tiles;

    private java.util.List<Position> playerSpawns;
    private java.util.List<Position> enemySpawns;
    private Position bossSpawn;
    private Position exitPosition;

    public GameMap() {
        tiles = new Tile[height][width];
        playerSpawns = new java.util.ArrayList<Position>();
        enemySpawns = new java.util.ArrayList<Position>();
    }

    public Tile getTile(Position pos) {
        if (!isInsideMap(pos)) {
            return null;
        }

        return tiles[pos.getY()][pos.getX()];
    }

    public void setTile(Position pos, Tile tile) {
        if (isInsideMap(pos)) {
            tiles[pos.getY()][pos.getX()] = tile;

            // Memberikan referensi GameMap kepada GateTile.
            if (tile instanceof GateTile) {
                ((GateTile) tile).setMap(this);
            }
        }
    }

    public boolean isWalkable(Position pos) {
        Tile tile = getTile(pos);
        return tile != null && tile.isWalkable();
    }

    public void reset() {
        tiles = new Tile[height][width];
        playerSpawns.clear();
        enemySpawns.clear();
        bossSpawn = null;
        exitPosition = null;
    }

    // Helper internal untuk validasi koordinat.
    private boolean isInsideMap(Position pos) {
        return pos != null
            && pos.getX() >= 0 && pos.getX() < width
            && pos.getY() >= 0 && pos.getY() < height;
    }

    public void addPlayerSpawn(Position pos) {
        playerSpawns.add(pos);
    }

    public void addEnemySpawn(Position pos) {
        enemySpawns.add(pos);
    }

    public void setBossSpawn(Position pos) {
        bossSpawn = pos;
    }

    public void setExitPosition(Position pos) {
        exitPosition = pos;
    }

    public java.util.List<Position> getPlayerSpawns() {
        return playerSpawns;
    }

    public java.util.List<Position> getEnemySpawns() {
        return enemySpawns;
    }

    public Position getBossSpawn() {
        return bossSpawn;
    }

    public Position getExitPosition() {
        return exitPosition;
    }
    
    // Mengecek apakah posisi ditempati Player, Enemy, atau Bomb.
    // Daftar objek perlu dihubungkan dengan implementasi Game.

    public boolean isOccupied(Position pos) {
        // TODO: cek posisi seluruh Player, Enemy, dan Bomb.
        // Implementasi final menunggu integrasi dengan Game.
        return false;
    }
}