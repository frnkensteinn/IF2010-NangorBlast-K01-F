// TerminalInput merupakan adapter Lanterna yang mengubah input keyboard menjadi perintah untuk InputHandler.

package nangorblast.controller;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import java.io.IOException;

public class TerminalInput {

    private final Screen screen; // Menyimpan Screen Lanterna yang digunakan untuk membaca input keyboard.

    // Constructor untuk menghubungkan TerminalInput dengan Screen.
    public TerminalInput(Screen screen) {
        this.screen = screen; // Menyimpan Screen yang menjadi sumber input.
    }

    // Membaca input tanpa menunggu tombol ditekan agar proses update dan timer game tetap berjalan.
    public boolean pollAndDispatch(InputHandler handler) throws IOException {
        KeyStroke key = screen.pollInput(); // Mengambil input keyboard yang tersedia tanpa blocking.

        if (key == null) return true; // Tetap melanjutkan permainan jika belum ada tombol yang ditekan.
        if (key.getKeyType() == KeyType.Escape) return false; // Mengembalikan false untuk memberi tanda bahwa permainan perlu dihentikan.

        String value = convertKey(key); // Mengubah input Lanterna menjadi representasi tombol berbentuk String.
        if (value != null) handler.handleInput(value); // Mengirim tombol ke InputHandler jika tombol dikenali.

        return true; // Mengembalikan true untuk menandakan proses input dapat dilanjutkan.
    }

    // Mengubah KeyStroke Lanterna menjadi String yang dapat diproses InputHandler.
    private String convertKey(KeyStroke key) {
        KeyType type = key.getKeyType(); // Mengambil jenis input keyboard.

        if (type == KeyType.Character)
            return String.valueOf(key.getCharacter()).toLowerCase(); // Mengubah tombol karakter menjadi huruf kecil.

        if (type == KeyType.ArrowUp) return "UP"; // Mengubah tombol panah atas menjadi UP.
        if (type == KeyType.ArrowDown) return "DOWN"; // Mengubah tombol panah bawah menjadi DOWN.
        if (type == KeyType.ArrowLeft) return "LEFT"; // Mengubah tombol panah kiri menjadi LEFT.
        if (type == KeyType.ArrowRight) return "RIGHT"; // Mengubah tombol panah kanan menjadi RIGHT.
        if (type == KeyType.Enter) return "ENTER"; // Mengubah tombol Enter menjadi ENTER.
        if (type == KeyType.Backspace) return "BACKSPACE"; // Mengubah tombol Backspace menjadi BACKSPACE.

        return null; // Mengembalikan null jika jenis tombol tidak ditangani.
    }
}
