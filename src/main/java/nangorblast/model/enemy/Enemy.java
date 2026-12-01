// Enemy merupakan class dasar untuk objek musuh dalam permainan.
// Class ini menyimpan posisi, health, dan status apakah musuh sudah dikalahkan.

package nangorblast.model.enemy;

import nangorblast.model.Position;
import nangorblast.model.map.GameMap;
import nangorblast.model.player.Player;

public class Enemy {

    protected Position position; // Menyimpan posisi Enemy pada map.
    protected int health; // Menyimpan jumlah health Enemy.
    protected boolean defeated; // Menandai apakah Enemy sudah dikalahkan.

    // Constructor default untuk membuat Enemy dengan health awal 1.
    public Enemy(Position position) {
        this(position, 1); // Memanggil constructor lain dengan health 1.
    }

    // Constructor untuk membuat Enemy dengan posisi dan jumlah health tertentu.
    public Enemy(Position position, int health) {
        this.position = position; // Menyimpan posisi awal Enemy.
        this.health = Math.max(1, health); // Memastikan health awal minimal 1.
    }

    // Mengembalikan posisi Enemy.
    public Position getPosition() { return position; }

    // Mengembalikan jumlah health Enemy.
    public int getHealth() { return health; }

    // Mengembalikan status apakah Enemy sudah dikalahkan.
    public boolean isDefeated() { return defeated; }

    // Mengurangi health Enemy berdasarkan damage yang diterima.
    public void takeDamage(int damage) {
        if (!defeated) { // Damage hanya diproses jika Enemy belum dikalahkan.
            health -= Math.max(1, damage); // Mengurangi health dengan minimal damage sebesar 1.
            if (health <= 0) defeated = true; // Menandai Enemy kalah jika health habis.
        }
    }

    // Memperbarui perilaku Enemy berdasarkan waktu, map, dan daftar Player.
    // Implementasi pergerakan atau perilaku khusus dapat ditambahkan pada subclass.
    public void update(double deltaTime, GameMap map, java.util.List<Player> players) { }

    // Mengembalikan simbol e sebagai representasi Enemy pada map.
    public char getSymbol() { return 'e'; }
}
