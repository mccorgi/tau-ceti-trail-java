package UI;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;

/**
 * Scrolling log of game events and messages.
 * New lines are appended at the bottom and the view follows them.
 */
public class LogPanel extends JPanel {

    private final JTextArea text = new JTextArea();

    public LogPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.BLACK);
        setBorder(BorderFactory.createLineBorder(new Color(57, 255, 20), 2));
        setPreferredSize(new Dimension(340, 300));

        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setBackground(Color.BLACK);
        text.setForeground(new Color(57, 255, 20));
        text.setFont(new Font("Monospaced", Font.PLAIN, 13));
        text.setMargin(new Insets(8, 8, 8, 8));

        JScrollPane scroll = new JScrollPane(text);
        scroll.setBorder(null);
        scroll.setBackground(Color.BLACK);
        scroll.getViewport().setBackground(Color.BLACK);

        add(scroll, BorderLayout.CENTER);
    }

    //adds line to log and make sure it at bottom of list
    public void append(String message) {
        if (message == null || message.isEmpty()) {
            return;
        }
        text.append(message + "\n");
        text.setCaretPosition(text.getDocument().getLength());
    }

    //clear log text
    public void clear() {
        text.setText("");
    }
}