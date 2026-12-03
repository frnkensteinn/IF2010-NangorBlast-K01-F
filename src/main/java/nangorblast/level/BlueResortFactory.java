// BlueResortFactory membuat objek untuk map Blue Resort, map kelompok K01-F.

package nangorblast.level;

import nangorblast.model.Position;
import nangorblast.model.enemy.BossEnemy;
import nangorblast.model.enemy.Leviathan;

public class BlueResortFactory extends LevelFactory {

    // Constructor yang dipakai saat bermain.
    public BlueResortFactory() {
        this(new java.util.Random());
    }

    // Constructor dengan Random tertentu.
    public BlueResortFactory(java.util.Random random) {
        super(random);
    }

    // Membuat boss Blue Resort. Nanti diganti Leviathan kalau F05 sudah selesai.
    protected BossEnemy createBoss(Position pos) {
        return new Leviathan(pos);
    }

    // Mengembalikan nama map.
    public String getMapName() { return "Blue Resort"; }

    // Mengembalikan lokasi layout map Blue Resort.
    public String getMapPath() { return "config/blue_resort.txt"; }
}