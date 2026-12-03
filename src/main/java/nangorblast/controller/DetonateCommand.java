// DetonateCommand merupakan implementasi PlayerCommand untuk meledakkan RemoteBomb milik Player.

package nangorblast.controller;

import nangorblast.model.player.Player;

public class DetonateCommand implements PlayerCommand {

    private final Player player; // Menyimpan Player yang memiliki RemoteBomb.

    // Constructor untuk menentukan Player yang dapat menjalankan perintah detonasi.
    public DetonateCommand(Player player) {
        this.player = player; // Menyimpan referensi Player.
    }

    // Memerintahkan Player untuk meledakkan RemoteBomb miliknya.
    public void execute() {
        player.detonateRemote();
    }
}
