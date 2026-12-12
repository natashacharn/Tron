/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tron;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

public class Player {
    private final String name;
    private final Color color;
    private Point position;
    private Direction currentDirection;
    private Direction nextDirection;
    private final List<Point> trail;

    /**
     * Creates a new player with a display name and light-trace color.
     *
     * @param name  the player's name
     * @param color the color used to render the player's light trace
     */
    public Player(String name, Color color) {
        this.name = name;
        this.color = color;
        this.trail = new ArrayList<>();
    }

    /**
     * Resets the player's position, movement direction, and light trace for a new round.
     *
     * @param startPos starting grid coordinates
     * @param startDir initial movement direction
     */
    public void reset(Point startPos, Direction startDir) {
        this.position = new Point(startPos);
        this.currentDirection = startDir;
        this.nextDirection = startDir;
        this.trail.clear();
        this.trail.add(new Point(startPos));
    }

    /**
     * Queues the next steering direction unless it reverses directly into the current direction.
     *
     * @param dir the requested steering direction
     */
    public void setNextDirection(Direction dir) {
        if (!dir.isOpposite(this.currentDirection)) {
            this.nextDirection = dir;
        }
    }

    /**
     * Commits the queued direction and computes the player's next grid position without moving yet.
     *
     * @return the target {@link Point} for the upcoming game tick
     */
    public Point calculateNextPosition() {
        this.currentDirection = this.nextDirection;
        return new Point(position.x + currentDirection.dx, position.y + currentDirection.dy);
    }

    /**
     * Advances the player to the specified grid coordinate and appends it to the light trace.
     *
     * @param newPos the new grid coordinate to occupy
     */
    public void moveTo(Point newPos) {
        this.position = newPos;
        this.trail.add(new Point(newPos));
    }

    /**
     * Determines whether the specified grid coordinate is part of this player's light trace.
     *
     * @param p the grid coordinate to test
     * @return {@code true} if the coordinate is occupied by this player's trace, {@code false} otherwise
     */
    public boolean occupies(Point p) {
        return trail.contains(p);
    }

    /**
     * Returns the player's name.
     *
     * @return the player name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the player's chosen light-trace color.
     *
     * @return the trace {@link Color}
     */
    public Color getColor() {
        return color;
    }

    /**
     * Returns the current head position of the player's light-cycle.
     *
     * @return current grid {@link Point}
     */
    public Point getPosition() {
        return position;
    }

    /**
     * Returns all grid coordinates currently occupied by the player's light trace.
     *
     * @return list of {@link Point} coordinates forming the trace
     */
    public List<Point> getTrail() {
        return trail;
    }
}