package pages;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class DashboardPage extends JPanel {
    private JTable appointmentsTable;
    private DefaultTableModel tableModel;

    public DashboardPage() {
        setLayout(new BorderLayout());

        JLabel lblTitle = new JLabel("Today's Appointments", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(lblTitle, BorderLayout.NORTH);

        // Table setup
        String[] columns = {"ID", "Patient Name", "Date", "Time", "Reason"};
        tableModel = new DefaultTableModel(columns, 0);
        appointmentsTable = new JTable(tableModel);
        
        JScrollPane scrollPane = new JScrollPane(appointmentsTable);
        add(scrollPane, BorderLayout.CENTER);

        // Load Data Button
        JButton btnRefresh = new JButton("Refresh Data");
        btnRefresh.addActionListener(e -> loadAppointments());
        
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(btnRefresh);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    // Called when the panel is shown or refresh is clicked
    public void loadAppointments() {
        tableModel.setRowCount(0); // Clear existing data
        // For simplicity, we query all appointments. In a real app, filter by today's date.
        String query = "SELECT a.appointment_id, p.first_name, p.last_name, a.appointment_date, a.appointment_time, a.reason_for_visit " +
                       "FROM appointments a " +
                       "JOIN patients p ON a.patient_id = p.patient_id " +
                       "ORDER BY a.appointment_date, a.appointment_time";

        try (Connection conn = java.sql.DriverManager.getConnection("jdbc:sqlite:clinic.db");
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("appointment_id"),
                    rs.getString("first_name") + " " + rs.getString("last_name"),
                    rs.getString("appointment_date"),
                    rs.getString("appointment_time"),
                    rs.getString("reason_for_visit")
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading appointments: " + e.getMessage());
        }
    }
}
