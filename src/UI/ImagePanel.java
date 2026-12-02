package UI;

import model.GameSession;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.io.File;

/**
 * Center panel that displays the current scene image.
 * Loads all game images at startup and switches between them.
 */
public class ImagePanel extends JPanel {

    private final JLabel imageLabel = new JLabel();
    private ImageIcon title;
    private ImageIcon stationary;
    private ImageIcon traveling;
    private ImageIcon asteroid;
    private ImageIcon pirate;
    private ImageIcon starSystem;

    public ImagePanel() {
        setLayout(new BorderLayout());
        setBackground(Color.BLACK);
        setBorder(BorderFactory.createLineBorder(new Color(57, 255, 20), 2));
        setPreferredSize(new Dimension(1100, 620));

        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setVerticalAlignment(SwingConstants.CENTER);
        add(imageLabel, BorderLayout.CENTER);

        title = load("images/Title.jpg");
        stationary = load("images/Stationary.jpg");
        traveling = load("images/Traveling.jpg");
        asteroid = load("images/Asteroid.jpg");
        pirate = load("images/Pirate.jpg");
        starSystem = load("images/StarSystem.jpg");

        showTitle();
    }

    //loads and scale image. return null if file not found
    private ImageIcon load(String path) {
        File file = new File(path);
        if (!file.exists()) {
            return null;
        }
        ImageIcon icon = new ImageIcon(file.getAbsolutePath());
        if (icon.getIconWidth() <= 0) {
            return null;
        }
        Image scaled = icon.getImage().getScaledInstance(1060, 580, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    //show icon or string if icon failed to load
    private void setIcon(ImageIcon icon, String fallback) {
        if (icon != null) {
            imageLabel.setIcon(icon);
            imageLabel.setText(null);
        } else {
            imageLabel.setIcon(null);
            imageLabel.setText(fallback);
            imageLabel.setForeground(new Color(57, 255, 20));
            imageLabel.setFont(new Font("Monospaced", Font.BOLD, 28));
        }
    }

    public void showTitle() {
        setIcon(title, "TRAIL TO TAU CETI");
    }

    public void showStationary() {
        setIcon(stationary, "Stationary");
    }

    public void showTraveling() {
        setIcon(traveling, "Traveling");
    }

    public void showAsteroid() {
        setIcon(asteroid, "Asteroid");
    }

    public void showPirate() {
        setIcon(pirate, "Pirate");
    }

    public void showStarSystem() {
        setIcon(starSystem, "Star System");
    }
}