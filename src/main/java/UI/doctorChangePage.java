package UI;

import org.example.GlobalVariables;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class doctorChangePage {
    private JFrame frame;
    private JButton backButton;
    private JButton changeDoctorButton;
    private JTable doctorList;
    private int selectedDoctorID = -1;
    private String selectedDoctorFirstName;
    private String selectedDoctorLastName;

    public static void main(String[] args) {
        doctorChangePage ui = new doctorChangePage();
        ui.setupInterface(); // Initialize and display the doctor change page UI
    }

    void setupInterface() {
        frame = new JFrame("Change Doctor");
        frame.setSize(1920, 1080); // Set window size
        frame.setLayout(new GridBagLayout()); // Use GridBagLayout for positioning
        frame.setLocationRelativeTo(null); // Center the window on screen

        GridBagConstraints constraint = new GridBagConstraints();
        constraint.insets = new Insets(5, 5, 5, 5); // Add padding between components

        // Create and add doctor list table
        doctorList = new JTable();
        JScrollPane scrollPane = new JScrollPane(doctorList);
        frame.add(scrollPane, constraint);

        fetchDoctorData(); // Load doctor data into the table

        // Change doctor button
        changeDoctorButton = new JButton("Change Doctor");
        frame.add(changeDoctorButton, constraint);
        changeDoctorButton.setEnabled(false); // Disable initially

        // Back button
        backButton = new JButton("Back");
        frame.add(backButton, constraint);

        // Navigate back to patient GUI page
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                patientGUIPage patientGUI = new patientGUIPage(); // Open patient GUI page
                patientGUI.setupInterface();
                frame.dispose(); // Close change doctor page
            }
        });

        // Assign selected doctor to the patient
        changeDoctorButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (selectedDoctorID != -1) {
                    assignDoctorToPatient(selectedDoctorID, selectedDoctorFirstName, selectedDoctorLastName); // Assign selected doctor
                } else {
                    JOptionPane.showMessageDialog(frame, "Please select a doctor from the list.", "No Selection", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        // Capture selection event from the doctor list
        doctorList.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting() && doctorList.getSelectedRow() != -1) {
                    int selectedRow = doctorList.getSelectedRow();
                    String selectedDoctorIDString = (String) doctorList.getValueAt(selectedRow, 0);
                    selectedDoctorFirstName = (String) doctorList.getValueAt(selectedRow, 1);
                    selectedDoctorLastName = (String) doctorList.getValueAt(selectedRow, 2);
                    selectedDoctorID = Integer.parseInt(selectedDoctorIDString); // Store selected doctor ID

                    // Enable the Change Doctor button when a doctor is selected
                    changeDoctorButton.setEnabled(true);
                } else {
                    changeDoctorButton.setEnabled(false);
                }
            }
        });

        frame.setVisible(true); // Make the frame visible
    }

    private void fetchDoctorData() {
        String[] columnNames = {"Doctor ID", "First Name", "Last Name", "Specialisation"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        doctorList.setModel(model);

        String url = "jdbc:sqlite:database.db";

        try (Connection connection = DriverManager.getConnection(url)) {
            // Set busy timeout to avoid database lock errors
            Statement timeoutStmt = connection.createStatement();
            timeoutStmt.execute("PRAGMA busy_timeout = 5000");

            String query = "SELECT Doctor_ID, First_Name, Last_Name, Specialisation FROM Doctor";
            try (PreparedStatement statement = connection.prepareStatement(query);
                 ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    String doctorID = resultSet.getString("Doctor_ID");
                    String firstName = resultSet.getString("First_Name");
                    String lastName = resultSet.getString("Last_Name");
                    String specialisation = resultSet.getString("Specialisation");
                    model.addRow(new Object[]{doctorID, firstName, lastName, specialisation});
                }
            }

            timeoutStmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void assignDoctorToPatient(int doctorId, String firstName, String lastName) {
        String url = "jdbc:sqlite:database.db";
        String confirmation = "Confirmation: New doctor assigned: " + firstName + " " + lastName + ".";

        try (Connection connection = DriverManager.getConnection(url)) {
            String checkQuery = "SELECT Doctor_ID FROM Patient WHERE Patient_ID = ?";
            try (PreparedStatement checkStatement = connection.prepareStatement(checkQuery)) {
                checkStatement.setInt(1, GlobalVariables.currentPatientID);
                try (ResultSet resultSet = checkStatement.executeQuery()) {
                    if (resultSet.next() && resultSet.getInt("Doctor_ID") == doctorId) {
                        JOptionPane.showMessageDialog(frame, "You are already assigned to this doctor.");
                        return;
                    }
                }
            }

            String updateQuery = "UPDATE Patient SET Doctor_ID = ? WHERE Patient_ID = ?";
            try (PreparedStatement preparedUpdateStatement = connection.prepareStatement(updateQuery)) {
                preparedUpdateStatement.setInt(1, doctorId);
                preparedUpdateStatement.setInt(2, GlobalVariables.currentPatientID);
                preparedUpdateStatement.executeUpdate();
            }

            String insertQuery = "INSERT INTO Messages (Patient_ID, Doctor_ID, Content) VALUES(?, ?, ?)";
            try (PreparedStatement preparedInsertStatement = connection.prepareStatement(insertQuery)) {
                preparedInsertStatement.setInt(1, GlobalVariables.currentPatientID);
                preparedInsertStatement.setInt(2, doctorId);
                preparedInsertStatement.setString(3, confirmation);
                preparedInsertStatement.executeUpdate();
            }

            String logQuery = "INSERT INTO Access_Logs VALUES (?, ?, ?)";
            try (PreparedStatement logStatement = connection.prepareStatement(logQuery)) {
                logStatement.setInt(1, GlobalVariables.currentPatientID);
                logStatement.setString(2, "Doctor Changed");
                logStatement.setLong(3, System.currentTimeMillis());
                logStatement.executeUpdate();
            }

            JOptionPane.showMessageDialog(frame, "Doctor changed successfully!");
            GlobalVariables.currentDoctorID = doctorId;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Move this outside the try block to ensure DB is fully closed
        patientGUIPage patient = new patientGUIPage();
        patient.setupInterface();
        frame.dispose();
    }
}
