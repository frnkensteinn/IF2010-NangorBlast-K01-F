package nangorblast.view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import nangorblast.game.Game;
import nangorblast.mapmaker.MapMakerController;
import nangorblast.model.Position;

public class MenuPanel extends JPanel {
    private GameWindow window;
    private JButton start1PButton;
    private JButton start2PButton;
    private JButton mapMakerButton;
    private JButton howToPlayButton;
    private JButton exitButton;

    public MenuPanel(GameWindow window) {
        this.window = window;
        setPreferredSize(new Dimension(700, 560));
        setLayout(new BorderLayout());
        renderMenu();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        GradientPaint bgGradient = new GradientPaint(
            0, 0, new Color(10, 25, 47),
            0, getHeight(), new Color(14, 74, 117)
        );
        g2d.setPaint(bgGradient);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        g2d.setColor(new Color(125, 211, 252, 25));
        g2d.fillOval(40, 60, 120, 120);
        g2d.fillOval(520, 90, 150, 150);
        g2d.fillOval(110, 380, 90, 90);
        g2d.fillOval(490, 360, 130, 130);

        g2d.setColor(new Color(56, 189, 248, 80));
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawRoundRect(95, 36, 510, 105, 24, 24);
        g2d.setColor(new Color(15, 23, 42, 140));
        g2d.fillRoundRect(95, 36, 510, 105, 24, 24);
    }

    public void renderMenu() {
        removeAll();

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(46, 20, 12, 20));

