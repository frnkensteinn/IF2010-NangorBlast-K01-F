import enemy.Enemy;
import enemy.Leviathan;
import enemy.NormalEnemy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import view.GamePanel;
import view.GameWindow;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameWindow window = new GameWindow();
            GamePanel panel = window.getGamePanel();

            List<int[]> patrolPath = Arrays.asList(
                new int[]{12, 1},
                new int[]{12, 3},
                new int[]{9, 3},
                new int[]{9, 1}
            );

            NormalEnemy patrolEnemy = new NormalEnemy(12, 1, NormalEnemy.EnemyBehavior.PATROL, patrolPath);
            NormalEnemy chaseEnemy = new NormalEnemy(8, 7, NormalEnemy.EnemyBehavior.CHASE, Arrays.asList(new int[]{8, 7}, new int[]{10, 7}));
            Leviathan leviathan = new Leviathan(6, 4);

            List<Enemy> enemies = new ArrayList<>();
            enemies.add(patrolEnemy);
            enemies.add(chaseEnemy);
            enemies.add(leviathan);
            panel.setEnemies(enemies);

            Timer gameLoop = new Timer(100, e -> {
                if (!panel.isPaused()) {
                    for (Enemy enemy : enemies) {
                        enemy.update(0.1, 1, 1, panel.getMapGrid());
                    }
                    panel.repaint();
                }
            });
            gameLoop.start();

            window.showWindow();
        });
    }
}