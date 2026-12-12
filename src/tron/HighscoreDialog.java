/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tron;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class HighscoreDialog extends JDialog {

    /**
     * Constructs and populates a modal dialog displaying the top 10 players from the database.
     *
     * @param parent    the parent frame over which this dialog is centered
     * @param dbManager the database manager used to query top scores
     */
    public HighscoreDialog(JFrame parent, DatabaseManager dbManager) {
        super(parent, "Top 10 Tron Champions", true);
        setLayout(new BorderLayout(10, 10));

        String[] columns = {"Rank", "Player Name", "Total Wins"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            /**
             * Prevents users from editing cells in the high score table.
             *
             * @param row    row index
             * @param column column index
             * @return always {@code false}
             */
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        List<String[]> scores = dbManager.getTop10Scores();
        for (String[] row : scores) {
            model.addRow(row);
        }

        JTable table = new JTable(model);
        table.setRowHeight(25);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dispose());
        JPanel btnPanel = new JPanel();
        btnPanel.add(closeBtn);
        add(btnPanel, BorderLayout.SOUTH);

        setSize(380, 320);
        setLocationRelativeTo(parent);
    }
}