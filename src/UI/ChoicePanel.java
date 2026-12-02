package UI;

import model.GameSession;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;

//Bottom panel that shows the current message and action buttons.
//GameWindow replaces the buttons and message as the game state changes.
public class ChoicePanel extends JPanel {

    private final JTextArea message = new JTextArea(5, 50);
    private final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));

    public ChoicePanel() {
        setLayout(new BorderLayout(5, 5));
        setBackground(Color.BLACK);
        setBorder(BorderFactory.createLineBorder(new Color(57, 255, 20), 2));
        setPreferredSize(new Dimension(1100, 180));

        message.setEditable(false);
        message.setLineWrap(true);
        message.setWrapStyleWord(true);
        message.setBackground(Color.BLACK);
        message.setForeground(new Color(57, 255, 20));
        message.setFont(new Font("Monospaced", Font.PLAIN, 16));
        message.setMargin(new Insets(10, 10, 10, 10));

        buttons.setBackground(Color.BLACK);

        JScrollPane scroll = new JScrollPane(message);
        scroll.setBorder(null);
        scroll.setBackground(Color.BLACK);

        add(scroll, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    //sets the text message
    public void setMessage(String text) {
        message.setText(text == null ? "" : text);
        message.setCaretPosition(0);
    }

    //changes buttons
    public void setButtons(JButton... newButtons) {
        buttons.removeAll();
        if (newButtons != null) {
            for (JButton button : newButtons) {
                buttons.add(button);
            }
        }
        buttons.revalidate();
        buttons.repaint();
    }
}