// MapMakerController menjadi penghubung antara MapBuilder, MapValidator, dan MapStorage.
// Class ini mengatur proses pembuatan, validasi, penyimpanan, pemuatan, dan reset custom map.

package nangorblast.mapmaker;

import nangorblast.model.Position;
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
    public void placeTile(Position pos, char symbol) {
        builder.setCell(pos, symbol); // Meneruskan perubahan simbol kepada MapBuilder.
    }

    // Membuat GameMap berdasarkan susunan simbol yang sudah dibuat.
    public GameMap createMap() {
        return builder.build(); // Meminta MapBuilder menghasilkan GameMap.
    }

    // Membuat map sekaligus memeriksa apakah map memenuhi persyaratan.
    public GameMap buildAndValidate() {
        GameMap map = createMap(); // Membuat GameMap dari builder.
        return validator.validateMap(map) ? map : null; // Mengembalikan map jika valid, atau null jika tidak valid.
    }

    // Memvalidasi dan menyimpan custom map ke file.
    public void saveCustomMap(String filePath) {
        GameMap map = buildAndValidate(); // Membuat dan memvalidasi map sebelum disimpan.

        if (map == null)
            throw new IllegalStateException("Map tidak valid; pastikan ada P, B, X dan jalur yang terhubung"); // Menolak penyimpanan jika map tidak memenuhi validasi.

        storage.saveToFile(map, filePath); // Menyerahkan proses penyimpanan kepada MapStorage.
    }

    // Membaca custom map dari file yang ditentukan.
    public GameMap loadCustomMap(String filePath) {
        return storage.loadFromFile(filePath); // Meminta MapStorage membaca file dan mengubahnya menjadi GameMap.
    }

    // Menghapus susunan map saat ini dan membuat builder kosong dengan ukuran awal yang sama.
    public void reset() {
        builder = new MapBuilder(width, height); // Mengganti builder dengan grid baru yang seluruh selnya kosong.
    }
}
