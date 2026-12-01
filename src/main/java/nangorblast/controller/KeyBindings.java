// KeyBindings mengelola hubungan antara ID Player, jenis aksi, dan tombol keyboard.
// Setiap Player dapat memiliki pemetaan tombol untuk aksi tertentu.

package nangorblast.controller;

public class KeyBindings {

    private final java.util.Map<Integer, java.util.Map<String, String>> bindings =
        new java.util.HashMap<Integer, java.util.Map<String, String>>(); // Menyimpan pemetaan tombol berdasarkan ID Player dan jenis aksi.

    // Mengatur tombol untuk aksi MOVE pada Player tertentu.
    public void setBinding(int playerId, String key) {
        setBinding(playerId, "MOVE", key); // Menggunakan method utama dengan aksi default MOVE.
    }

    // Mengatur tombol untuk aksi tertentu pada Player tertentu.
    public void setBinding(int playerId, String action, String key) {
        if (action == null || key == null) return; // Mengabaikan pemetaan jika aksi atau tombol tidak tersedia.

        java.util.Map<String, String> playerBindings = bindings.get(playerId); // Mengambil pemetaan tombol milik Player.

        if (playerBindings == null) { // Memeriksa apakah Player belum memiliki pemetaan tombol.
            playerBindings = new java.util.HashMap<String, String>(); // Membuat map baru untuk menyimpan pemetaan aksi.
            bindings.put(playerId, playerBindings); // Mendaftarkan map tersebut berdasarkan ID Player.
        }

        playerBindings.put(action, key.toLowerCase()); // Menyimpan tombol untuk aksi dengan format huruf kecil.
    }

    // Mengambil tombol yang digunakan untuk aksi MOVE pada Player tertentu.
    public String getBinding(int playerId) {
        return getBinding(playerId, "MOVE"); // Memanggil method utama dengan aksi MOVE.
    }

    // Mengambil tombol untuk aksi tertentu milik Player.
    public String getBinding(int playerId, String action) {
        java.util.Map<String, String> playerBindings = bindings.get(playerId); // Mengambil seluruh pemetaan tombol milik Player.

        return playerBindings == null ? null : playerBindings.get(action); // Mengembalikan tombol jika pemetaan tersedia, atau null jika belum ada.
    }
}
