// PlayerCommand merupakan interface untuk menerapkan Command Pattern.
// Setiap perintah yang dapat dilakukan Player akan memiliki implementasi execute().

package nangorblast.controller;

public interface PlayerCommand {

    // Menjalankan aksi yang direpresentasikan oleh suatu command.
    void execute();
}
