// GameEventListener merupakan interface Observer Pattern untuk kejadian di dalam permainan.

public interface GameEventListener {

    // Dipanggil satu kali untuk setiap Enemy yang dikalahkan.
    void onEnemyDefeated(Enemy enemy);
}
