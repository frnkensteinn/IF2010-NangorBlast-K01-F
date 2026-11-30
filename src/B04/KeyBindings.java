// Mengatur tombol yang digunakan oleh masing-masing Player.
// Nama tombol dapat diubah tanpa mengubah logika Player.

public class KeyBindings {

    private java.util.Map<Integer, String> bindings;

    public KeyBindings() {
        bindings = new java.util.HashMap<Integer, String>();
    }

    public void setBinding(int playerId, String key) {
        bindings.put(playerId, key);
    }

    public String getBinding(int playerId) {
        return bindings.get(playerId);
    }
}