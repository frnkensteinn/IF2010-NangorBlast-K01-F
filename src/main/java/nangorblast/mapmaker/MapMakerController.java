// MapMakerController menjadi penghubung antara MapBuilder, MapValidator, dan MapStorage.
// Class ini mengatur proses pembuatan, validasi, penyimpanan, pemuatan, dan reset custom map.

package nangorblast.mapmaker;

import nangorblast.model.Position;
import nangorblast.level.InvalidMapException;
import java.io.IOException;
import nangorblast.model.map.GameMap;

public class MapMakerController {

    private MapBuilder builder; // Menyimpan builder yang digunakan untuk menyusun map.
    private final MapValidator validator = new MapValidator(); // Menyediakan objek untuk memvalidasi map.
    private final MapStorage storage = new MapStorage(); // Menyediakan objek untuk menyimpan dan membaca map.
    private final int width; // Menyimpan lebar map yang digunakan controller.
    private final int height; // Menyimpan tinggi map yang digunakan controller.

    // Constructor default untuk membuat controller dengan ukuran map 14 x 10.
    public MapMakerController() {
        this(14, 10); // Memanggil constructor utama menggunakan ukuran default.
    }

    // Constructor untuk membuat controller dengan ukuran map tertentu.
    public MapMakerController(int width, int height) {
        this.width = width; // Menyimpan lebar map.
        this.height = height; // Menyimpan tinggi map.
        builder = new MapBuilder(width, height); // Membuat builder untuk mulai menyusun map.
    }

    // Menempatkan atau mengganti simbol tile pada posisi tertentu.
    // Menempatkan simbol tile pada koordinat yang dipilih pengguna.
    public void placeTile(Position pos, char symbol) {
        builder.setCell(pos, symbol); // Meneruskan perubahan simbol kepada MapBuilder.
    }

    // Membuat GameMap berdasarkan susunan simbol yang sudah dibuat.
    // Membangun GameMap dari isi grid yang sedang diedit.
    public GameMap createMap() { return builder.build(); }

    // Nama method sesuai class diagram.
    // Menyediakan nama method buildMap sesuai class diagram.
    public GameMap buildMap() { return createMap(); }

    // Memvalidasi ukuran, jumlah spawn, posisi spawn, dan jalur map saat ini.
    public ValidationResult validateCurrentMap() {
        try {
            return validator.validateMap(builder.build(), builder);
        } catch (IllegalArgumentException e) {
            java.util.List<String> errors = new java.util.ArrayList<String>();
            errors.add(e.getMessage());
            return new ValidationResult(false, errors);
        }
    }

    // Membuat map sekaligus memeriksa apakah map memenuhi persyaratan.
    // Membangun map dan mengembalikannya hanya jika seluruh validasi berhasil.
    public GameMap buildAndValidate() {
        GameMap map = createMap(); // Membuat GameMap dari builder.
        return validator.validateMap(map, builder).isValid() ? map : null; // Mengembalikan map jika valid, atau null jika tidak valid.
    }

    // Memvalidasi dan menyimpan custom map ke file.
    // Menyimpan map ke file setelah seluruh aturan validasi terpenuhi.
    public void saveCustomMap(String filePath) throws IOException, InvalidMapException {
        GameMap map = buildAndValidate(); // Membuat dan memvalidasi map sebelum disimpan.

        if (map == null)
            throw new IllegalStateException(String.join("; ", validateCurrentMap().getErrors())); // Menolak penyimpanan jika map tidak memenuhi validasi.

        storage.saveToFile(map, filePath); // Menyerahkan proses penyimpanan kepada MapStorage.
    }

    // Membaca custom map dari file yang ditentukan.
    // Memuat map dari file dan memastikan map tersebut valid sebelum digunakan.
    public GameMap loadCustomMap(String filePath) throws IOException, InvalidMapException {
        GameMap map = storage.loadFromFile(filePath);
        ValidationResult result = validator.validateMap(map);
        if (!result.isValid()) throw new InvalidMapException(String.join("; ", result.getErrors()));
        return map;
    }

    // Mengembalikan simbol pada koordinat editor saat ini.
    public char getCell(Position pos) { return builder.getCell(pos); }

    // Mengembalikan lebar map yang sedang diedit.
    public int getWidth() { return builder.getWidth(); }

    // Mengembalikan tinggi map yang sedang diedit.
    public int getHeight() { return builder.getHeight(); }

    // Memuat map valid sebagai template yang masih dapat diedit.
    public void loadDraft(String filePath) throws IOException, InvalidMapException {
        GameMap map = storage.loadFromFile(filePath);
        MapBuilder draft = new MapBuilder(map.getWidth(), map.getHeight());
        for (int y = 0; y < map.getHeight(); y++)
            for (int x = 0; x < map.getWidth(); x++) {
                Position pos = new Position(x, y);
                draft.setCell(pos, map.getSymbolAt(pos));
            }
        builder = draft;
    }

    // Menghapus susunan map saat ini dan membuat builder kosong dengan ukuran awal yang sama.
    public void reset() {
        builder = new MapBuilder(width, height); // Mengganti builder dengan grid baru yang seluruh selnya kosong.
    }
}
