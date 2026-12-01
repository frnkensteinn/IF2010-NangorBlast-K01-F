// GateTile merupakan tile gerbang yang dapat dibuka melalui SwitchTile.
// Class ini mengimplementasikan SwitchObserver agar dapat menerima notifikasi dari switch.

package nangorblast.model.map;

import nangorblast.model.Direction;
import nangorblast.model.Position;
import nangorblast.model.player.Player;

public class GateTile extends Tile implements SwitchObserver {

    private boolean open; // Menandai apakah gerbang sedang terbuka.
    private boolean pendingClose; // Menandai apakah gerbang sedang menunggu waktu untuk ditutup kembali.
    private double closeTimer; // Menyimpan sisa waktu sebelum gerbang mencoba menutup.
    private GameMap map; // Menyimpan GameMap untuk memeriksa apakah posisi gerbang sedang ditempati.

    // Constructor untuk membuat gerbang yang awalnya tertutup.
    public GateTile(Position position) {
        super(position, false, true); // Gerbang tertutup tidak dapat dilewati dan menghalangi ledakan.
    }

    // Menyimpan referensi GameMap yang digunakan oleh gerbang.
    public void setMap(GameMap map) {
        this.map = map;
    }

    // Mengubah kondisi gerbang dari terbuka menjadi tertutup atau sebaliknya.
    public void toggle() {
        open = !open; // Membalik status gerbang.
        walkable = open; // Gerbang hanya dapat dilewati ketika terbuka.
        blocksExplosion = !open; // Gerbang hanya menghalangi ledakan ketika tertutup.
        pendingClose = false; // Membatalkan proses penutupan otomatis yang sedang menunggu.
    }

    // Membuka gerbang ketika menerima notifikasi dari SwitchTile.
    public void onSwitchTriggered(GameMap map) {
        if (map != null) this.map = map; // Memperbarui referensi map jika map diberikan.

        open = true; // Membuka gerbang.
        walkable = true; // Membuat gerbang dapat dilewati.
        blocksExplosion = false; // Membuat gerbang tidak menghalangi ledakan.
        pendingClose = true; // Mengaktifkan proses penutupan otomatis.
        closeTimer = 6.0; // Mengatur waktu tunggu sebelum gerbang mencoba menutup menjadi 6 detik.
    }

    // Menghitung waktu penutupan otomatis dan menutup gerbang jika jalurnya tidak ditempati.
    public void update(double deltaTime) {
        if (!pendingClose) return; // Tidak melakukan apa pun jika tidak ada proses penutupan yang menunggu.

        closeTimer -= Math.max(0, deltaTime); // Mengurangi waktu tunggu dan mencegah deltaTime negatif.

        if (closeTimer <= 0 && (map == null || !map.isOccupied(position))) {
            open = false; // Menutup gerbang.
            walkable = false; // Membuat gerbang tidak dapat dilewati.
            blocksExplosion = true; // Membuat gerbang kembali menghalangi ledakan.
            pendingClose = false; // Menandai proses penutupan sudah selesai.
        }
    }

    // Tidak memberikan efek khusus ketika diinjak Player.
    public void onStep(Player player, Direction dir, GameMap map) { }

    // Mengembalikan simbol berdasarkan kondisi gerbang.
    public char getSymbol() {
        return open ? 'g' : 'G'; // Menggunakan g jika terbuka dan G jika tertutup.
    }

    // Mengembalikan status apakah gerbang sedang terbuka.
    public boolean isOpen() { return open; }
}
