// GameMap menyimpan seluruh tile permainan, ukuran map, titik spawn,
// posisi Boss, posisi pintu keluar, dan hubungan antara SwitchTile dengan GateTile.

package nangorblast.model.map;

import nangorblast.game.Game;
import nangorblast.model.Position;

public class GameMap {

    public static final int WIDTH = 14;
    public static final int HEIGHT = 10;

    private int width; // Menyimpan jumlah kolom pada map.
    private int height; // Menyimpan jumlah baris pada map.
    private Tile[][] tiles; // Menyimpan objek Tile dalam susunan dua dimensi berdasarkan koordinat y dan x.

    private final java.util.List<Position> playerSpawns =
        new java.util.ArrayList<Position>(); // Menyimpan seluruh posisi spawn Player.

    private final java.util.List<Position> enemySpawns =
        new java.util.ArrayList<Position>(); // Menyimpan seluruh posisi spawn Enemy.

    private Position bossSpawn; // Menyimpan posisi kemunculan Boss.
    private Position exitPosition; // Menyimpan posisi pintu keluar.

    // Constructor default untuk membuat map berukuran 14 kolom dan 10 baris.
    public GameMap() {
        this(14, 10); // Memanggil constructor dengan ukuran default.
    }

    // Constructor untuk membuat map dengan ukuran tertentu.
    public GameMap(int width, int height) {
        if (width <= 0 || height <= 0)
            throw new IllegalArgumentException("Ukuran map harus positif"); // Menolak ukuran map yang tidak valid.

        this.width = width; // Menyimpan jumlah kolom.
        this.height = height; // Menyimpan jumlah baris.
        tiles = new Tile[height][width]; // Membuat array dua dimensi untuk menyimpan tile.

        // Mengisi seluruh posisi awal dengan WalkableTile.
        for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++)
                tiles[y][x] = new WalkableTile(new Position(x, y));
    }

    // Mengembalikan lebar map dalam jumlah kolom.
    public int getWidth() { return width; }

    // Mengembalikan tinggi map dalam jumlah baris.
    public int getHeight() { return height; }

    // Memeriksa apakah posisi berada di dalam batas map.
    public boolean isInsideMap(Position pos) {
        return pos != null
            && pos.getX() >= 0 && pos.getX() < width
            && pos.getY() >= 0 && pos.getY() < height;
    }

    // Alias nama method sesuai class diagram.
    public boolean isInBounds(Position pos) { return isInsideMap(pos); }

    // Mengambil tile pada posisi tertentu jika posisinya berada di dalam map.
    public Tile getTile(Position pos) {
        return isInsideMap(pos) ? tiles[pos.getY()][pos.getX()] : null;
    }

    // Mengganti tile pada posisi tertentu dan memperbarui hubungan switch dengan gate.
    public void setTile(Position pos, Tile tile) {
        if (isInsideMap(pos) && tile != null) {
            tiles[pos.getY()][pos.getX()] = tile; // Menempatkan tile pada koordinat yang ditentukan.

            if (tile instanceof GateTile)
                ((GateTile) tile).setMap(this); // Menghubungkan GateTile dengan GameMap.

            linkSwitchesToGates(); // Memperbarui hubungan antara seluruh switch dan gate.
        }
    }

    // Memeriksa apakah tile pada posisi tertentu dapat dilewati Player.
    public boolean isWalkable(Position pos) {
        Tile tile = getTile(pos); // Mengambil tile pada posisi yang diperiksa.
        return tile != null && tile.isWalkable(); // Posisi dapat dilewati jika tile tersedia dan bersifat walkable.
    }

    // Memeriksa apakah posisi ditempati objek permainan.
    public boolean isOccupied(Position pos) {
        return Game.getInstance().isOccupied(pos); // Menyerahkan pemeriksaan kepada Game.
    }

    // Mengatur ulang seluruh tile menjadi WalkableTile dan menghapus data spawn serta exit.
    public void reset() {
        tiles = new Tile[height][width]; // Membuat ulang array tile.

        for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++)
                tiles[y][x] = new WalkableTile(new Position(x, y)); // Mengisi ulang map dengan tile kosong.

        playerSpawns.clear(); // Menghapus seluruh posisi spawn Player.
        enemySpawns.clear(); // Menghapus seluruh posisi spawn Enemy.
        bossSpawn = null; // Menghapus posisi spawn Boss.
        exitPosition = null; // Menghapus posisi pintu keluar.
    }

    // Menambahkan posisi spawn Player jika berada di dalam map dan belum terdaftar.
    public void addPlayerSpawn(Position pos) {
        if (isInsideMap(pos) && !playerSpawns.contains(pos)) playerSpawns.add(pos);
    }

    // Menambahkan posisi spawn Enemy jika berada di dalam map dan belum terdaftar.
    public void addEnemySpawn(Position pos) {
        if (isInsideMap(pos) && !enemySpawns.contains(pos)) enemySpawns.add(pos);
    }

    // Mengatur posisi spawn Boss jika berada di dalam map.
    public void setBossSpawn(Position pos) {
        if (isInsideMap(pos)) bossSpawn = pos;
    }

    // Mengatur posisi pintu keluar jika berada di dalam map.
    public void setExitPosition(Position pos) {
        if (isInsideMap(pos)) exitPosition = pos;
    }

    // Mengembalikan salinan daftar posisi spawn Player.
    public java.util.List<Position> getPlayerSpawns() {
        return new java.util.ArrayList<Position>(playerSpawns);
    }

    // Mengembalikan salinan daftar posisi spawn Enemy.
    public java.util.List<Position> getEnemySpawns() {
        return new java.util.ArrayList<Position>(enemySpawns);
    }

    // Mengembalikan posisi spawn Boss.
    public Position getBossSpawn() { return bossSpawn; }

    // Mengembalikan posisi pintu keluar.
    public Position getExitPosition() { return exitPosition; }

    // Mengambil simbol yang mewakili suatu posisi pada map.
    public char getSymbolAt(Position pos) {
        if (!isInsideMap(pos)) return ' '; // Mengembalikan spasi jika posisi berada di luar map.

        if (playerSpawns.contains(pos)) return 'P'; // Menampilkan P pada posisi spawn Player.
        if (enemySpawns.contains(pos)) return 'E'; // Menampilkan E pada posisi spawn Enemy.
        if (bossSpawn != null && bossSpawn.equals(pos)) return 'B'; // Menampilkan B pada posisi spawn Boss.
        if (exitPosition != null && exitPosition.equals(pos)) return 'X'; // Menampilkan X pada posisi pintu keluar.

        return tiles[pos.getY()][pos.getX()].getSymbol(); // Mengambil simbol dari tile pada posisi tersebut.
    }

    // Memperbarui seluruh tile pada map berdasarkan waktu yang berlalu.
    public void update(double deltaTime) {
        for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++)
                tiles[y][x].update(deltaTime); // Memanggil update pada setiap tile.
    }

    // Menghubungkan setiap SwitchTile dengan seluruh GateTile yang ada pada map.
    public void linkSwitchesToGates() {
        java.util.List<SwitchTile> switches =
            new java.util.ArrayList<SwitchTile>(); // Menyimpan seluruh switch yang ditemukan.

        java.util.List<GateTile> gates =
            new java.util.ArrayList<GateTile>(); // Menyimpan seluruh gate yang ditemukan.

        // Menelusuri seluruh tile untuk mengumpulkan SwitchTile dan GateTile.
        for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++) {
                Tile tile = tiles[y][x]; // Mengambil tile pada koordinat saat ini.

                if (tile instanceof SwitchTile)
                    switches.add((SwitchTile) tile); // Menambahkan tile ke daftar switch.

                if (tile instanceof GateTile) {
                    ((GateTile) tile).setMap(this); // Memastikan gate memiliki referensi GameMap.
                    gates.add((GateTile) tile); // Menambahkan tile ke daftar gate.
                }
            }

        // Mendaftarkan setiap gate sebagai observer pada setiap switch.
        for (SwitchTile sw : switches)
            for (GateTile gate : gates)
                sw.attach(gate);
    }
}
