// PlayerMovement merupakan helper class untuk menjalankan logika pergerakan Player.
// Digunakan oleh NormalState dan InvulnerableState agar aturan pergerakannya konsisten.

package nangorblast.model.player;

import nangorblast.game.Game;
import nangorblast.model.Direction;
import nangorblast.model.Position;
import nangorblast.model.map.GameMap;
import nangorblast.model.map.Tile;

final class PlayerMovement {

    // Constructor dibuat private agar class ini tidak dapat dibuat menjadi objek.
    private PlayerMovement() { }

    // Memindahkan Player satu tile sesuai arah yang diberikan jika tujuan dapat dilewati.
    static void move(Player player, Direction dir, GameMap map) {
        if (player == null || dir == null || map == null) return; // Menghentikan proses jika parameter tidak lengkap.

        player.setDirection(dir); // Memperbarui arah hadap Player sesuai arah pergerakan.

        Position current = player.getPosition(); // Mengambil posisi Player saat ini.
        int x = current.getX(), y = current.getY(); // Menyalin koordinat saat ini untuk menghitung posisi tujuan.

        // Mengubah koordinat berdasarkan arah pergerakan.
        switch (dir) {
            case UP: y--; break;    // Bergerak satu tile ke atas.
            case DOWN: y++; break;  // Bergerak satu tile ke bawah.
            case LEFT: x--; break;  // Bergerak satu tile ke kiri.
            case RIGHT: x++; break; // Bergerak satu tile ke kanan.
            default: return;        // Menghentikan proses jika arah tidak dikenali.
        }

        Position next = new Position(x, y); // Membuat posisi tujuan berdasarkan koordinat baru.

        // Memastikan tujuan dapat dilewati dan tidak ditempati bom atau Enemy.
        if (!map.isWalkable(next) || Game.getInstance().hasBombAt(next) || Game.getInstance().isEnemyAt(next)) return;

        player.setSpeed(1.0); // Mengatur kecepatan Player menjadi 1.0.
        player.setPosition(next); // Memindahkan Player ke posisi tujuan.

        Tile tile = map.getTile(next); // Mengambil tile yang ditempati setelah Player bergerak.
        if (tile != null) tile.onStep(player, dir, map); // Menjalankan efek tile jika tile tujuan memiliki perilaku saat diinjak.
    }
}
