// ReinforcedBlock merupakan DestructibleBlock yang hanya bisa dihancurkan PumpedBomb.

package nangorblast.model.block;

import nangorblast.model.Position;
import nangorblast.model.bomb.Bomb;

public class ReinforcedBlock extends DestructibleBlock {

    // Constructor untuk membuat block pada posisi tertentu.
    public ReinforcedBlock(Position position) {
        super(position);
    }

    // Hanya bomb dengan kemampuan khusus yang bisa menghancurkan block ini.
    @Override
    public boolean canBeDestroyedBy(Bomb bomb) { return bomb.canDestroyReinforced(); }

    // Mengembalikan R jika masih utuh dan titik jika sudah hancur.
    @Override
    public char getSymbol() { return active ? 'R' : '.'; }
}
