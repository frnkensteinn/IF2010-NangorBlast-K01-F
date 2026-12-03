// SwitchObserver merupakan interface Observer Pattern.
// Class yang mengimplementasikan interface ini dapat menerima notifikasi ketika SwitchTile diaktifkan.

package nangorblast.model.map;

public interface SwitchObserver {

    // Menangani notifikasi bahwa switch telah diaktifkan pada GameMap tertentu.
    void onSwitchTriggered(GameMap map);
}
