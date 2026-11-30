// SelectBombCommand merupakan implementasi PlayerCommand untuk memilih jenis bom yang digunakan Player.

public class SelectBombCommand implements PlayerCommand {

    private final Player player; // Menyimpan Player yang akan memilih jenis bom.
    private final BombType type; // Menyimpan jenis bom yang akan dipilih.

    // Constructor untuk menentukan Player dan jenis bom yang ingin dipilih.
    public SelectBombCommand(Player player, BombType type) {
        this.player = player; // Menyimpan Player yang melakukan pemilihan.
        this.type = type; // Menyimpan jenis bom yang dipilih.
    }

    // Memerintahkan Player untuk mengganti jenis bom yang sedang dipilih.
    public void execute() {
        player.selectBombType(type);
    }
}