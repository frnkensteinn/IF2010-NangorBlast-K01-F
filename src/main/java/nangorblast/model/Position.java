// Position digunakan untuk menyimpan koordinat suatu objek pada GameMap.

package nangorblast.model;

public class Position {

    private final int x; // Menyimpan koordinat horizontal atau posisi kolom pada map.
    private final int y; // Menyimpan koordinat vertikal atau posisi baris pada map.

    // Constructor untuk membuat posisi baru berdasarkan koordinat x dan y.
    public Position(int x, int y) {
        this.x = x; // Menyimpan nilai koordinat horizontal.
        this.y = y; // Menyimpan nilai koordinat vertikal.
    }

    // Mengembalikan koordinat horizontal objek.
    public int getX() {
        return x;
    }

    // Mengembalikan koordinat vertikal objek.
    public int getY() {
        return y;
    }

    // Membandingkan posisi ini dengan objek lain berdasarkan koordinatnya.
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true; // Jika kedua referensi menunjuk objek yang sama, hasilnya true.
        if (!(obj instanceof Position)) return false; // Memastikan objek pembanding merupakan Position.

        Position other = (Position) obj; // Mengubah objek pembanding menjadi tipe Position.
        return x == other.x && y == other.y; // Mengembalikan true jika kedua koordinat sama.
    }

    // Menghasilkan nilai hash berdasarkan koordinat agar konsisten dengan equals().
    @Override
    public int hashCode() {
        return 31 * x + y; // Menggabungkan koordinat x dan y menjadi nilai hash.
    }

    // agar posisi terbaca seperti format koordinat
    @Override 
    public String toString(){
        return "(" + getX() + ", " + getY() + ")";
    }
}
