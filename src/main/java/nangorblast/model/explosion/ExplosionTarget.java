package nangorblast.model.explosion;

import nangorblast.model.Position;
import nangorblast.model.bomb.Bomb;

public interface ExplosionTarget {
    Position getPosition();

    // true kalau ledakan mengubah sesuatu pada target ini
    boolean onExplosion(Bomb source);
}
