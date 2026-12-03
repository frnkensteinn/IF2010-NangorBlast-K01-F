// InputHandler menghubungkan tombol yang ditekan dengan PlayerCommand yang sesuai.

package nangorblast.controller;

public class InputHandler {

    // Menyimpan pasangan tombol dan command yang akan dijalankan ketika tombol ditekan.
    private final java.util.Map<String, PlayerCommand> commands =
        new java.util.HashMap<String, PlayerCommand>();

    // Mendaftarkan command untuk tombol tertentu.
    public void setCommand(String key, PlayerCommand command) {
        // Memastikan tombol dan command tidak null sebelum disimpan.
        if (key != null && command != null)
            commands.put(key.toLowerCase(), command); // Menyimpan tombol dalam huruf kecil agar tidak bergantung pada kapitalisasi.
    }

    // Memproses tombol yang diterima dan menjalankan command yang terdaftar.
    public void handleInput(String key) {
        if (key == null) return; // Menghentikan proses jika tidak ada tombol yang diterima.

        PlayerCommand command = commands.get(key.toLowerCase()); // Mencari command berdasarkan tombol yang ditekan.
        if (command != null) command.execute(); // Menjalankan command jika tombol tersebut sudah memiliki pemetaan.
    }
}
