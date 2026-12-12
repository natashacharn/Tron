/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tron;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.IOException;

public class GamePanel extends JPanel implements ActionListener {
    private static final int TILE_SIZE = 20;
    private static final int GAME_TICK_MS = 120;

    private Level level;
    private Player player1;
    private Player player2;
    private int currentLevelNumber;
    private final DatabaseManager dbManager;
    private final JLabel statusLabel;

    private final Timer gameLoopTimer;
    private final Timer elapsedTimer;
    private int elapsedSeconds;
    private boolean isRunning = false;
    
    private Timer countdownTimer;
    private int countdownValue = 0; 

    /**
     * Initializes the game arena panel, movement and elapsed timers, and keyboard listeners.
     *
     * @param dbManager   the database manager used to record match winners
     * @param statusLabel the status bar label updated with level and timer details
     */
    public GamePanel(DatabaseManager dbManager, JLabel statusLabel) {
        this.dbManager = dbManager;
        this.statusLabel = statusLabel;

        setBackground(Color.BLACK);
        setFocusable(true);

        gameLoopTimer = new Timer(GAME_TICK_MS, this);

        elapsedTimer = new Timer(1000, e -> {
            if (isRunning) {
                elapsedSeconds++;
                updateStatusText();
            }
        });

        addKeyListener(new KeyAdapter() {
            /**
             * Forwards key press events to the directional input handler.
             *
             * @param e the keyboard event
             */
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPress(e.getKeyCode());
            }
        });
    }

    /**
     * Configures two players and starts a match on the chosen level.
     *
     * @param p1Name      Player 1's name
     * @param p1Color     Player 1's light-trace color
     * @param p2Name      Player 2's name
     * @param p2Color     Player 2's light-trace color
     * @param levelNumber level index (1-10) to load
     */
    public void startNewGame(String p1Name, Color p1Color, String p2Name, Color p2Color, int levelNumber) {
        this.player1 = new Player(p1Name, p1Color);
        this.player2 = new Player(p2Name, p2Color);
        this.currentLevelNumber = levelNumber;
        restartCurrentLevel();
    }

    /**
     * Reloads the current level from disk, resets player positions and timers, and starts gameplay.
     */
    public void restartCurrentLevel() {
        if (player1 == null || player2 == null) return;

        gameLoopTimer.stop();
        elapsedTimer.stop();
        if (countdownTimer != null) {
            countdownTimer.stop();
        }

        try {
            this.level = new Level("levels/level" + currentLevelNumber + ".txt");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Failed to load levels/level" + currentLevelNumber + ".txt:\n" + e.getMessage(),
                    "Level Load Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        setPreferredSize(new Dimension(level.getCols() * TILE_SIZE, level.getRows() * TILE_SIZE));
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            window.pack();
        }

        player1.reset(level.getP1Start(), Direction.RIGHT);
        player2.reset(level.getP2Start(), Direction.LEFT);

        elapsedSeconds = 0;
        isRunning = false;
        countdownValue = 3;
        updateStatusText();
        requestFocusInWindow();
        repaint();

        countdownTimer = new Timer(1000, e -> {
            countdownValue--;
            if (countdownValue > 0) {
                repaint();
            } else {
                ((Timer) e.getSource()).stop();
                isRunning = true;
                gameLoopTimer.start();
                elapsedTimer.start();
                repaint();
            }
        });
        countdownTimer.start();
    }

    /**
     * Switches to a different level file and immediately restarts the match on it.
     *
     * @param levelNumber the target level number (1-10)
     */
    public void loadLevel(int levelNumber) {
        this.currentLevelNumber = levelNumber;
        restartCurrentLevel();
    }

    /**
     * Maps WASD keys to Player 1 and Arrow keys to Player 2.
     *
     * @param keyCode the {@link KeyEvent} virtual key code
     */
    private void handleKeyPress(int keyCode) {
        if (!isRunning) return;

        switch (keyCode) {
            case KeyEvent.VK_W -> player1.setNextDirection(Direction.UP);
            case KeyEvent.VK_S -> player1.setNextDirection(Direction.DOWN);
            case KeyEvent.VK_A -> player1.setNextDirection(Direction.LEFT);
            case KeyEvent.VK_D -> player1.setNextDirection(Direction.RIGHT);

            case KeyEvent.VK_UP -> player2.setNextDirection(Direction.UP);
            case KeyEvent.VK_DOWN -> player2.setNextDirection(Direction.DOWN);
            case KeyEvent.VK_LEFT -> player2.setNextDirection(Direction.LEFT);
            case KeyEvent.VK_RIGHT -> player2.setNextDirection(Direction.RIGHT);
        }
    }

    /**
     * Advances both light-cycles by one grid step per timer tick and resolves collisions.
     *
     * @param e the timer action event
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (!isRunning) return;

        Point nextP1 = player1.calculateNextPosition();
        Point nextP2 = player2.calculateNextPosition();

        boolean headOn = nextP1.equals(nextP2) ||
                (nextP1.equals(player2.getPosition()) && nextP2.equals(player1.getPosition()));

        boolean p1Crashed = headOn || level.isOutOfBoundsOrWall(nextP1)
                || player1.occupies(nextP1) || player2.occupies(nextP1);

        boolean p2Crashed = headOn || level.isOutOfBoundsOrWall(nextP2)
                || player1.occupies(nextP2) || player2.occupies(nextP2);

        if (p1Crashed && p2Crashed) {
            endGame("Draw! Both light-cycles crashed simultaneously.");
        } else if (p1Crashed) {
            dbManager.recordWin(player2.getName());
            endGame(player2.getName() + " wins! (" + player1.getName() + " crashed)");
        } else if (p2Crashed) {
            dbManager.recordWin(player1.getName());
            endGame(player1.getName() + " wins! (" + player2.getName() + " crashed)");
        } else {
            player1.moveTo(nextP1);
            player2.moveTo(nextP2);
            repaint();
        }
    }

    /**
     * Halts active timers and displays the match outcome dialog.
     *
     * @param message the result summary shown to the players
     */
    /**
     * Halts active timers and displays a post-match dialog allowing players to restart or pick a new level.
     *
     * @param message the result summary shown to the players
     */
    private void endGame(String message) {
        isRunning = false;
        gameLoopTimer.stop();
        elapsedTimer.stop();
        repaint();

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        JLabel summaryLabel = new JLabel(
                "<html><b>" + message + "</b><br>Time survived: " + elapsedSeconds + "s</html>"
        );

        JPanel levelSelectPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        levelSelectPanel.add(new JLabel("Choose Next Level:"));
        Integer[] levels = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        JComboBox<Integer> levelBox = new JComboBox<>(levels);
        levelBox.setSelectedItem(currentLevelNumber);
        levelSelectPanel.add(levelBox);

        panel.add(summaryLabel, BorderLayout.NORTH);
        panel.add(levelSelectPanel, BorderLayout.CENTER);

        Object[] options = {"Restart Same Level", "Play Selected Level", "Close"};
        int choice = JOptionPane.showOptionDialog(
                this,
                panel,
                "Game Over",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice == 0) {
            restartCurrentLevel();
        } else if (choice == 1 && levelBox.getSelectedItem() != null) {
            loadLevel((Integer) levelBox.getSelectedItem());
        }
    }

    /**
     * Refreshes the top status bar with the current level, elapsed time, and player names.
     */
    private void updateStatusText() {
        statusLabel.setText(String.format(" Level: %d   |   Time: %ds   |   %s (WASD) vs %s (Arrows)",
                currentLevelNumber, elapsedSeconds, player1.getName(), player2.getName()));
    }

    /**
     * Renders the arena grid, walls, and both player's light traces and motor heads.
     *
     * @param g the {@link Graphics} context provided by Swing
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (level == null) return;
        
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(new Color(25, 25, 35));
        for (int r = 0; r <= level.getRows(); r++) {
            g2.drawLine(0, r * TILE_SIZE, level.getCols() * TILE_SIZE, r * TILE_SIZE);
        }
        for (int c = 0; c <= level.getCols(); c++) {
            g2.drawLine(c * TILE_SIZE, 0, c * TILE_SIZE, level.getRows() * TILE_SIZE);
        }

        g2.setColor(new Color(70, 80, 110));
        for (int r = 0; r < level.getRows(); r++) {
            for (int c = 0; c < level.getCols(); c++) {
                if (level.isWall(r, c)) {
                    g2.fillRect(c * TILE_SIZE, r * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                }
            }
        }

        if (player1 != null && player2 != null) {
            drawPlayer(g2, player1);
            drawPlayer(g2, player2);
            if (countdownValue > 0) {
                g2.setColor(new Color(0, 0, 0, 140));
                g2.fillRect(0, 0, getWidth(), getHeight());

                String text = String.valueOf(countdownValue);
                g2.setFont(new Font("SansSerif", Font.BOLD, 96));
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(text)) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();

                g2.setColor(Color.CYAN);
                g2.drawString(text, x, y);
            }
        }
    }

    /**
     * Draws a single player's light trace and highlighted cycle head.
     *
     * @param g2 the 2D graphics context
     * @param p  the player to render
     */
    private void drawPlayer(Graphics2D g2, Player p) {
        g2.setColor(p.getColor());
        for (Point pt : p.getTrail()) {
            g2.fillRect(pt.x * TILE_SIZE + 2, pt.y * TILE_SIZE + 2, TILE_SIZE - 4, TILE_SIZE - 4);
        }

        Point head = p.getPosition();
        g2.setColor(Color.WHITE);
        g2.fillOval(head.x * TILE_SIZE + 3, head.y * TILE_SIZE + 3, TILE_SIZE - 6, TILE_SIZE - 6);
    }
}