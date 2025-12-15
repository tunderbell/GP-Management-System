package UI;

import org.example.GlobalVariables;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.*;

public class loginPage {
    private JFrame frame;
    private JLabel usernameLabel;
    private JLabel passwordLabel;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton backButton;

    public static void main(String[] args) {
        loginPage ui = new loginPage();
        ui.setupInterface(); // Initialize and display the login page UI
    }

    void setupInterface() {
        frame = new JFrame("Patient Login");
        frame.setSize(1920, 1080); // Set window size
        frame.setLayout(new GridBagLayout()); // Use GridBagLayout for positioning
        frame.setLocationRelativeTo(null); // Center the window on screen

        GridBagConstraints constraint = new GridBagConstraints();
        constraint.insets = new Insets(5, 5, 5, 5); // Add padding between components

        // Username label
        usernameLabel = new JLabel("Username:");
        constraint.gridx = 0;
        constraint.gridy = 0;
        frame.add(usernameLabel, constraint);

        // Username text field
        usernameField = new JTextField(10);
        constraint.gridx = 1;
        frame.add(usernameField, constraint);

        // Password label
        passwordLabel = new JLabel("Password:");
        constraint.gridx = 0;
        constraint.gridy = 1;
        frame.add(passwordLabel, constraint);

        // Password field
        passwordField = new JPasswordField(10);
        constraint.gridx = 1;
        frame.add(passwordField, constraint);

        // Login button
        loginButton = new JButton("Login");
        constraint.gridx = 0;
        constraint.gridy = 2;
        frame.add(loginButton, constraint);
        loginButton.addActionListener(e -> authenticateUser()); // Authenticate user when clicked

        // Back button
        backButton = new JButton("Back");
        constraint.gridx = 1;
        frame.add(backButton, constraint);

        // Navigate back to home page
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                homePage home = new homePage(); // Open home page
                home.setupInterface();
                frame.dispose(); // Close login page
            }
        });

        frame.setVisible(true); // Make the frame visible
    }

    // Authenticate user credentials
    private void authenticateUser() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword()); // Secure way to get password

        if (validateCredentials(username, password)) { // If valid patient ID is returned
            JOptionPane.showMessageDialog(frame, "Login Successful!");
            patientGUIPage patient = new patientGUIPage(); // Open patient GUI page
            patient.setupInterface();
            frame.dispose(); // Close login page
        } else {
            JOptionPane.showMessageDialog(frame, "Invalid Username or Password.");
        }
    }

    // Validate user credentials against the database
    private boolean validateCredentials(String username, String password) {
        String url = "jdbc:sqlite:database.db";
        String query = "SELECT * FROM Patient WHERE username = ? AND password = ?";

        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    GlobalVariables.currentPatientID = rs.getInt("Patient_ID"); // Return the patient ID
                    GlobalVariables.currentDoctorID = rs.getInt("Doctor_ID"); // Return the doctor ID

                    String logQuery = "INSERT INTO Access_Logs VALUES (?, ?, ?)";

                    PreparedStatement logStatement = conn.prepareStatement(logQuery);

                    logStatement.setInt(1, GlobalVariables.currentPatientID);
                    logStatement.setString(2, "Login");
                    logStatement.setLong(3, (System.currentTimeMillis()));

                    logStatement.executeUpdate();

                    return true;
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace(); // Print exception if database query fails
        }
        return false; // Return false if authentication fails
    }
}