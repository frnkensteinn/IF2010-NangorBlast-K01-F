// IndestructibleBlock merupakan block yang tidak bisa dihancurkan bomb apa pun.

public class IndestructibleBlock extends Block {

    // Constructor untuk membuat block pada posisi tertentu.
    public IndestructibleBlock(Position position) {
        super(position);
    }

    // Selalu false karena tidak ada bomb yang mempan.
    public boolean canBeDestroyedBy(Bomb bomb) { return false; }

    // Selalu false, dipakai LevelValidator saat mencari jalur.
    public boolean isDestructible() { return false; }

    // Mengembalikan simbol pagar.
    public char getSymbol() { return '#'; }
}
