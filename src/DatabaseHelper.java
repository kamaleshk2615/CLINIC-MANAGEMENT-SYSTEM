import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseHelper {
    private static final String URL = "jdbc:sqlite:clinic.db";

    public static Connection connect() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(URL);
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return conn;
    }

    public static void initializeDatabase() {
        String patientsTable = "CREATE TABLE IF NOT EXISTS patients ("
                + "patient_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "first_name TEXT NOT NULL,"
                + "last_name TEXT NOT NULL,"
                + "phone_number TEXT,"
                + "date_of_birth TEXT,"
                + "blood_type TEXT"
                + ");";

        String appointmentsTable = "CREATE TABLE IF NOT EXISTS appointments ("
                + "appointment_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "patient_id INTEGER,"
                + "appointment_date TEXT NOT NULL,"
                + "appointment_time TEXT NOT NULL,"
                + "reason_for_visit TEXT,"
                + "medical_notes TEXT,"
                + "FOREIGN KEY (patient_id) REFERENCES patients(patient_id)"
                + ");";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(patientsTable);
            stmt.execute(appointmentsTable);
            System.out.println("Database initialized successfully.");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
