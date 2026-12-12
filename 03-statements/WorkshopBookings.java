import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class WorkshopBookings {
    public static void main(String[] args) throws SQLException {
        try (Connection db = DriverManager.getConnection("jdbc:h2:mem:workshop");
             Statement sql = db.createStatement()) {
            sql.executeUpdate("CREATE TABLE booking (id INT PRIMARY KEY, "
                    + "participant VARCHAR(60), seats INT CHECK (seats > 0))");

            String insert = "INSERT INTO booking (id, participant, seats) VALUES (?, ?, ?)";
            try (PreparedStatement add = db.prepareStatement(insert)) {
                String[] names = {"Ira", "Sam D'Souza", "Ayaan"};
                int[] seats = {1, 3, 2};
                int added = 0;
                for (int i = 0; i < names.length; i++) {
                    add.setInt(1, i + 1);
                    add.setString(2, names[i]);
                    add.setInt(3, seats[i]);
                    added += add.executeUpdate();
                }
                System.out.println("Bookings added: " + added);
            }

            // A name can contain an apostrophe, so bind it separately from the SQL.
            String name = args.length == 0 ? "Sam D'Souza" : args[0];
            try (PreparedStatement find = db.prepareStatement(
                    "SELECT participant, seats FROM booking WHERE participant = ?")) {
                find.setString(1, name);
                try (ResultSet result = find.executeQuery()) {
                    if (result.next()) {
                        System.out.println(result.getString("participant") + " booked "
                                + result.getInt("seats") + " seat(s).");
                    } else {
                        System.out.println("No booking found.");
                    }
                }
            }
        }
    }
}
