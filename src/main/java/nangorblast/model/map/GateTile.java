// GateTile merupakan tile gerbang yang dapat dibuka melalui SwitchTile.
// Class ini mengimplementasikan SwitchObserver agar dapat menerima notifikasi dari switch.

package nangorblast.model.map;

import nangorblast.model.Direction;
import nangorblast.model.Position;
import nangorblast.model.player.Player;

public class GateTile extends Tile implements SwitchObserver {

    private boolean open; // Menandai apakah gerbang sedang terbuka.
    private boolean pendingClose; // Menandai apakah gerbang sedang menunggu waktu untuk ditutup kembali.
    private GameMap map; // Menyimpan GameMap untuk memeriksa apakah posisi gerbang sedang ditempati.

    // Constructor untuk membuat gerbang yang awalnya tertutup.
    public GateTile(Position position) {
        super(position, false, true); // Gerbang tertutup tidak dapat dilewati dan menghalangi ledakan.
    }

    // Menyimpan referensi GameMap yang digunakan oleh gerbang.
    public void setMap(GameMap map) {
        this.map = map;
    }

    // Mengubah kondisi gerbang. Jika sedang ditempati, penutupan ditunda sampai kosong.
    public void toggle() {
        if (open) {
            if (pendingClose) {
                pendingClose = false; // Aktivasi switch berikutnya membatalkan penutupan yang tertunda.
                return;
            }
            if (isOccupied(map)) {
                pendingClose = true;
                return;
            }
            close();
        } else {
            open = true;
            walkable = true;
            blocksExplosion = false;
            pendingClose = false;
        }
    }

    // Switch membalik kondisi Gate, bukan memulai timer penutupan otomatis.
    public void onSwitchTriggered(GameMap map) {
        if (map != null) this.map = map;
        toggle();
    }

    // Gate yang diminta menutup akan menunggu sampai tile tidak ditempati.
    public void update(double deltaTime) {
        if (pendingClose && !isOccupied(map)) close();
    }

    // Menutup gate dan mengembalikan sifat tile menjadi tidak dapat dilewati.
    private void close() {
        open = false;
        walkable = false;
        blocksExplosion = true;
        pendingClose = false;
    }

    // Memeriksa apakah posisi Gate sedang ditempati Player, Enemy, atau Bomb.
    public boolean isOccupied(GameMap gameMap) {
        return gameMap != null && gameMap.isOccupied(position);
    }

    // Tidak memberikan efek khusus ketika diinjak Player.
    // Tidak melakukan apa pun karena gate hanya berubah melalui SwitchTile.
    public void onStep(Player player, Direction dir, GameMap map) { }

    // Mengembalikan simbol berdasarkan kondisi gerbang.
    public char getSymbol() {
        return open ? 'g' : 'G'; // Menggunakan g jika terbuka dan G jika tertutup.
    }

    // Mengembalikan status apakah gerbang sedang terbuka.
    // Mengembalikan apakah gate sedang terbuka atau masih tertutup.
    public boolean isOpen() { return open; }
}
