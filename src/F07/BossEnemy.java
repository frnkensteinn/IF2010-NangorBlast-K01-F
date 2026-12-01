// BossEnemy merupakan jenis Enemy khusus yang memiliki health lebih besar daripada Enemy biasa.

public class BossEnemy extends Enemy {

    // Constructor untuk membuat BossEnemy dengan health awal sebesar 5.
    public BossEnemy(Position position) {
        super(position, 5); // Menginisialisasi posisi dan health melalui constructor Enemy.
    }

    // Mengembalikan simbol B untuk membedakan BossEnemy dari Enemy biasa.
    @Override
    public char getSymbol() { return 'B'; }
}