package se.apiva;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

/**
 * Övningsuppgift 2.2 - SQL-injektion.
 *
 * En enkel inloggning mot en databas i minnet (H2).
 * Inloggningen är sårbar för SQL-injektion. Leta efter "Att fixa" i koden.
 */
public class App {

    private static final String DB_URL = "jdbc:h2:mem:demo;DB_CLOSE_DELAY=-1";

    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection(DB_URL, "sa", "")) {
            createDatabase(connection);

            Scanner scanner = new Scanner(System.in);
            while (true) {
                System.out.print("Användarnamn (tomt för att avsluta): ");
                String username = scanner.nextLine();
                if (username.isBlank()) {
                    break;
                }
                System.out.print("Lösenord: ");
                String password = scanner.nextLine();

                String user = login(connection, username, password);
                if (user != null) {
                    System.out.println("Inloggad som " + user + "!\n");
                } else {
                    System.out.println("Fel användarnamn eller lösenord.\n");
                }
            }
        }
    }

    /**
     * Försöker logga in en användare.
     * @return Användarnamnet om inloggningen lyckades, annars null
     */
    private static String login(Connection connection, String username, String password) throws SQLException {
        // Att fixa: frågan byggs med strängkonkatenering och är sårbar för SQL-injektion.
        // Skriv om metoden så att den använder PreparedStatement med parametrar (?).
        String sql = "SELECT username FROM users WHERE username = '" + username
                + "' AND password = '" + password + "'";
        System.out.println("[DEBUG] SQL: " + sql);

        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            if (result.next()) {
                return result.getString("username");
            }
            return null;
        }
    }

    /**
     * Skapar tabellen users med några testanvändare.
     * Lösenorden lagras i klartext för att hålla exemplet enkelt - gör aldrig så på riktigt (se övning 5.2).
     */
    private static void createDatabase(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE users (id INT PRIMARY KEY, username VARCHAR(50), password VARCHAR(50))");
            statement.execute("INSERT INTO users VALUES (1, 'admin', 'S3cret!Admin'), (2, 'anders.persson', 'Ina2019MFF')");
        }
    }
}
