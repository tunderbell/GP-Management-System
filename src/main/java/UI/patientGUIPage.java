package UI;

import org.example.GlobalVariables;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class patientGUIPage {
    private JFrame frame;
    private JButton visitButton;
    private JButton bookingButton;
    private JButton changeDoctorButton;
    private JButton logoutButton;
    private JLabel welcomeLabel;
    private DefaultTableModel tableModel;
    private JTable messageDisplay;



    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            patientGUIPage ui = new patientGUIPage();
            ui.setupInterface();
        });
    }

    void setupInterface() {
        frame = new JFrame("Patient Menu");
        frame.setSize(1920, 1080);
        frame.setLayout(new BorderLayout());
        frame.setLocationRelativeTo(null);

        // === TOP PANEL (Contains Welcome Label & Logout Button) ===
        JPanel topPanel = new JPanel(new BorderLayout());

        // Welcome Label
        welcomeLabel = new JLabel("Welcome to Patient Portal", SwingConstants.LEFT);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        topPanel.add(welcomeLabel, BorderLayout.WEST);

        // Visit Button (Aligned to the right)
        visitButton = new JButton("View Past Visits");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(visitButton);
        topPanel.add(buttonPanel, BorderLayout.EAST);

        // Booking Button (Aligned to the right)
        bookingButton = new JButton("Booking Menu");
        buttonPanel.add(bookingButton);
        topPanel.add(buttonPanel, BorderLayout.EAST);

        // Change Doctor Button (Aligned to the right)
        changeDoctorButton = new JButton("Change Doctor");
        buttonPanel.add(changeDoctorButton);
        topPanel.add(buttonPanel, BorderLayout.EAST);

        // Logout Button (Aligned to the right)
        logoutButton = new JButton("Logout");
        buttonPanel.add(logoutButton);
        topPanel.add(buttonPanel, BorderLayout.EAST);

        frame.add(topPanel, BorderLayout.NORTH);

        String[] columnNames = {"Messages"}; // Only one column for messages
        tableModel = new DefaultTableModel(columnNames, 0); // Start with no rows
        messageDisplay = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(messageDisplay);
        frame.add(scrollPane, BorderLayout.CENTER); // Flexible message display

        visitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                visitListPage visitList = new visitListPage();
                visitList.setupInterface();
                frame.dispose();
            }
        });

        bookingButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                bookingMenuPage bookingMenu = new bookingMenuPage();
                bookingMenu.setupInterface();
                frame.dispose();
            }
        });

        changeDoctorButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                doctorChangePage changeDoctor = new doctorChangePage();
                changeDoctor.setupInterface();
                frame.dispose();
            }
        });

        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new homePage().setupInterface(); // Ensure HomePage exists
                frame.dispose();
            }
        });

        fetchMessage();

        frame.setVisible(true);
    }

    // Method to fetch messages from the database
    private void fetchMessage() {
        String[] messageColumnNames = {"Messages"};
        DefaultTableModel model = new DefaultTableModel(messageColumnNames, 0);
        messageDisplay.setModel(model);

        String url = "jdbc:sqlite:database.db";

        try (Connection connection = DriverManager.getConnection(url)) {
            // Set busy timeout to wait if database is temporarily locked
            Statement timeoutStmt = connection.createStatement();
            timeoutStmt.execute("PRAGMA busy_timeout = 5000");

            // Use prepared statement to safely retrieve messages
            String query = "SELECT Content FROM Messages WHERE Patient_ID = ?";
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setInt(1, GlobalVariables.currentPatientID);
            ResultSet resultSet = statement.executeQuery();

            // Log access to messages
            String logQuery = "INSERT INTO Access_Logs VALUES (?, ?, ?)";
            PreparedStatement logStatement = connection.prepareStatement(logQuery);
            logStatement.setInt(1, GlobalVariables.currentPatientID);
            logStatement.setString(2, "Patient Menu Messages");
            logStatement.setLong(3, (System.currentTimeMillis()));
            logStatement.executeUpdate();

            while (resultSet.next()) {
                String messages = resultSet.getString("Content");
                model.addRow(new Object[]{messages});
            }

            // Close statements explicitly (optional in try-with-resources)
            resultSet.close();
            statement.close();
            logStatement.close();
            timeoutStmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}