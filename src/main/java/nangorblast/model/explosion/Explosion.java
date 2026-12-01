// Explosion mengatur area ledakan berbentuk silang dari posisi bom.
// Ledakan memengaruhi Player, Enemy, dan bom lain serta dapat menghancurkan blok tertentu.

package nangorblast.model.explosion;

import nangorblast.game.Game;
import nangorblast.model.Position;
import nangorblast.model.block.DestructibleBlock;
import nangorblast.model.block.ReinforcedBlock;
import nangorblast.model.enemy.Enemy;
import nangorblast.model.map.GameMap;
import nangorblast.model.map.Tile;
import nangorblast.model.player.Player;

public class Explosion {

    private final Position position; // Menyimpan titik pusat ledakan.
    private final int blastRange; // Menyimpan jarak maksimum ledakan ke setiap arah.
    private final boolean pumped; // Menandai apakah ledakan berasal dari PumpedBomb.

    // Constructor untuk membuat ledakan biasa.
    public Explosion(Position position, int blastRange) {
        this(position, blastRange, false); // Memanggil constructor utama dengan pumped bernilai false.
    }

    // Constructor untuk membuat ledakan dengan informasi apakah ledakan berasal dari PumpedBomb.
    public Explosion(Position position, int blastRange, boolean pumped) {
        this.position = position; // Menyimpan titik pusat ledakan.
        this.blastRange = Math.max(1, blastRange); // Memastikan jangkauan ledakan minimal satu.
        this.pumped = pumped; // Menyimpan kemampuan ledakan untuk menghancurkan ReinforcedBlock.
    }

    // Menjalankan ledakan pada titik pusat dan empat arah: atas, bawah, kiri, dan kanan.
    public void explode() {
        Game game = Game.getInstance(); // Mengambil instance Game untuk mengakses objek permainan.
        GameMap map = game.getMap(); // Mengambil map yang sedang dimainkan.

        if (map == null || position == null) return; // Menghentikan ledakan jika map atau posisi tidak tersedia.

        affect(position, game); // Memberikan efek ledakan pada tile pusat bom.

        int[] dx = {0, 0, -1, 1}; // Menentukan perubahan koordinat x untuk arah atas, bawah, kiri, dan kanan.
        int[] dy = {-1, 1, 0, 0}; // Menentukan perubahan koordinat y untuk arah atas, bawah, kiri, dan kanan.

        // Menelusuri empat arah ledakan.
        for (int d = 0; d < 4; d++) {
            // Memperluas ledakan satu tile demi satu tile hingga mencapai blastRange.
            for (int step = 1; step <= blastRange; step++) {
                Position p = new Position(
                    position.getX() + dx[d] * step,
                    position.getY() + dy[d] * step
                ); // Menghitung posisi tile yang terkena ledakan.

                Tile tile = map.getTile(p); // Mengambil tile pada posisi ledakan.
                if (tile == null) break; // Menghentikan arah ledakan jika sudah keluar dari map.

                affect(p, game); // Memberikan efek ledakan pada posisi tersebut.

                if (tile instanceof DestructibleBlock) {
                    DestructibleBlock block = (DestructibleBlock) tile; // Mengubah tile menjadi DestructibleBlock agar method destroy dapat digunakan.

                    if (!(block instanceof ReinforcedBlock) || pumped)
                        block.destroy(); // Menghancurkan blok biasa atau ReinforcedBlock jika ledakan berasal dari PumpedBomb.

                    break; // Ledakan berhenti ketika mengenai blok yang dapat dihancurkan.
                }

                if (tile.blocksExplosion()) break; // Menghentikan ledakan jika tile menghalangi perambatan ledakan.
            }
        }
    }

    // Menerapkan efek ledakan pada objek yang berada di posisi tertentu.
    private void affect(Position p, Game game) {
        game.detonateBombsAt(p); // Meledakkan bom lain yang berada pada posisi tersebut untuk memungkinkan chain reaction.

        for (Player player : game.getPlayers())
            if (player.getPosition().equals(p))
                player.takeDamage(); // Memberikan damage kepada Player yang berada di area ledakan.

        for (Enemy enemy : game.getEnemies())
            if (!enemy.isDefeated() && enemy.getPosition().equals(p))
                enemy.takeDamage(1); // Memberikan satu damage kepada Enemy yang berada di area ledakan.
    }
}
