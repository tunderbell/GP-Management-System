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

public class doctorListPage {
    private JFrame frame;
    private JButton backButton;
    private JButton chooseDoctorButton;
    private JTable doctorList;
    private int selectedDoctorID;
    private String selectedDoctorFirstName;
    private String selectedDoctorLastName;

    public static void main(String[] args) {
        doctorListPage ui = new doctorListPage();
        ui.setupInterface(); // Initialize and display the doctor list page UI
    }

    void setupInterface() {
        frame = new JFrame("New Doctor");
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
        doctorList.getTableHeader().setReorderingAllowed(false);

        // Assign doctor button
        chooseDoctorButton = new JButton("Assign Doctor");
        frame.add(chooseDoctorButton, constraint);
        chooseDoctorButton.setEnabled(false); // Disable initially

        // Back button
        backButton = new JButton("Back");
        frame.add(backButton, constraint);

        // Navigate back to register page
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registerPage register = new registerPage(); // Open register page
                register.setupInterface();
                frame.dispose(); // Close doctor list page
            }
        });

        // Assign selected doctor to the patient
        chooseDoctorButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (selectedDoctorID != -1) {
                    assignDoctorToPatient(selectedDoctorID, selectedDoctorFirstName, selectedDoctorLastName); // Assign selected doctor
                } else {
                    JOptionPane.showMessageDialog(frame, "Please select a doctor from the list.");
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
                    chooseDoctorButton.setEnabled(true);
                }
                else {
                    chooseDoctorButton.setEnabled(false);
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
            String query = "SELECT Doctor_ID, First_Name, Last_Name, Specialisation FROM Doctor";
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(query);

            while (resultSet.next()) {
                String doctorID = resultSet.getString("Doctor_ID");
                String firstName = resultSet.getString("First_Name");
                String lastName = resultSet.getString("Last_Name");
                String specialisation = resultSet.getString("Specialisation");
                model.addRow(new Object[]{doctorID, firstName, lastName, specialisation}); // Add data to table
            }
        } catch (SQLException e) {
            e.printStackTrace(); // Print error if database query fails
        }
    }

    private void assignDoctorToPatient(int doctorId, String firstName, String lastName) {
        String url = "jdbc:sqlite:database.db";
        String confirmation = "Confirmation: New doctor assigned: " + firstName + " " + lastName + ".";

        try (Connection connection = DriverManager.getConnection(url)) {
            String updateQuery = "UPDATE Patient SET Doctor_ID = ? WHERE Patient_ID = ?";
            String insertQuery = "INSERT INTO Messages (Patient_ID, Doctor_ID, Content) VALUES(?, ?, ?)";

            PreparedStatement preparedUpdateStatement = connection.prepareStatement(updateQuery);
            PreparedStatement preparedInsertStatement = connection.prepareStatement(insertQuery);

            preparedUpdateStatement.setInt(1, doctorId);
            preparedUpdateStatement.setInt(2, GlobalVariables.currentPatientID);
            preparedInsertStatement.setInt(1, GlobalVariables.currentPatientID);
            preparedInsertStatement.setInt(2, doctorId);
            preparedInsertStatement.setString(3, confirmation);

            preparedInsertStatement.executeUpdate(); // Insert confirmation message
            int rowsUpdated = preparedUpdateStatement.executeUpdate(); // Update patient's doctor ID

            String logQuery = "INSERT INTO Access_Logs VALUES (?, ?, ?)";

            PreparedStatement logStatement = connection.prepareStatement(logQuery);

            logStatement.setInt(1, GlobalVariables.currentPatientID);
            logStatement.setString(2, "Doctor Chosen");
            logStatement.setLong(3, (System.currentTimeMillis()));

            logStatement.executeUpdate();

            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(frame, "Doctor assigned successfully!");
                GlobalVariables.currentDoctorID = doctorId;
            } else {
                JOptionPane.showMessageDialog(frame, "Failed to assign doctor.");
            }

            patientGUIPage patient = new patientGUIPage(); // Open patient page
            patient.setupInterface();
            frame.dispose(); // Close doctor list page
        } catch (SQLException e) {
            e.printStackTrace(); // Print error if database update fails
        }
    }
}