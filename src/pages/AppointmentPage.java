package pages;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class AppointmentPage extends JPanel {
    private JComboBox<String> patientCombo;
    private JTextField txtDate;
    private JTextField txtTime;
    private JTextField txtReason;

    public AppointmentPage() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Book New Appointment"));

        formPanel.add(new JLabel("Select Patient:"));
        patientCombo = new JComboBox<>();
        formPanel.add(patientCombo);

        formPanel.add(new JLabel("Date (YYYY-MM-DD):"));
        txtDate = new JTextField();
        formPanel.add(txtDate);

        formPanel.add(new JLabel("Time (HH:MM):"));
        txtTime = new JTextField();
        formPanel.add(txtTime);

        formPanel.add(new JLabel("Reason for Visit:"));
        txtReason = new JTextField();
        formPanel.add(txtReason);

        JButton btnBook = new JButton("Book Appointment");
        btnBook.addActionListener(e -> bookAppointment());
        
        JButton btnRefresh = new JButton("Refresh Patients");
        btnRefresh.addActionListener(e -> loadPatientsIntoCombo());

        formPanel.add(btnRefresh);
        formPanel.add(btnBook);

        gbc.gridx = 0;
        gbc.gridy = 0;
        add(formPanel, gbc);
    }

    public void loadPatientsIntoCombo() {
        patientCombo.removeAllItems();
        String query = "SELECT patient_id, first_name, last_name FROM patients";
        try (Connection conn = java.sql.DriverManager.getConnection("jdbc:sqlite:clinic.db");
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                String item = rs.getInt("patient_id") + " - " + rs.getString("first_name") + " " + rs.getString("last_name");
                patientCombo.addItem(item);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void bookAppointment() {
        if (patientCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select a patient.");
            return;
        }

        String selectedItem = (String) patientCombo.getSelectedItem();
        int patientId = Integer.parseInt(selectedItem.split(" - ")[0]);

        String query = "INSERT INTO appointments(patient_id, appointment_date, appointment_time, reason_for_visit, medical_notes) VALUES(?,?,?,?,?)";
        try (Connection conn = java.sql.DriverManager.getConnection("jdbc:sqlite:clinic.db");
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, patientId);
            pstmt.setString(2, txtDate.getText());
            pstmt.setString(3, txtTime.getText());
            pstmt.setString(4, txtReason.getText());
            pstmt.setString(5, ""); // Empty medical notes initially
            
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Appointment Booked Successfully!");
            
            txtDate.setText("");
            txtTime.setText("");
            txtReason.setText("");
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error booking appointment: " + e.getMessage());
        }
    }
}
