/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tron;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class SetupDialog extends JDialog {
    private String p1Name = "Player 1";
    private String p2Name = "Player 2";
    private Color p1Color = Color.CYAN;
    private Color p2Color = Color.ORANGE;
    private int selectedLevel = 1;
    private boolean confirmed = false;

    private static final Map<String, Color> COLOR_OPTIONS = new LinkedHashMap<>();
    static {
        COLOR_OPTIONS.put("Neon Cyan", Color.CYAN);
        COLOR_OPTIONS.put("Solar Orange", Color.ORANGE);
        COLOR_OPTIONS.put("Laser Magenta", Color.MAGENTA);
        COLOR_OPTIONS.put("Acid Green", Color.GREEN);
        COLOR_OPTIONS.put("Electric Yellow", Color.YELLOW);
        COLOR_OPTIONS.put("Crimson Red", Color.RED);
    }

    /**
     * Builds and displays a modal dialog showing game rules alongside player name, color, and level inputs.
     *
     * @param parent the parent frame over which this dialog is centered
     */
    public SetupDialog(JFrame parent) {
        super(parent, "Tron Light-Cycle Setup", true);
        setLayout(new BorderLayout(10, 10));

        JTextArea rulesBanner = createRulesArea();
        rulesBanner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(60, 70, 95)),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JTextField p1NameField = new JTextField("Player 1");
        JComboBox<String> p1ColorBox = new JComboBox<>(COLOR_OPTIONS.keySet().toArray(new String[0]));
        p1ColorBox.setSelectedIndex(0);

        JTextField p2NameField = new JTextField("Player 2");
        JComboBox<String> p2ColorBox = new JComboBox<>(COLOR_OPTIONS.keySet().toArray(new String[0]));
        p2ColorBox.setSelectedIndex(1);

        Integer[] levels = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        JComboBox<Integer> levelBox = new JComboBox<>(levels);

        formPanel.add(new JLabel("Player 1 Name (WASD):"));
        formPanel.add(p1NameField);
        formPanel.add(new JLabel("Player 1 Light Color:"));
        formPanel.add(p1ColorBox);
        formPanel.add(new JLabel("Player 2 Name (Arrows):"));
        formPanel.add(p2NameField);
        formPanel.add(new JLabel("Player 2 Light Color:"));
        formPanel.add(p2ColorBox);
        formPanel.add(new JLabel("Select Arena Level (1-10):"));
        formPanel.add(levelBox);

        JButton startBtn = new JButton("Start Match");
        startBtn.addActionListener(e -> {
            String name1 = p1NameField.getText().trim();
            String name2 = p2NameField.getText().trim();
            Color c1 = COLOR_OPTIONS.get((String) p1ColorBox.getSelectedItem());
            Color c2 = COLOR_OPTIONS.get((String) p2ColorBox.getSelectedItem());

            if (name1.isEmpty() || name2.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Both players must enter a name.", "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (name1.equalsIgnoreCase(name2)) {
                JOptionPane.showMessageDialog(this, "Players must have different names.", "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (c1.equals(c2)) {
                JOptionPane.showMessageDialog(this, "Players must choose different colors.", "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            p1Name = name1;
            p2Name = name2;
            p1Color = c1;
            p2Color = c2;
            selectedLevel = (Integer) levelBox.getSelectedItem();
            confirmed = true;
            dispose();
        });

        JPanel btnPanel = new JPanel();
        btnPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        btnPanel.add(startBtn);

        add(rulesBanner, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(parent);
    }

   
    /**
     * Creates a styled, read-only text area displaying the game rules and keyboard controls.
     *
     * @return configured {@link JTextArea} containing the rules text
     */
    public static JTextArea createRulesArea() {
        JTextArea rulesArea = new JTextArea(
                "HOW TO PLAY TRON LIGHT-CYCLES\n\n" +
                "• Objective: Outlast your opponent! Each cycle leaves a solid light trace.\n" +
                "• Elimination: Hitting walls, boundaries, or any light trace loses the round.\n" +
                "• Player 1 Controls: W (Up), A (Left), S (Down), D (Right)\n" +
                "• Player 2 Controls: Arrow Keys (Up, Down, Left, Right)\n" +
                "• Scoring: Each round win adds +1 to the winner's Top 10 Highscore record."
        );
        rulesArea.setEditable(false);
        rulesArea.setFocusable(false);
        rulesArea.setLineWrap(true);
        rulesArea.setWrapStyleWord(true);
        rulesArea.setBackground(new Color(22, 26, 36));
        rulesArea.setForeground(new Color(230, 235, 245));
        rulesArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        rulesArea.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        // Force Swing to calculate exact wrapped height at a fixed 380px width
        rulesArea.setSize(new Dimension(380, Short.MAX_VALUE));
        Dimension preferred = rulesArea.getPreferredSize();
        rulesArea.setPreferredSize(new Dimension(380, preferred.height + 10));

        return rulesArea;
    }

    /**
     * Indicates whether the user submitted valid match settings.
     *
     * @return {@code true} if confirmed, {@code false} if closed/cancelled
     */
    public boolean isConfirmed() { return confirmed; }

    /**
     * Returns Player 1's entered name.
     *
     * @return Player 1 name
     */
    public String getP1Name() { return p1Name; }

    /**
     * Returns Player 2's entered name.
     *
     * @return Player 2 name
     */
    public String getP2Name() { return p2Name; }

    /**
     * Returns Player 1's selected light-trace color.
     *
     * @return Player 1 {@link Color}
     */
    public Color getP1Color() { return p1Color; }

    /**
     * Returns Player 2's selected light-trace color.
     *
     * @return Player 2 {@link Color}
     */
    public Color getP2Color() { return p2Color; }

    /**
     * Returns the level number (1-10) chosen for the match.
     *
     * @return selected level number
     */
    public int getSelectedLevel() { return selectedLevel; }
}