        JLabel titleLabel = new JLabel("NANGOR BLAST", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 34));
        titleLabel.setForeground(new Color(224, 242, 254));

        JLabel subtitleLabel = new JLabel("BLUE RESORT EDITION", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        subtitleLabel.setForeground(new Color(56, 189, 248));
        subtitleLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        JPanel buttonContainer = new JPanel(new GridBagLayout());
        buttonContainer.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        start1PButton = createStyledButton("1 PLAYER (SOLO)", new Color(2, 132, 199), new Color(14, 165, 233));
        start2PButton = createStyledButton("2 PLAYERS (CO-OP)", new Color(5, 150, 105), new Color(16, 185, 129));
        mapMakerButton = createStyledButton("MAP MAKER", new Color(109, 40, 217), new Color(124, 58, 237));
        howToPlayButton = createStyledButton("HOW TO PLAY", new Color(30, 64, 175), new Color(37, 99, 235));
        exitButton = createStyledButton("EXIT", new Color(153, 27, 27), new Color(220, 38, 38));

        start1PButton.addActionListener(e -> launchGame("config/blue_resort.txt", 1));
        start2PButton.addActionListener(e -> launchGame("config/blue_resort.txt", 2));
        mapMakerButton.addActionListener(e -> openMapMakerDialog());
        howToPlayButton.addActionListener(e -> showHowToPlayDialog());
        exitButton.addActionListener(e -> System.exit(0));

        gbc.gridy = 0;
        buttonContainer.add(start1PButton, gbc);
        gbc.gridy = 1;
        buttonContainer.add(start2PButton, gbc);
        gbc.gridy = 2;
        buttonContainer.add(mapMakerButton, gbc);
        gbc.gridy = 3;
        buttonContainer.add(howToPlayButton, gbc);
        gbc.gridy = 4;
        buttonContainer.add(exitButton, gbc);

        add(buttonContainer, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void launchGame(String mapPath, int playerCount) {
        try {
            Game game = Game.getInstance();
            game.initialize(mapPath, playerCount);
            game.start();
            window.getGamePanel().setPaused(false);
            window.switchPanel("GAME");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal memuat map (" + mapPath + "): " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void openMapMakerDialog() {
        int rows = 10;
        int cols = 14;
        MapMakerController maker = new MapMakerController(cols, rows);
        char[][] grid = new char[rows][cols];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                char sym = (r == 0 || r == rows - 1 || c == 0 || c == cols - 1) ? '#' : '.';
                grid[r][c] = sym;
                maker.placeTile(new Position(c, r), sym);
            }
        }
        grid[1][1] = 'P';
        maker.placeTile(new Position(1, 1), 'P');
        grid[rows - 2][cols - 2] = 'X';
        maker.placeTile(new Position(cols - 2, rows - 2), 'X');

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Map Maker (B03)", JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout(8, 8));

        String[] tileOptions = {
            ". (Floor)", "# (Wall)", "D (Destructible)", "W (Water)",
            "S (Switch)", "G (Gate)", "P (Player)", "E (Enemy)", "B (Boss)", "X (Exit)"
        };
        JComboBox<String> tileSelector = new JComboBox<>(tileOptions);

        JPanel topBar = new JPanel();
        topBar.add(new JLabel("Pilih Tile:"));
        topBar.add(tileSelector);
        dialog.add(topBar, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(rows, cols, 2, 2));
        JButton[][] cells = new JButton[rows][cols];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                final int fr = r;
                final int fc = c;
                JButton cell = new JButton(String.valueOf(grid[r][c]));
                cell.setFont(new Font("Consolas", Font.BOLD, 14));
                cell.setMargin(new Insets(2, 2, 2, 2));
                cell.setPreferredSize(new Dimension(38, 38));
                cell.addActionListener(ev -> {
                    String selected = (String) tileSelector.getSelectedItem();
                    char sym = (selected != null && !selected.isEmpty()) ? selected.charAt(0) : '.';
                    grid[fr][fc] = sym;
                    cell.setText(String.valueOf(sym));
                    maker.placeTile(new Position(fc, fr), sym);
                });
                cells[r][c] = cell;
                gridPanel.add(cell);
            }
        }
        dialog.add(gridPanel, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel();
        JButton saveAndPlayBtn = new JButton("Save & Play (1P)");
        JButton saveAndPlay2PBtn = new JButton("Save & Play (2P)");
        JButton cancelBtn = new JButton("Cancel");

        saveAndPlayBtn.addActionListener(ev -> {
            try {
                maker.buildAndValidate();
                String customPath = "config/custom_map.txt";
                maker.saveCustomMap(customPath);
                dialog.dispose();
                launchGame(customPath, 1);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Map tidak valid: " + ex.getMessage(), "Validasi Map Gagal", JOptionPane.WARNING_MESSAGE);
            }
        });

        saveAndPlay2PBtn.addActionListener(ev -> {
            try {
                maker.buildAndValidate();
                String customPath = "config/custom_map.txt";
                maker.saveCustomMap(customPath);
                dialog.dispose();
                launchGame(customPath, 2);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Map tidak valid: " + ex.getMessage(), "Validasi Map Gagal", JOptionPane.WARNING_MESSAGE);
            }
        });

        cancelBtn.addActionListener(ev -> dialog.dispose());

        bottomBar.add(saveAndPlayBtn);
        bottomBar.add(saveAndPlay2PBtn);
        bottomBar.add(cancelBtn);
        dialog.add(bottomBar, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private JButton createStyledButton(String text, Color baseColor, Color hoverColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.setColor(new Color(255, 255, 255, 70));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 18, 18);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setPreferredSize(new Dimension(260, 44));
        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setBackground(baseColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
                button.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(baseColor);
                button.repaint();
            }
        });
        return button;
    }

    private void showHowToPlayDialog() {
        String instructions =
            "Kontrol Player 1:\n" +
            "- W / A / S / D : Bergerak\n" +
            "- SPACE / B : Pasang Bomb\n" +
            "- 1 / 2 / 3 : Pilih Bomb (Normal / Pumped / Remote)\n" +
            "- E : Ledakkan Remote Bomb\n\n" +
            "Kontrol Player 2 (Co-Op):\n" +
            "- Tombol Panah : Bergerak\n" +
            "- M : Pasang Bomb  |  N : Ledakkan Remote Bomb\n" +
            "- 8 / 9 / 0 : Pilih Bomb (Normal / Pumped / Remote)\n\n" +
            "Sistem:\n" +
            "- P : Pause / Resume Game\n" +
            "- ESC : Kembali ke Menu Utama\n\n" +
            "Tujuan:\n" +
            "Kalahkan semua musuh dan Boss Leviathan, lalu capai pintu keluar (X) sebelum waktu habis!";
        JOptionPane.showMessageDialog(this, instructions, "How to Play", JOptionPane.INFORMATION_MESSAGE);
    }
}