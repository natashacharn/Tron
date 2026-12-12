/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tron;

import java.awt.Point;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Level {
    private final int rows;
    private final int cols;
    private final boolean[][] walls;
    private Point p1Start;
    private Point p2Start;

    /**
     * Loads an arena layout, wall obstacles, and player spawn points from a text file.
     *
     * @param filePath relative or absolute path to the level file
     * @throws IOException if the file cannot be read, is empty, or lacks spawn markers ('1' or '2')
     */
    public Level(String filePath) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    lines.add(line);
                }
            }
        }

        if (lines.isEmpty()) {
            throw new IOException("Level file is empty: " + filePath);
        }

        this.rows = lines.size();
        this.cols = lines.get(0).length();
        this.walls = new boolean[rows][cols];

        for (int r = 0; r < rows; r++) {
            String rowStr = lines.get(r);
            for (int c = 0; c < Math.min(cols, rowStr.length()); c++) {
                char ch = rowStr.charAt(c);
                if (ch == '#') {
                    walls[r][c] = true;
                } else if (ch == '1') {
                    p1Start = new Point(c, r);
                } else if (ch == '2') {
                    p2Start = new Point(c, r);
                }
            }
        }

        if (p1Start == null || p2Start == null) {
            throw new IOException("Level missing player spawn points ('1' or '2'): " + filePath);
        }
    }

    /**
     * Checks whether a given grid coordinate lies outside the arena boundaries or collides with a wall.
     *
     * @param p the grid coordinate to check
     * @return {@code true} if out of bounds or on a wall tile, {@code false} otherwise
     */
    public boolean isOutOfBoundsOrWall(Point p) {
        if (p.x < 0 || p.x >= cols || p.y < 0 || p.y >= rows) {
            return true;
        }
        return walls[p.y][p.x];
    }

    /**
     * Returns the number of grid rows in this level.
     *
     * @return row count
     */
    public int getRows() { return rows; }

    /**
     * Returns the number of grid columns in this level.
     *
     * @return column count
     */
    public int getCols() { return cols; }

    /**
     * Checks whether the cell at the specified row and column contains a wall.
     *
     * @param r zero-based row index
     * @param c zero-based column index
     * @return {@code true} if the cell is a wall, {@code false} otherwise
     */
    public boolean isWall(int r, int c) { return walls[r][c]; }

    /**
     * Returns Player 1's starting grid coordinate.
     *
     * @return starting {@link Point} for Player 1
     */
    public Point getP1Start() { return p1Start; }

    /**
     * Returns Player 2's starting grid coordinate.
     *
     * @return starting {@link Point} for Player 2
     */
    public Point getP2Start() { return p2Start; }
}