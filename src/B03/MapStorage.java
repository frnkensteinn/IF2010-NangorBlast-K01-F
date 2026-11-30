// Menyimpan dan membaca custom map dari file.
// Format file menggunakan teks berisi simbol tile.

public class MapStorage {

    private java.util.Map<String, String> files;

    public MapStorage() {
        files = new java.util.HashMap<String, String>();
    }

    public void saveToFile(GameMap map, String path) {
        if (map == null || path == null) {
            return;
        }

        StringBuilder content = new StringBuilder();

        // TODO: serialisasi seluruh tile GameMap ke dalam file.
        // Detail penyimpanan perlu disesuaikan dengan format map proyek.

        files.put(path, content.toString());
    }

    public GameMap loadFromFile(String path) {
        if (path == null || !files.containsKey(path)) {
            return null;
        }

        // TODO: baca simbol dari file dan bentuk kembali GameMap.
        return null;
    }
}