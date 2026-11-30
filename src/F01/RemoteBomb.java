public class RemoteBomb extends Bomb {

    public RemoteBomb(Position position, int blastRange, Player owner) {
        super(position, blastRange, owner);
    }

    public void update(double deltaTime) {
        // RemoteBomb menunggu perintah detonate.
    }

    public void detonate() {
        // Hubungkan ke sistem Explosion milik anggota Bomb.
    }
}