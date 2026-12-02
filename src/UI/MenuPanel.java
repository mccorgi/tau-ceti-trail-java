package UI;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

//bottom menu bar with save, load, highscore, and exit
public class MenuPanel extends JPanel {

    public MenuPanel() {
        setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));
        setBackground(Color.BLACK);
        setBorder(BorderFactory.createLineBorder(new Color(57, 255, 20), 2));
        setPreferredSize(new Dimension(1100, 60));

        add(makeButton("Save"));
        add(makeButton("Load"));
        add(makeButton("High Scores"));
        add(makeButton("Exit"));
    }

    //style and adds function for buttons
    private JButton makeButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(Color.BLACK);
        button.setForeground(new Color(57, 255, 20));
        button.setBorder(BorderFactory.createLineBorder(new Color(57, 255, 20), 1));
        button.setFocusPainted(false);
        button.setFont(new Font("Monospaced", Font.PLAIN, 14));

        if (text.equals("Exit")) {
            button.addActionListener(e -> System.exit(0));
        } else {
            button.addActionListener(e ->
                    JOptionPane.showMessageDialog(this, text + " is not available yet.")
            );
        }
        return button;
    }
}