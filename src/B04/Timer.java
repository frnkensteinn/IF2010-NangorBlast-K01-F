// CONTOH SEMENTARA.
// Ganti dengan Timer.java final dari anggota bagian Game.

public class Timer {

    private double remainingTime;

    public Timer(double remainingTime) {
        this.remainingTime = remainingTime;
    }

    public void update(double deltaTime) {
        if (remainingTime > 0) {
            remainingTime -= deltaTime;
        }
    }

    public double getRemainingTime() {
        return remainingTime;
    }
}