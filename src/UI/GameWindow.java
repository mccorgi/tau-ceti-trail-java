package UI;

import model.GameSession;
import model.GamePreset;
import model.events.AsteroidFieldEvent;
import model.events.BreakdownEvent;
import model.events.IllnessEvent;
import model.events.PirateEvent;
import model.resources.ResourceType;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;

/**
 * Main application window for Trail to Tau Ceti.
 * Owns the GameSession and coordinates all UI panels.
 * StatusPanel is registered and info is pushed for update
 * Image changes are driven by updateImageForLocation
 */
public class GameWindow extends JFrame {

    private GameSession session;
    private final StatusPanel statusPanel;
    private final LogPanel logPanel;
    private final ImagePanel imagePanel;
    private final ChoicePanel choicePanel;
    private final MenuPanel menuPanel;

    public GameWindow() {
        setTitle("Trail to Tau Ceti");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1600, 1000);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.BLACK);
        setLayout(new BorderLayout(8, 8));

        statusPanel = new StatusPanel();
        logPanel = new LogPanel();
        imagePanel = new ImagePanel();
        choicePanel = new ChoicePanel();
        menuPanel = new MenuPanel();

        // Left column holds status and log
        JPanel left = new JPanel(new BorderLayout(8, 8));
        left.setBackground(Color.BLACK);
        left.setPreferredSize(new Dimension(340, 0));
        left.add(statusPanel, BorderLayout.NORTH);
        left.add(logPanel, BorderLayout.CENTER);

        // Bottom area holds choices above the menu bar
        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.setBackground(Color.BLACK);
        bottom.add(choicePanel, BorderLayout.CENTER);
        bottom.add(menuPanel, BorderLayout.SOUTH);

        add(left, BorderLayout.WEST);
        add(imagePanel, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        // Open on the title screen
        imagePanel.showTitle();
        showStartButton();
        logPanel.clear();
    }

    //start button main menu
    private void showStartButton() {
        JButton start = new JButton("Start");
        style(start);
        start.addActionListener(e -> chooseDifficulty());
        choicePanel.setButtons(start);
        choicePanel.setMessage("");
    }

    //difficulty setup for starting game
    private void chooseDifficulty() {
        String[] options = {"Expedition (Easy)", "Settler (Medium)", "Mercenary (Hard)"};
        int choice = JOptionPane.showOptionDialog(
                this,
                "Choose difficulty",
                "Trail to Tau Ceti",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );
        if (choice == JOptionPane.CLOSED_OPTION) {
            return;
        }

        GamePreset preset = GamePreset.EXPEDITION;
        if (choice == 1) {
            preset = GamePreset.SETTLER;
        } else if (choice == 2) {
            preset = GamePreset.MERCENARY;
        }

        session = new GameSession(preset);
        session.addListener(statusPanel);

        imagePanel.showStationary();
        showNormalChoices();
        log("Expedition started.");
        session.notifyListeners();
    }

    //normal game buttons
    private void showNormalChoices() {
        JButton rest = new JButton("Rest");
        JButton travel = new JButton("Travel");
        JButton trade = new JButton("Trade");

        style(rest);
        style(travel);
        style(trade);

        rest.addActionListener(e -> doRest());
        travel.addActionListener(e -> doTravel());
        trade.addActionListener(e -> doTrade());

        choicePanel.setButtons(rest, travel, trade);
        choicePanel.setMessage("Choose an action.");
    }

    //rest crew
    private void doRest() {
        if (session == null) {
            return;
        }
        session.rest();
        updateImageForLocation();
        log("You rested.");
        checkEnd();
    }

    //travel may trigger event, update image, check end game flag
    private void doTravel() {
        if (session == null) {
            return;
        }
        session.travel();
        log("You traveled.");
        maybeEvent();          // asteroid/pirate set their own image and return
        checkEnd();
    }

    //update to star system image when you reach new area
    private void updateImageForLocation() {
        if (session.getTravelIndex() == 0) {
            imagePanel.showStarSystem();
        } else {
            imagePanel.showStationary();
        }
    }

    //trade menu for when at star system
    private void doTrade() {
        if (session == null || session.getTravelIndex() != 0) {
            choicePanel.setMessage("You can only trade at a star system.");
            return;
        }

        imagePanel.showStarSystem();
        choicePanel.setMessage("Choose what to buy (groups of 10):");

        JButton rations = new JButton("Rations (5 cr)");
        JButton oxygen = new JButton("Oxygen (5 cr)");
        JButton fuel = new JButton("Fuel (8 cr)");
        JButton parts = new JButton("Parts (10 cr)");
        JButton cancel = new JButton("Cancel");

        style(rations);
        style(oxygen);
        style(fuel);
        style(parts);
        style(cancel);

        rations.addActionListener(e -> buy(ResourceType.RATIONS, 5));
        oxygen.addActionListener(e -> buy(ResourceType.OXYGEN, 5));
        fuel.addActionListener(e -> buy(ResourceType.FUEL, 8));
        parts.addActionListener(e -> buy(ResourceType.PARTS, 10));
        cancel.addActionListener(e -> {
            updateImageForLocation();
            showNormalChoices();
        });

        choicePanel.setButtons(rations, oxygen, fuel, parts, cancel);
    }

    //buy window for resource trading
    private void buy(ResourceType type, int costPerTen) {
        String input = JOptionPane.showInputDialog(this, "How many groups of 10?");
        if (input == null) {
            return;
        }

        int times;
        try {
            times = Integer.parseInt(input.trim());
        } catch (NumberFormatException ex) {
            choicePanel.setMessage("Enter a whole number.");
            return;
        }
        if (times <= 0) {
            choicePanel.setMessage("Amount must be positive.");
            return;
        }

        int totalCost = costPerTen * times;
        int amount = 10 * times;

        if (session.getCargo().get(ResourceType.CREDITS) < totalCost) {
            choicePanel.setMessage("Not enough credits. Need " + totalCost + ".");
            return;
        }

        session.getCargo().spend(ResourceType.CREDITS, totalCost);
        session.getCargo().add(type, amount);
        log("Bought " + amount + " " + type + " for " + totalCost + " credits.");
        session.notifyListeners();
        updateImageForLocation();
        showNormalChoices();
    }

    //40% chance of a random event after travel.
    //Special images (asteroid, pirate) are shown immediately.
    // Normal images are restored by the caller.
    private void maybeEvent() {
        if (Math.random() > 0.4) {
            updateImageForLocation();
            return;
        }

        int roll = (int) (Math.random() * 4);
        if (roll == 0) {
            IllnessEvent event = new IllnessEvent();
            String msg = event.apply(session);
            log(msg);
            choicePanel.setMessage(msg);
            session.notifyListeners();
            updateImageForLocation();
        } else if (roll == 1) {
            BreakdownEvent event = new BreakdownEvent();
            String msg = event.apply(session);
            log(msg);
            choicePanel.setMessage(msg);
            session.notifyListeners();
            updateImageForLocation();
        } else if (roll == 2) {
            AsteroidFieldEvent event = new AsteroidFieldEvent();
            String msg = event.apply(session);
            log(msg);
            choicePanel.setMessage(msg);
            imagePanel.showAsteroid();
            session.notifyListeners();
            // no updateImageForLocation — asteroid stays
        } else {
            PirateEvent event = new PirateEvent();
            String msg = event.apply(session);
            log(msg);
            choicePanel.setMessage(msg);
            imagePanel.showPirate();
            session.notifyListeners();

            JButton pay = new JButton("Pay");
            JButton fight = new JButton("Fight");
            style(pay);
            style(fight);
            pay.addActionListener(e -> finishPirate(event, true));
            fight.addActionListener(e -> finishPirate(event, false));
            choicePanel.setButtons(pay, fight);
            return;   // pirate image and buttons stay
        }
        showNormalChoices();
    }

    //end pirate event and update image
    private void finishPirate(PirateEvent event, boolean pay) {
        String result = event.resolve(session, pay);
        log(result);
        choicePanel.setMessage(result);
        session.notifyListeners();
        updateImageForLocation();
        showNormalChoices();
    }

    //end game flag with play again choice
    private void checkEnd() {
        if (session == null) {
            return;
        }
        if (session.isWon()) {
            choicePanel.setMessage("You reached Tau Ceti!");
            log("Victory.");
            showPlayAgain();
        } else if (session.isLose()) {
            choicePanel.setMessage("Expedition failed.");
            log("Defeat.");
            showPlayAgain();
        }
    }

    //buttons for play again
    private void showPlayAgain() {
        JButton again = new JButton("Play Again");
        JButton quit = new JButton("Quit");
        style(again);
        style(quit);

        again.addActionListener(e -> {
            session = null;
            imagePanel.showTitle();
            logPanel.clear();
            statusPanel.clear();
            showStartButton();
        });
        quit.addActionListener(e -> System.exit(0));

        choicePanel.setButtons(again, quit);
    }

    //adds message to log
    public void log(String message) {
        logPanel.append(message);
    }

    //retro green button style
    private void style(JButton button) {
        button.setBackground(Color.BLACK);
        button.setForeground(new Color(57, 255, 20));
        button.setBorder(BorderFactory.createLineBorder(new Color(57, 255, 20), 1));
        button.setFocusPainted(false);
        button.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 14));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameWindow().setVisible(true));
    }
}