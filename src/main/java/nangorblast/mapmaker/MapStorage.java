// MapStorage bertugas menyimpan GameMap ke file teks dan membaca file teks menjadi GameMap.
// Setiap baris file merepresentasikan satu baris map, sedangkan setiap karakter mewakili satu tile.

package nangorblast.mapmaker;

import nangorblast.model.Position;
import nangorblast.model.map.GameMap;

public class MapStorage {

    // Mengubah GameMap menjadi kumpulan baris teks lalu menyimpannya ke file.
    public void saveToFile(GameMap map, String path) {
        if (map == null || path == null || path.trim().isEmpty())
            throw new IllegalArgumentException("Map dan path wajib diisi"); // Memastikan map dan lokasi penyimpanan tersedia.

        java.util.List<String> lines = new java.util.ArrayList<String>(); // Menampung representasi teks setiap baris map.

        // Mengubah setiap baris tile menjadi satu String.
        for (int y = 0; y < map.getHeight(); y++) {
            StringBuilder row = new StringBuilder(); // Menyusun simbol-simbol tile pada satu baris.

            for (int x = 0; x < map.getWidth(); x++)
                row.append(map.getSymbolAt(new Position(x, y))); // Menambahkan simbol tile pada koordinat saat ini.

            lines.add(row.toString()); // Menambahkan hasil satu baris ke daftar baris file.
        }

        try {
            java.nio.file.Path file = java.nio.file.Paths.get(path); // Membuat objek Path dari lokasi file yang diberikan.
            java.nio.file.Path parent = file.toAbsolutePath().getParent(); // Mengambil direktori induk dari lokasi file.

            if (parent != null)
                java.nio.file.Files.createDirectories(parent); // Membuat direktori induk jika belum tersedia.

            java.nio.file.Files.write(file, lines, java.nio.charset.StandardCharsets.UTF_8); // Menulis seluruh baris map ke file dengan encoding UTF-8.
        } catch (java.io.IOException e) {
            throw new java.lang.RuntimeException("Gagal menyimpan map: " + e.getMessage(), e); // Mengubah IOException menjadi RuntimeException agar kegagalan penyimpanan dapat diteruskan.
        }
    }

    // Membaca file teks dan mengubah isinya menjadi objek GameMap.
    public GameMap loadFromFile(String path) {
        if (path == null || path.trim().isEmpty())
            throw new IllegalArgumentException("Path wajib diisi"); // Memastikan lokasi file tidak kosong.

        try {
            java.util.List<String> lines = java.nio.file.Files.readAllLines(
                java.nio.file.Paths.get(path),
                java.nio.charset.StandardCharsets.UTF_8
            ); // Membaca seluruh baris file menggunakan encoding UTF-8.

            if (lines.isEmpty())
                throw new IllegalArgumentException("File map kosong"); // Menolak file yang tidak memiliki isi.

            int width = lines.get(0).length(); // Menentukan lebar map dari jumlah karakter pada baris pertama.
            int height = lines.size(); // Menentukan tinggi map dari jumlah baris file.

            if (width == 0)
                throw new IllegalArgumentException("Lebar map tidak valid"); // Menolak map yang tidak memiliki kolom.

            MapBuilder builder = new MapBuilder(width, height); // Membuat builder dengan ukuran sesuai isi file.

            // Memasukkan setiap karakter file ke posisi yang sesuai pada builder.
            for (int y = 0; y < height; y++) {
                if (lines.get(y).length() != width)
                    throw new IllegalArgumentException("Panjang setiap baris map harus sama"); // Memastikan semua baris memiliki lebar yang konsisten.

                for (int x = 0; x < width; x++)
                    builder.setCell(new Position(x, y), lines.get(y).charAt(x)); // Menyimpan simbol pada koordinat yang sesuai.
            }

            return builder.build(); // Mengubah grid hasil pembacaan menjadi GameMap.
        } catch (java.io.IOException e) {
            throw new java.lang.RuntimeException("Gagal membaca map: " + e.getMessage(), e); // Meneruskan kegagalan pembacaan file sebagai RuntimeException.
        }
    }
}
