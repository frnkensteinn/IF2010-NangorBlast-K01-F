// CONTOH SEMENTARA.
// Ganti dengan Game.java final dari anggota bagian Game.

public class Game {

    private static Game instance;

    public static Game getInstance() {
        if (instance == null) {
            instance = new Game();
        }
        return instance;
    }

    public void addBomb(Bomb bomb) {
        // Menambahkan Bomb ke dalam permainan.
    }

    public void detonateRemoteBombs(Player player) {
        // Memerintahkan seluruh RemoteBomb milik Player meledak.
    }
}