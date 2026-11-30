public class NormalBomb extends Bomb {

    public NormalBomb(Position position, int blastRange, Player owner) {
        super(position, blastRange, owner);
    }

    public void update(double deltaTime) {
    }

    public void detonate() {
        // Hubungkan ke sistem Explosion milik anggota Bomb.
    }
}