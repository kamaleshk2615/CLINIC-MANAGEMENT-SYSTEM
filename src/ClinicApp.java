import javax.swing.*;
import java.awt.*;

import pages.DashboardPage;
import pages.PatientPage;
import pages.AppointmentPage;
import pages.MedicalNotesPage;

public class ClinicApp extends JFrame {

    private JPanel cards; // A panel that uses CardLayout
    private CardLayout cardLayout;

    public ClinicApp() {
        setTitle("Clinic Management System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Initialize Database
        DatabaseHelper.initializeDatabase();

        // Layout setup
        setLayout(new BorderLayout());

        // Setup Navigation Bar
        JPanel navBar = new JPanel();
        navBar.setBackground(new Color(41, 128, 185));
        
        JButton btnDashboard = createNavButton("Dashboard");
        JButton btnPatients = createNavButton("Patients");
        JButton btnAppointments = createNavButton("Appointments");
        JButton btnNotes = createNavButton("Medical Notes");

        navBar.add(btnDashboard);
        navBar.add(btnPatients);
        navBar.add(btnAppointments);
        navBar.add(btnNotes);
        
        add(navBar, BorderLayout.NORTH);

        // Setup CardLayout for main content
        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);

        // Add Pages to CardLayout
        cards.add(new DashboardPage(), "Dashboard");
        cards.add(new PatientPage(), "Patients");
        cards.add(new AppointmentPage(), "Appointments");
        cards.add(new MedicalNotesPage(), "Notes");

        add(cards, BorderLayout.CENTER);

        // Navigation Action Listeners
        btnDashboard.addActionListener(e -> cardLayout.show(cards, "Dashboard"));
        btnPatients.addActionListener(e -> cardLayout.show(cards, "Patients"));
        btnAppointments.addActionListener(e -> cardLayout.show(cards, "Appointments"));
        btnNotes.addActionListener(e -> cardLayout.show(cards, "Notes"));
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(52, 152, 219));
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        return btn;
    }

    public static void main(String[] args) {
        // Run GUI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                // Set system look and feel for better UI
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new ClinicApp().setVisible(true);
        });
    }
}
