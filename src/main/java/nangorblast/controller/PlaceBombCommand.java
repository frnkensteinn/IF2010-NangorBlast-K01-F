// PlaceBombCommand merupakan implementasi PlayerCommand untuk memerintahkan Player memasang bom.

package nangorblast.controller;

import nangorblast.model.player.Player;

public class PlaceBombCommand implements PlayerCommand {

    private final Player player; // Menyimpan Player yang akan memasang bom.

    // Constructor untuk menentukan Player yang menjalankan perintah.
    public PlaceBombCommand(Player player) {
        this.player = player; // Menyimpan referensi Player.
    }

    // Menjalankan aksi pemasangan bom oleh Player.
    public void execute() {
        player.placeBomb();
    }
}
