// MapLoader membaca file layout dan mengubahnya menjadi GameMap memakai MapBuilder.
// Jumlah spawn dan ukuran map dicek di sini, sedangkan jalurnya dicek LevelValidator.

package nangorblast.level;

import nangorblast.mapmaker.MapBuilder;
import nangorblast.model.Position;
import nangorblast.model.map.GameMap;
import nangorblast.model.map.TileFactory;

public class MapLoader {

    public static final int WIDTH = 14; // Jumlah kolom map sesuai spesifikasi.
    public static final int HEIGHT = 10; // Jumlah baris map sesuai spesifikasi.

    private final LevelFactory factory; // Membuat Block dan Power-Up untuk level yang dipakai.

    // Constructor untuk menentukan LevelFactory yang dipakai.
    public MapLoader(LevelFactory factory) {
        this.factory = factory;
    }

    // Membaca file map dari path dan mengembalikan GameMap yang siap divalidasi.
    public GameMap load(String path) throws InvalidMapException {
        java.util.List<String> rows = new java.util.ArrayList<String>(); // Menampung baris layout.

        try {
            java.util.List<String> lines = java.nio.file.Files.readAllLines(
                java.nio.file.Paths.get(path),
                java.nio.charset.StandardCharsets.UTF_8
            );

            for (String line : lines)
                if (!line.trim().isEmpty()) rows.add(line.trim()); // Baris kosong di akhir file dilewati.
        } catch (java.io.IOException | java.nio.file.InvalidPathException e) {
            throw new InvalidMapException("File map tidak bisa dibaca: " + path, e);
        }

        checkSize(rows);
        checkSymbols(rows);
        return buildMap(rows);
    }

    // Memastikan ukuran map 14 x 10.
    private void checkSize(java.util.List<String> rows) throws InvalidMapException {
        if (rows.size() != HEIGHT)
            throw new InvalidMapException("Map harus " + HEIGHT + " baris, ditemukan " + rows.size());

        for (int y = 0; y < HEIGHT; y++)
            if (rows.get(y).length() != WIDTH)
                throw new InvalidMapException("Baris " + (y + 1) + " harus " + WIDTH + " kolom");
    }

    // Menghitung simbol P, E, B, dan X karena GameMap sendiri hanya menyimpan yang terakhir.
    private void checkSymbols(java.util.List<String> rows) throws InvalidMapException {
        int[] expected = {1, 5, 1, 1}; // Jumlah wajib untuk P, E, B, dan X.
        String symbols = "PEBX";

        for (int i = 0; i < symbols.length(); i++) {
            int count = 0;

            for (String row : rows)
                for (char cell : row.toCharArray())
                    if (cell == symbols.charAt(i)) count++;

            if (count != expected[i])
                throw new InvalidMapException("Simbol " + symbols.charAt(i) + " harus " + expected[i] + ", ditemukan " + count);
        }
    }

    // Menyusun GameMap, lalu memasang Block dan Power-Up buatan LevelFactory.
    private GameMap buildMap(java.util.List<String> rows) throws InvalidMapException {
        TileFactory tiles = new TileFactory(); // Dipakai untuk mengecek simbol yang tidak dikenal.
        MapBuilder builder = new MapBuilder(WIDTH, HEIGHT);

        for (int y = 0; y < HEIGHT; y++)
            for (int x = 0; x < WIDTH; x++) {
                Position pos = new Position(x, y);
                char symbol = rows.get(y).charAt(x);

                if (factory.isPowerUpSymbol(symbol)) continue; // Tilenya dipasang setelah map jadi.

                if (tiles.createTile(symbol, pos) == null)
                    throw new InvalidMapException("Simbol '" + symbol + "' di baris " + (y + 1) + " tidak dikenal");

                builder.setCell(pos, symbol);
            }

        GameMap map = builder.build(); // Switch dan Gate sekaligus dihubungkan di sini.

        for (int y = 0; y < HEIGHT; y++)
            for (int x = 0; x < WIDTH; x++) {
                Position pos = new Position(x, y);
                char symbol = rows.get(y).charAt(x);

                if (factory.isBlockSymbol(symbol)) map.setTile(pos, factory.createBlock(symbol, pos));
                else if (factory.isPowerUpSymbol(symbol)) map.setTile(pos, factory.createPowerUp(symbol, pos));
            }

        return map;
    }
}
