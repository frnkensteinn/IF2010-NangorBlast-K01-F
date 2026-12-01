// InvalidMapException dilempar kalau file map rusak atau tidak memenuhi syarat F00.3.

package nangorblast.level;

public class InvalidMapException extends Exception {

    private static final long serialVersionUID = 1L; // Versi class untuk serialisasi Exception.

    // Constructor untuk kesalahan pada isi map.
    public InvalidMapException(String message) {
        super(message); // Pesan ini yang nanti muncul di menu.
    }

    // Constructor untuk kesalahan yang disebabkan exception lain, misalnya file tidak ada.
    public InvalidMapException(String message, Throwable cause) {
        super(message, cause); // Penyebab aslinya tetap disimpan supaya gampang dilacak.
    }
}
