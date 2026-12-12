package tron;

import javax.swing.*;
import java.awt.*;

public class TronFrame extends JFrame {
    private final GamePanel gamePanel;
    private final DatabaseManager dbManager;

    /**
     * Constructs the main application window, runs initial player setup, and displays the arena once ready.
     */
    public TronFrame() {
        super("Tron Light-Cycle Battle");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout());

        dbManager = new DatabaseManager();
        JLabel statusLabel = new JLabel(" ");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        gamePanel = new GamePanel(dbManager, statusLabel);

        setJMenuBar(createMenuBar());
        add(statusLabel, BorderLayout.NORTH);
        add(gamePanel, BorderLayout.CENTER);

        // Prompt for player names, colors, and level BEFORE showing the main window
        if (!promptNewMatch()) {
            System.exit(0);
            return;
        }

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }
/**
     * Builds the top menu bar containing New Match, Restart, Level Selection, Highscores, Rules, and Exit actions.
     *
     * @return the configured {@link JMenuBar}
     */
    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu gameMenu = new JMenu("Game");

        JMenuItem newMatchItem = new JMenuItem("New Players / Setup");
        newMatchItem.addActionListener(e -> promptNewMatch());

        JMenuItem restartItem = new JMenuItem("Restart Level");
        restartItem.addActionListener(e -> gamePanel.restartCurrentLevel());

        JMenu levelSubMenu = new JMenu("Select Level");
        for (int i = 1; i <= 10; i++) {
            final int lvl = i;
            JMenuItem lvlItem = new JMenuItem("Level " + lvl);
            lvlItem.addActionListener(e -> gamePanel.loadLevel(lvl));
            levelSubMenu.add(lvlItem);
        }

        JMenuItem highscoreItem = new JMenuItem("Highscores (Top 10)");
        highscoreItem.addActionListener(e -> new HighscoreDialog(this, dbManager).setVisible(true));

        JMenuItem rulesItem = new JMenuItem("Rules & Controls");
        rulesItem.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                SetupDialog.createRulesArea(),
                "Tron Rules & Controls",
                JOptionPane.PLAIN_MESSAGE
        ));

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));

        gameMenu.add(newMatchItem);
        gameMenu.add(restartItem);
        gameMenu.add(levelSubMenu);
        gameMenu.addSeparator();
        gameMenu.add(highscoreItem);
        gameMenu.add(rulesItem);
        gameMenu.addSeparator();
        gameMenu.add(exitItem);

        menuBar.add(gameMenu);
        return menuBar;
    }

    /**
     * Opens the player setup dialog and starts a new match if confirmed.
     *
     * @return {@code true} if the players confirmed setup, {@code false} if the dialog was closed
     */
    private boolean promptNewMatch() {
        SetupDialog dialog = new SetupDialog(this);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            gamePanel.startNewGame(
                    dialog.getP1Name(), dialog.getP1Color(),
                    dialog.getP2Name(), dialog.getP2Color(),
                    dialog.getSelectedLevel()
            );
            return true;
        }
        return false;
    }
}