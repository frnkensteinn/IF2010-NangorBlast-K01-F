// EntityStore adalah wadah generic untuk objek permainan seperti Enemy, Bomb, dan Block.
// Class ini tidak mengunci data sendiri karena yang memanggilnya (Game) sudah synchronized.

package nangorblast.game;

public class EntityStore<T> {

    private final java.util.List<T> items = new java.util.ArrayList<T>(); // Menyimpan seluruh objek.

    // Menambahkan objek ke dalam daftar.
    public void add(T item) {
        if (item != null) items.add(item); // Objek null diabaikan.
    }

    // Menghapus satu objek dan mengembalikan true jika objeknya memang ada.
    public boolean remove(T item) {
        return items.remove(item);
    }

    // Mengembalikan salinan daftar, jadi daftar aslinya aman walaupun dibaca thread lain.
    public java.util.List<T> snapshot() {
        return new java.util.ArrayList<T>(items);
    }

    // Menghapus semua objek yang memenuhi kondisi, lalu mengembalikan objek yang terhapus.
    public java.util.List<T> removeMatching(java.util.function.Predicate<T> condition) {
        java.util.List<T> removed = new java.util.ArrayList<T>(); // Menampung objek yang dihapus.

        for (T item : items)
            if (condition.test(item)) removed.add(item);

        items.removeAll(removed);
        return removed;
    }

    // Mengosongkan daftar.
    public void clear() {
        items.clear();
    }

    // Memeriksa apakah daftar kosong.
    public boolean isEmpty() { return items.isEmpty(); }
}
