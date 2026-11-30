// FACTORY PATTERN
// Membuat Bomb berdasarkan BombType yang dipilih Player.

public class BombFactory {

    public static Bomb createBomb(
            BombType type,
            Position position,
            int blastRange,
            Player owner) {

        if (type == BombType.NORMAL) {
            return new NormalBomb(position, blastRange, owner);
        }

        if (type == BombType.PUMPED) {
            return new PumpedBomb(position, blastRange, owner);
        }

        if (type == BombType.REMOTE) {
            return new RemoteBomb(position, blastRange, owner);
        }

        return null;
    }
}