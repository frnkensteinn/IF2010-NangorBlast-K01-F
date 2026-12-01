// IndestructibleBlock merupakan tile penghalang yang tidak dapat dilewati atau dihancurkan.

public class IndestructibleBlock extends Tile {

    // Constructor untuk membuat blok yang tidak dapat dilewati dan menghalangi ledakan.
    public IndestructibleBlock(Position position) {
        super(position, false, true); // Mengatur walkable menjadi false dan blocksExplosion menjadi true.
    }

    // Tidak memberikan efek khusus karena Player tidak dapat menginjak blok ini.
    public void onStep(Player player, Direction dir, GameMap map) { }

    // Tidak memiliki kondisi yang perlu diperbarui.
    public void update(double deltaTime) { }

    // Mengembalikan simbol pagar untuk menggambarkan blok yang tidak dapat dihancurkan.
    public char getSymbol() { return '#'; }
}