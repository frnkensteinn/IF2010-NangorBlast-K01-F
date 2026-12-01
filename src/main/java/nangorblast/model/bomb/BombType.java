// BombType merupakan enum untuk menentukan jenis bom yang dapat digunakan Player.

package nangorblast.model.bomb;

public enum BombType {
    NORMAL, // Bom biasa yang meledak secara otomatis setelah waktu tertentu.
    PUMPED, // Bom yang memiliki kemampuan menghancurkan ReinforcedBlock.
    REMOTE  // Bom yang dapat diledakkan secara manual oleh pemiliknya.
}
