// PlayerState merupakan interface untuk menerapkan State Pattern.
// Interface ini mendefinisikan perilaku Player yang dapat berbeda berdasarkan kondisinya.

package nangorblast.model.player;

import nangorblast.model.Direction;
import nangorblast.model.map.GameMap;

public interface PlayerState {

    // Menangani pergerakan Player sesuai kondisi yang sedang aktif.
    void handleMove(Player player, Direction dir, GameMap map);

    // Menangani damage yang diterima Player sesuai kondisi yang sedang aktif.
    void handleDamage(Player player);

    // Memperbarui kondisi Player berdasarkan waktu yang berlalu.
    void update(Player player, double deltaTime, GameMap map);
}
