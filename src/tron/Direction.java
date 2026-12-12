/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package tron;

public enum Direction {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    public final int dx;
    public final int dy;

    /**
     * Constructs a directional vector with horizontal and vertical grid offsets.
     *
     * @param dx horizontal step offset (-1, 0, or 1)
     * @param dy vertical step offset (-1, 0, or 1)
     */
    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    /**
     * Checks whether this direction is directly opposite to another direction.
     *
     * @param other the direction to compare against
     * @return {@code true} if the two directions cancel each other out, {@code false} otherwise
     */
    public boolean isOpposite(Direction other) {
        return this.dx + other.dx == 0 && this.dy + other.dy == 0;
    }
}