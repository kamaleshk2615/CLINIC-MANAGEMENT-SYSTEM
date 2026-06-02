package pages;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class PatientPage extends JPanel {
    private DefaultTableModel tableModel;
    
    private JTextField txtFirstName;
    private JTextField txtLastName;
    private JTextField txtPhone;
    private JTextField txtDob;
    private JTextField txtBloodType;

    public PatientPage() {
        setLayout(new BorderLayout());

        // Left Panel - Form
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Register New Patient"));
        formPanel.setPreferredSize(new Dimension(300, 0));

        formPanel.add(new JLabel("First Name:"));
        txtFirstName = new JTextField();
        formPanel.add(txtFirstName);

        formPanel.add(new JLabel("Last Name:"));
        txtLastName = new JTextField();
        formPanel.add(txtLastName);

        formPanel.add(new JLabel("Phone Number:"));
        txtPhone = new JTextField();
        formPanel.add(txtPhone);

        formPanel.add(new JLabel("Date of Birth (YYYY-MM-DD):"));
        txtDob = new JTextField();
        formPanel.add(txtDob);

        formPanel.add(new JLabel("Blood Type:"));
        txtBloodType = new JTextField();
        formPanel.add(txtBloodType);

        JButton btnSave = new JButton("Save Patient");
        btnSave.addActionListener(e -> savePatient());
        formPanel.add(new JLabel("")); // empty cell
        formPanel.add(btnSave);

        add(formPanel, BorderLayout.WEST);

        // Right Panel - Table
        String[] columns = {"ID", "First Name", "Last Name", "Phone", "DOB", "Blood Type"};
        tableModel = new DefaultTableModel(columns, 0);
        JTable patientTable = new JTable(tableModel);
        
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Patient List"));
        tablePanel.add(new JScrollPane(patientTable), BorderLayout.CENTER);
        
        JButton btnRefresh = new JButton("Refresh List");
        btnRefresh.addActionListener(e -> loadPatients());
        tablePanel.add(btnRefresh, BorderLayout.SOUTH);

        add(tablePanel, BorderLayout.CENTER);
    }

    private void savePatient() {
        String query = "INSERT INTO patients(first_name, last_name, phone_number, date_of_birth, blood_type) VALUES(?,?,?,?,?)";
        
        try (Connection conn = java.sql.DriverManager.getConnection("jdbc:sqlite:clinic.db");
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, txtFirstName.getText());
            pstmt.setString(2, txtLastName.getText());
            pstmt.setString(3, txtPhone.getText());
            pstmt.setString(4, txtDob.getText());
            pstmt.setString(5, txtBloodType.getText());
            
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Patient added successfully!");
            
            // Clear fields
            txtFirstName.setText("");
            txtLastName.setText("");
            txtPhone.setText("");
            txtDob.setText("");
            txtBloodType.setText("");
            
            loadPatients(); // refresh table
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving patient: " + e.getMessage());
        }
    }

    public void loadPatients() {
        tableModel.setRowCount(0);
        String query = "SELECT * FROM patients";
        try (Connection conn = java.sql.DriverManager.getConnection("jdbc:sqlite:clinic.db");
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("patient_id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("phone_number"),
                    rs.getString("date_of_birth"),
                    rs.getString("blood_type")
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
