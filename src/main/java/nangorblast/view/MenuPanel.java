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
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MenuPanel extends JPanel {
    private GameWindow window;
    private JButton startButton;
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
        g2d.drawRoundRect(95, 45, 510, 115, 24, 24);
        g2d.setColor(new Color(15, 23, 42, 140));
        g2d.fillRoundRect(95, 45, 510, 115, 24, 24);
    }

    public void renderMenu() {
        removeAll();

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(58, 20, 20, 20));

        JLabel titleLabel = new JLabel("NANGOR BLAST", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(new Color(224, 242, 254));

        JLabel subtitleLabel = new JLabel("BLUE RESORT EDITION", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        subtitleLabel.setForeground(new Color(56, 189, 248));
        subtitleLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        JPanel buttonContainer = new JPanel(new GridBagLayout());
        buttonContainer.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 0, 12, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        startButton = createStyledButton("START GAME", new Color(2, 132, 199), new Color(14, 165, 233));
        howToPlayButton = createStyledButton("HOW TO PLAY", new Color(30, 64, 175), new Color(37, 99, 235));
        exitButton = createStyledButton("EXIT", new Color(153, 27, 27), new Color(220, 38, 38));

        startButton.addActionListener(e -> window.switchPanel("GAME"));
        howToPlayButton.addActionListener(e -> showHowToPlayDialog());
        exitButton.addActionListener(e -> System.exit(0));

        gbc.gridy = 0;
        buttonContainer.add(startButton, gbc);
        gbc.gridy = 1;
        buttonContainer.add(howToPlayButton, gbc);
        gbc.gridy = 2;
        buttonContainer.add(exitButton, gbc);

        add(buttonContainer, BorderLayout.CENTER);
        revalidate();
        repaint();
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
        button.setPreferredSize(new Dimension(250, 50));
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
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