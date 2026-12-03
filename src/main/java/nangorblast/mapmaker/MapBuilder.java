// MapBuilder menerapkan Builder Pattern untuk menyusun GameMap dari grid simbol.
// Class ini memungkinkan map dibuat secara bertahap sebelum diubah menjadi objek GameMap.

package nangorblast.mapmaker;

import nangorblast.model.Position;
import nangorblast.model.map.GameMap;
import nangorblast.model.map.Tile;
import nangorblast.model.map.TileFactory;

public class MapBuilder {

    private final char[][] grid; // Menyimpan susunan simbol tile sebelum dibuat menjadi GameMap.
    private final int width; // Menyimpan jumlah kolom map.
    private final int height; // Menyimpan jumlah baris map.

    // Constructor untuk membuat grid kosong dengan ukuran tertentu.
    public MapBuilder(int width, int height) {
        if (width <= 0 || height <= 0)
            throw new IllegalArgumentException("Ukuran map harus positif"); // Menolak ukuran map yang tidak valid.

        this.width = width; // Menyimpan jumlah kolom.
        this.height = height; // Menyimpan jumlah baris.
        grid = new char[height][width]; // Membuat array dua dimensi untuk menyimpan simbol tile.

        // Mengisi seluruh grid dengan simbol titik sebagai tile kosong.
        for (int y = 0; y < height; y++)
            java.util.Arrays.fill(grid[y], '.');
    }

    // Mengubah simbol pada posisi tertentu di dalam grid.
    public void setCell(Position pos, char symbol) {
        // Memastikan posisi tidak null dan masih berada di dalam batas grid.
        if (pos != null && pos.getX() >= 0 && pos.getX() < width
            && pos.getY() >= 0 && pos.getY() < height)
            grid[pos.getY()][pos.getX()] = symbol; // Menyimpan simbol pada koordinat yang ditentukan.
    }

    // Menghitung kemunculan simbol untuk validasi jumlah spawn sebelum GameMap dibangun.
    // Menghitung jumlah kemunculan simbol tertentu di seluruh grid.
    public int countSymbol(char symbol) {
        int count = 0;
        for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++)
                if (grid[y][x] == symbol) count++;
        return count;
    }

    // Mengembalikan lebar grid agar editor dapat menampilkan batas koordinat.
    public int getWidth() { return width; }

    // Mengembalikan tinggi grid agar editor dapat menampilkan batas koordinat.
    public int getHeight() { return height; }

    // Mengambil simbol pada posisi tertentu di dalam grid.
    // Mengembalikan simbol grid pada posisi tertentu atau spasi jika di luar batas.
    public char getCell(Position pos) {
        // Mengembalikan spasi jika posisi tidak valid atau berada di luar grid.
        if (pos == null || pos.getX() < 0 || pos.getX() >= width
            || pos.getY() < 0 || pos.getY() >= height)
            return ' ';

        return grid[pos.getY()][pos.getX()]; // Mengembalikan simbol pada koordinat tersebut.
    }

    // Mengubah grid simbol menjadi objek GameMap yang berisi objek Tile.
    public GameMap build() {
        GameMap map = new GameMap(width, height); // Membuat GameMap dengan ukuran yang sama seperti grid.
        TileFactory factory = new TileFactory(); // Membuat factory untuk menghasilkan Tile berdasarkan simbol.

        // Membaca seluruh simbol pada grid untuk membangun map.
        for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++) {
                Position pos = new Position(x, y); // Membuat posisi untuk setiap sel.
                char symbol = grid[y][x]; // Mengambil simbol pada sel saat ini.

                if (symbol == 'P') map.addPlayerSpawn(pos); // Mendaftarkan posisi spawn Player.
                else if (symbol == 'E') map.addEnemySpawn(pos); // Mendaftarkan posisi spawn Enemy.
                else if (symbol == 'B') map.setBossSpawn(pos); // Menetapkan posisi spawn Boss.
                else if (symbol == 'X') map.setExitPosition(pos); // Menetapkan posisi pintu keluar.

                Tile tile;
                try {
                    tile = factory.createTile(symbol, pos); // Membuat objek Tile sesuai simbol.
                } catch (nangorblast.level.InvalidMapException e) {
                    throw new IllegalArgumentException(e.getMessage(), e); // MapBuilder mempertahankan API tanpa checked exception.
                }
                map.setTile(pos, tile); // Memasang tile yang berhasil dibuat ke GameMap.
            }

        map.linkSwitchesToGates(); // Menghubungkan SwitchTile dengan GateTile setelah semua tile dibuat.
        return map; // Mengembalikan GameMap yang sudah selesai dibangun.
    }
}
