// SwitchTile merupakan tile yang dapat diinjak Player untuk mengaktifkan switch.
// Ketika diaktifkan, SwitchTile memberi notifikasi kepada seluruh observer yang terdaftar,
// misalnya GateTile, agar membuka gerbang.

package nangorblast.model.map;

import nangorblast.model.Direction;
import nangorblast.model.Position;
import nangorblast.model.player.Player;

public class SwitchTile extends Tile {

    private final java.util.List<SwitchObserver> observers =
        new java.util.ArrayList<SwitchObserver>(); // Menyimpan objek yang akan menerima notifikasi ketika switch diaktifkan.

    private boolean activated; // Menandai apakah switch sudah pernah diaktifkan.

    // Constructor untuk membuat switch yang dapat diinjak dan tidak menghalangi ledakan.
    public SwitchTile(Position position) {
        super(position, true, false); // Mengatur walkable menjadi true dan blocksExplosion menjadi false.
    }

    // Mendaftarkan observer agar menerima notifikasi dari switch.
    public void attach(SwitchObserver observer) {
        if (observer != null && !observers.contains(observer))
            observers.add(observer); // Menambahkan observer jika tidak null dan belum terdaftar.
    }

    // Menghapus observer dari daftar penerima notifikasi.
    public void detach(SwitchObserver observer) {
        observers.remove(observer);
    }

    // Mengirim notifikasi kepada seluruh observer bahwa switch telah diaktifkan.
    public void notifyObservers(GameMap map) {
        for (SwitchObserver observer : new java.util.ArrayList<SwitchObserver>(observers))
            observer.onSwitchTriggered(map); // Memanggil method observer untuk menjalankan respons terhadap switch.
    }

    // Mengirim notifikasi tanpa memberikan referensi GameMap.
    public void notifyObservers() {
        notifyObservers(null); // Memanggil method notifyObservers(GameMap) dengan nilai null.
    }

    // Mengaktifkan switch ketika diinjak Player dan memberi notifikasi kepada observer.
    public void onStep(Player player, Direction dir, GameMap map) {
        if (!activated) { // Memastikan switch hanya diaktifkan sekali.
            activated = true; // Menandai switch sudah aktif.
            notifyObservers(map); // Memberi tahu seluruh observer bahwa switch telah diaktifkan.
        }
    }

    // Mengembalikan status apakah switch sudah diaktifkan.
    public boolean isActivated() { return activated; }

    // Tidak memiliki kondisi yang perlu diperbarui.
    public void update(double deltaTime) { }

    // Mengembalikan simbol berdasarkan status switch.
    public char getSymbol() {
        return activated ? 's' : 'S'; // Menggunakan s jika aktif dan S jika belum aktif.
    }
}
