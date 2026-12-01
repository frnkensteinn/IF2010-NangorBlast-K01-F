package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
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
        setBackground(new Color(18, 38, 64));
        setLayout(new BorderLayout());
        renderMenu();
    }

    public void renderMenu() {
        removeAll();

        JLabel titleLabel = new JLabel("NANGOR BLAST : BLUE RESORT", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(new Color(135, 206, 250));
        titleLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(60, 10, 20, 10));
        add(titleLabel, BorderLayout.NORTH);

        JPanel buttonContainer = new JPanel(new GridBagLayout());
        buttonContainer.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        startButton = createStyledButton("Start Game");
        howToPlayButton = createStyledButton("How to Play");
        exitButton = createStyledButton("Exit");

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

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(220, 45));
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setBackground(new Color(30, 110, 180));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        return button;
    }

    private void showHowToPlayDialog() {
        String instructions =
            "Kontrol Permainan:\n" +
            "- W / A / S / D atau Panah : Bergerak\n" +
            "- SPACE / B : Pasang Bomb\n" +
            "- 1 / 2 / 3 : Pilih Tipe Bomb (Normal / Pumped / Remote)\n" +
            "- Q : Ledakkan Remote Bomb\n" +
            "- P / ESC : Pause Game\n\n" +
            "Tujuan:\n" +
            "Kalahkan semua musuh dan Boss Leviathan, lalu capai pintu keluar (X) sebelum waktu habis!";
        JOptionPane.showMessageDialog(this, instructions, "How to Play", JOptionPane.INFORMATION_MESSAGE);
    }
}