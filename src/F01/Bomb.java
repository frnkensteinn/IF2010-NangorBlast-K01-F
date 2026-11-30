// Bukan implementasi utama F01.
// F01 membutuhkan Bomb sebagai objek yang ditempatkan Player.
// Cocokkan atribut dan method dengan class Bomb milik anggota lain.

public abstract class Bomb {

    protected Position position;
    protected int blastRange;
    protected Player owner;

    public Bomb(Position position, int blastRange, Player owner) {
        this.position = position;
        this.blastRange = blastRange;
        this.owner = owner;
    }

    public abstract void update(double deltaTime);

    public abstract void detonate();

    public Position getPosition() {
        return position;
    }

    public Player getOwner() {
        return owner;
    }

    public boolean canDestroyReinforced() {
        return false;
    }
}