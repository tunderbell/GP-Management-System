package UI;

import org.example.GlobalVariables;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class registerPage extends JFrame {

    private JTextField firstName, lastName, emailAddress, phoneNumber, username;
    private JPasswordField password;
    private JButton registerButton;
    private JButton backButton;

    // Database connection parameters
    private static final String DB_URL = "jdbc:sqlite:database.db";
    private static final String INSERT_QUERY = "INSERT INTO Patient (First_Name, Last_Name, Email, Phone, Username, Password) VALUES (?, ?, ?, ?, ?, ?)";

    public void setupInterface() {
        //Setup page
        setTitle("Patient Registration");
        setSize(1920, 1080);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(8, 2, 10, 10)); // Proper Grid Layout

        //Adding necessary fields
        add(new JLabel("First Name"));
        firstName = new JTextField();
        add(firstName);

        add(new JLabel("Last Name"));
        lastName = new JTextField();
        add(lastName);

        add(new JLabel("Email"));
        emailAddress = new JTextField();
        add(emailAddress);

        add(new JLabel("Phone"));
        phoneNumber = new JTextField();
        add(phoneNumber);

        add(new JLabel("Username"));
        username = new JTextField();
        add(username);

        add(new JLabel("Password"));
        password = new JPasswordField();
        add(password);

        // Register Button
        registerButton = new JButton("Register");
        registerButton.addActionListener(new RegisterAction());
        add(registerButton);


        //back button to return to homepage
        backButton = new JButton("Back");
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                homePage home = new homePage();
                home.setupInterface();
                dispose();
            }
        });
        add(backButton);

        setLocationRelativeTo(null); // Center the window
        setVisible(true);
    }

    private class RegisterAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String fName = firstName.getText().trim();
            String lName = lastName.getText().trim();
            String email = emailAddress.getText().trim();
            String phone = phoneNumber.getText().trim();
            String user = username.getText().trim();
            String pass = new String(password.getPassword()).trim();

            //Check if fields are empty
            if (fName.isEmpty() || lName.isEmpty() || email.isEmpty() || phone.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(null, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            //Insert into database
            try (Connection conn = DriverManager.getConnection(DB_URL);
                 PreparedStatement stmt = conn.prepareStatement(INSERT_QUERY)) {

                stmt.setString(1, fName);
                stmt.setString(2, lName);
                stmt.setString(3, email);
                stmt.setLong(4, Long.parseLong(phone));// Convert phone to Integer--update allows to put longer numbers
                stmt.setString(5, user);
                stmt.setString(6, pass);

                int rowsInserted = stmt.executeUpdate();

                if (rowsInserted > 0) {
                    // Get the generated patient ID (User_ID)
                    try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            GlobalVariables.currentPatientID = generatedKeys.getInt(1);

                            String logQuery = "INSERT INTO Access_Logs VALUES (?, ?, ?)";

                            PreparedStatement logStatement = conn.prepareStatement(logQuery);

                            logStatement.setInt(1, GlobalVariables.currentPatientID);
                            logStatement.setString(2, "Register");
                            logStatement.setLong(3, (System.currentTimeMillis()));

                            logStatement.executeUpdate();
                        }
                    }
                    JOptionPane.showMessageDialog(null, "Registration Successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                }

                doctorListPage doctorList = new doctorListPage();
                doctorList.setupInterface();
                dispose();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Invalid phone number!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }


    public static void main(String[] args) {
        // Load the SQLite JDBC
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "SQLite JDBC Driver not found!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Run UI
        SwingUtilities.invokeLater(registerPage::new);
    }
}