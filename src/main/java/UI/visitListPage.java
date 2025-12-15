package UI;

import org.example.GlobalVariables;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class visitListPage {
    private JFrame frame;
    private JButton backButton;
    private JTable visitList;

    public static void main(String[] args) {
        visitListPage ui = new visitListPage();
        ui.setupInterface(); // Initialize and display the visit list page UI
    }

    void setupInterface() {
        frame = new JFrame("Visit List");
        frame.setSize(1920, 1080); // Set window size
        frame.setLayout(new GridBagLayout()); // Use GridBagLayout for positioning
        frame.setLocationRelativeTo(null); // Center the window on screen

        GridBagConstraints constraint = new GridBagConstraints();
        constraint.insets = new Insets(5, 5, 5, 5); // Add padding between components

        // Create and add doctor list table
        visitList = new JTable();
        JScrollPane scrollPane = new JScrollPane(visitList);
        frame.add(scrollPane, constraint);


        // Back button
        backButton = new JButton("Back");
        constraint.gridx = 1;
        frame.add(backButton, constraint);

        // Navigate back to patient GUI page
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                patientGUIPage patientGUI = new patientGUIPage(); // Open patient GUI page
                patientGUI.setupInterface();
                frame.dispose(); // Close visit list page
            }
        });

        fetchBookingData();

        frame.setVisible(true); // Make the frame visible
    }

    private void fetchBookingData() {
        String[] columnNames = {"Doctor Name", "Date", "Time", "Visit Details", "Prescriptions"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        visitList.setModel(model);

        String url = "jdbc:sqlite:database.db";

        String formattedDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

        int patientID = GlobalVariables.currentPatientID; // Get the logged-in patient's ID

        try (Connection connection = DriverManager.getConnection(url)) {
            String query = """
                SELECT (d.First_Name || ' ' || d.Last_Name) AS "Doctor Name",
                    b.Date, b.Time, b.Visit_Details, b.Prescriptions
                FROM Bookings b
                JOIN Doctor d ON b.Doctor_ID = d.Doctor_ID
                WHERE (b.Date || ' ' || b.Time) <= ?
                AND b.Patient_ID = ?
                ORDER BY b.Date DESC, b.Time DESC"""; // Sort to show most recent past visits first


            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, formattedDate);
            preparedStatement.setInt(2, patientID);
            ResultSet resultSet = preparedStatement.executeQuery();

            String logQuery = "INSERT INTO Access_Logs VALUES (?, ?, ?)";

            PreparedStatement logStatement = connection.prepareStatement(logQuery);

            logStatement.setInt(1, GlobalVariables.currentPatientID);
            logStatement.setString(2, "Visit List");
            logStatement.setLong(3, (System.currentTimeMillis()));

            logStatement.executeUpdate();

            while (resultSet.next()) {
                String doctorName = resultSet.getString("Doctor Name");
                String date = resultSet.getString("Date");
                String time = resultSet.getString("Time");
                String visitDetails = resultSet.getString("Visit_Details");
                String prescriptions = resultSet.getString("Prescriptions");
                model.addRow(new Object[]{doctorName, date, time, visitDetails, prescriptions}); // Add data to table
            }
        } catch (SQLException e) {
            e.printStackTrace(); // Print error if database query fails
        }
    }
}