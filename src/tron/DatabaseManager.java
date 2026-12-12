package tron;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/tron_game";
    private static final String USER = "tron";       
    private static final String PASSWORD = "tronTest";  

    /**
     * Loads the MySQL JDBC driver and ensures the high scores table exists.
     */
    public DatabaseManager() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found: " + e.getMessage());
        }
        createTableIfNotExists();
    }

    /**
     * Creates the {@code highscores} table in the MySQL database if it does not already exist.
     */
    private void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS highscores (" +
                     "name VARCHAR(100) PRIMARY KEY, " +
                     "wins INT NOT NULL)";
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Database initialization error: " + e.getMessage());
        }
    }

    /**
     * Increments the winner's win count by one, or inserts a new player record with one win if absent.
     *
     * @param playerName the name of the winning player
     */
    public void recordWin(String playerName) {
        String checkSql = "SELECT wins FROM highscores WHERE name = ?";
        String updateSql = "UPDATE highscores SET wins = wins + 1 WHERE name = ?";
        String insertSql = "INSERT INTO highscores (name, wins) VALUES (?, 1)";

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASSWORD);
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setString(1, playerName);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                    updateStmt.setString(1, playerName);
                    updateStmt.executeUpdate();
                }
            } else {
                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    insertStmt.setString(1, playerName);
                    insertStmt.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.err.println("Error recording win: " + e.getMessage());
        }
    }

    /**
     * Retrieves the top 10 players sorted by total wins in descending order.
     *
     * @return a list of string arrays, each containing {@code [rank, name, wins]}
     */
    public List<String[]> getTop10Scores() {
        List<String[]> results = new ArrayList<>();
        String sql = "SELECT name, wins FROM highscores ORDER BY wins DESC, name ASC LIMIT 10";

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            int rank = 1;
            while (rs.next()) {
                results.add(new String[]{
                    String.valueOf(rank++),
                    rs.getString("name"),
                    String.valueOf(rs.getInt("wins"))
                });
            }
        } catch (SQLException e) {
            System.err.println("Error fetching highscores: " + e.getMessage());
        }
        return results;
    }
}