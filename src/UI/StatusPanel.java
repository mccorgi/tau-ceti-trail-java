package UI;

import model.GameSession;
import model.crew.CrewMember;
import model.resources.ResourceType;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;

//left panel that shows crew and ship status, location, and cargo and uses listener to update
public class StatusPanel extends JPanel implements GameListener {

    private final JTextArea text = new JTextArea();

    public StatusPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.BLACK);
        setBorder(BorderFactory.createLineBorder(new Color(57, 255, 20), 2));
        setPreferredSize(new Dimension(340, 480));

        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setBackground(Color.BLACK);
        text.setForeground(new Color(57, 255, 20));
        text.setFont(new Font("Monospaced", Font.PLAIN, 14));
        text.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scroll = new JScrollPane(text);
        scroll.setBorder(null);
        scroll.setBackground(Color.BLACK);
        scroll.getViewport().setBackground(Color.BLACK);

        add(scroll, BorderLayout.CENTER);
    }

    //GameSession pushes info if changed
    @Override
    public void onGameChanged(GameSession session) {
        update(session);
    }

    //refresh panel
    public void update(GameSession session) {
        if (session == null) {
            text.setText("");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Location: ").append(session.getCurrentLocationName()).append("\n");
        sb.append("Step: ").append(session.getTravelIndex()).append("/10\n\n");

        sb.append("Ship: ");
        sb.append(session.isShipBroken() ? "BROKEN" : "OK");
        sb.append("\n\n");

        sb.append("Crew:\n");
        for (CrewMember member : session.getCrewMembers()) {
            sb.append(member.getName());
            sb.append(" (").append(member.getOccupation()).append(")");
            sb.append(" - ").append(member.getStatus());
            sb.append("\n");
        }

        sb.append("\n");
        sb.append("Rations: ").append(session.getCargo().get(ResourceType.RATIONS)).append("\n");
        sb.append("Fuel: ").append(session.getCargo().get(ResourceType.FUEL)).append("\n");
        sb.append("Oxygen: ").append(session.getCargo().get(ResourceType.OXYGEN)).append("\n");
        sb.append("Parts: ").append(session.getCargo().get(ResourceType.PARTS)).append("\n");
        sb.append("Credits: ").append(session.getCargo().get(ResourceType.CREDITS));

        text.setText(sb.toString());
        text.setCaretPosition(0);
    }

    //clear panel
    public void clear() {
        text.setText("");
    }
}