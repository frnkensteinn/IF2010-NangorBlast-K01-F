public class PumpedBomb extends Bomb {

    public PumpedBomb(Position position, int blastRange, Player owner) {
        super(position, blastRange, owner);
    }

    public void update(double deltaTime) {
    }

    public void detonate() {
        // Hubungkan ke sistem Explosion milik anggota Bomb.
    }

    public boolean canDestroyReinforced() {
        return true;
    }
}