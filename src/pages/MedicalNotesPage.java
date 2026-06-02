package pages;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class MedicalNotesPage extends JPanel {
    private JComboBox<String> appointmentCombo;
    private JTextArea txtNotes;

    public MedicalNotesPage() {
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Select Appointment:"));
        appointmentCombo = new JComboBox<>();
        appointmentCombo.setPreferredSize(new Dimension(300, 25));
        topPanel.add(appointmentCombo);

        JButton btnLoad = new JButton("Load Appointments");
        btnLoad.addActionListener(e -> loadAppointments());
        topPanel.add(btnLoad);
        
        JButton btnLoadNotes = new JButton("View Notes");
        btnLoadNotes.addActionListener(e -> viewNotes());
        topPanel.add(btnLoadNotes);

        add(topPanel, BorderLayout.NORTH);

        txtNotes = new JTextArea();
        txtNotes.setLineWrap(true);
        txtNotes.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(txtNotes);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Doctor's Notes / Prescriptions"));
        add(scrollPane, BorderLayout.CENTER);

        JButton btnSave = new JButton("Save Notes");
        btnSave.addActionListener(e -> saveNotes());
        
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(btnSave);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void loadAppointments() {
        appointmentCombo.removeAllItems();
        String query = "SELECT a.appointment_id, p.first_name, a.appointment_date " +
                       "FROM appointments a " +
                       "JOIN patients p ON a.patient_id = p.patient_id";
        try (Connection conn = java.sql.DriverManager.getConnection("jdbc:sqlite:clinic.db");
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                String item = rs.getInt("appointment_id") + " - " + rs.getString("first_name") + " on " + rs.getString("appointment_date");
                appointmentCombo.addItem(item);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void viewNotes() {
        if (appointmentCombo.getSelectedItem() == null) return;
        int appointmentId = Integer.parseInt(((String) appointmentCombo.getSelectedItem()).split(" - ")[0]);

        String query = "SELECT medical_notes FROM appointments WHERE appointment_id = ?";
        try (Connection conn = java.sql.DriverManager.getConnection("jdbc:sqlite:clinic.db");
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, appointmentId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                txtNotes.setText(rs.getString("medical_notes"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveNotes() {
        if (appointmentCombo.getSelectedItem() == null) return;
        int appointmentId = Integer.parseInt(((String) appointmentCombo.getSelectedItem()).split(" - ")[0]);

        String query = "UPDATE appointments SET medical_notes = ? WHERE appointment_id = ?";
        try (Connection conn = java.sql.DriverManager.getConnection("jdbc:sqlite:clinic.db");
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, txtNotes.getText());
            pstmt.setInt(2, appointmentId);
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Notes saved successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
