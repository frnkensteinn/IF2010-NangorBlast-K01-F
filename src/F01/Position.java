// Position untuk menyimpan koordinat x dan y pada map.

public class Position {

    private int x;
    private int y;

    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public boolean equals(Position other) {
        return other != null
            && x == other.x
            && y == other.y;
    }
}