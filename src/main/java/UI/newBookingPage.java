package UI;

import org.example.GlobalVariables;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;

public class newBookingPage {
    private JFrame frame;
    private JSpinner dateSpinner;
    private JPanel mainPanel;
    private JComboBox timeComboBox;
    private JButton confirmBookingButton;
    private JButton backButton;

    public static void main(String[] args) {
        newBookingPage ui = new newBookingPage();
        ui.setupInterface(); // Initialize and display the new booking page UI
    }

    void setupInterface() {
        frame = new JFrame("New Booking");
        frame.setSize(1920, 1080); // Set window size
        frame.setLayout(new GridBagLayout()); // Use GridBagLayout for positioning
        frame.setLocationRelativeTo(null); // Center the window on screen

        GridBagConstraints constraint = new GridBagConstraints();
        constraint.insets = new Insets(5, 5, 5, 5); // Add padding between components

        // Initialize the JSpinner before using it
        dateSpinner = new JSpinner();

        // Set JSpinner to use a date model
        SpinnerDateModel dateModel = new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH);
        dateSpinner.setModel(dateModel);

        // Format the date display
        JSpinner.DateEditor editor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(editor);

        // Position and add the dateSpinner to the frame
        constraint.gridx = 0;
        constraint.gridy = 0; // Adjust the grid position as necessary
        frame.add(dateSpinner, constraint);

        // Create a JComboBox (dropdown menu) with static options
        String[] timeslots = {"09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00"};
        timeComboBox = new JComboBox<>(timeslots);

        // Position and add the JComboBox (dropdown) to the frame
        constraint.gridx = 1; // Place it to the right of the dateSpinner
        constraint.gridy = 0;
        frame.add(timeComboBox, constraint);

        // Confirm Booking button
        confirmBookingButton = new JButton("Confirm Booking");
        constraint.gridx = 0;
        constraint.gridy = 2;
        frame.add(confirmBookingButton, constraint);
        confirmBookingButton.addActionListener(e -> confirmBooking()); // Confirm booking when clicked

        // Back button
        backButton = new JButton("Back");
        constraint.gridx = 1;
        frame.add(backButton, constraint);

        // Navigate back to booking menu page
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                bookingMenuPage bookingMenu = new bookingMenuPage();
                bookingMenu.setupInterface();
                frame.dispose();
            }
        });

        frame.setVisible(true); // Make the frame visible
    }

    private void confirmBooking() {
        // Get the selected date and time from the UI
        Date selectedDate = (Date) dateSpinner.getValue();
        String selectedTime = (String) timeComboBox.getSelectedItem();

        // Convert Date to desired string format (yyyy-MM-dd)
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String formattedDate = dateFormat.format(selectedDate);

        // Check if the doctor is available for the chosen date and time
        if (isDoctorAvailable(formattedDate, selectedTime)) {
            // If the doctor is available, check if the date is in the past
            if (isDateInThePast(formattedDate, selectedTime)) {
                // Show a message for past date and time
                JOptionPane.showMessageDialog(frame, "You cannot make a booking in the past. Please select a future date and time.", "Invalid Booking Time", JOptionPane.WARNING_MESSAGE);
            } else {
                // Proceed with inserting the booking into the database
                insertBooking(formattedDate, selectedTime);
                // After booking, navigate to the patient page
                patientGUIPage patient = new patientGUIPage();
                patient.setupInterface();
                frame.dispose(); // Close new booking page
            }
        } else {
            // If the doctor is not available, show a warning message
            JOptionPane.showMessageDialog(frame, "The doctor is not available for the chosen date and time. Please choose another timeslot.", "Doctor Unavailable", JOptionPane.WARNING_MESSAGE);
        }
    }

    private boolean isDateInThePast(String date, String time) {
        String dateTimeString = date + " " + time;
        SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        Date selectedDateTime;

        try {
            selectedDateTime = dateTimeFormat.parse(dateTimeString);
            Date currentDateTime = new Date();

            // Return true if the selected time is in the past
            return selectedDateTime.before(currentDateTime);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "An error occurred while processing the selected date and time.", "Error", JOptionPane.ERROR_MESSAGE);
            return true; // Assume the date is invalid if there's an error
        }
    }

    private boolean isDoctorAvailable(String date, String time) {
        String url = "jdbc:sqlite:database.db";
        String query = "SELECT COUNT(*) FROM Bookings WHERE Doctor_ID = ? AND Date = ? AND Time = ?";

        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement ps = conn.prepareStatement(query)) {

            // Get the current doctor ID from GlobalVariables
            ps.setInt(1, GlobalVariables.currentDoctorID);
            ps.setString(2, date);
            ps.setString(3, time);

            try (ResultSet rs = ps.executeQuery()) {
                // If count is 0 then statement equates to true and returns that
                // If count is greater than 0, the doctor is already booked at the selected time, returning false
                return rs.getInt(1) == 0;
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false; // If there is an error with the database query, assume the doctor is not available
    }

    private void insertBooking(String date, String time) {
        String url = "jdbc:sqlite:database.db";
        String confirmation = "Confirmation: Booking made for " + date + " at " + time + ".";

        String insertQuery = "INSERT INTO Bookings (Patient_ID, Doctor_ID, Date, Time) VALUES (?, ?, ?, ?)";
        String confirmationQuery = "INSERT INTO Messages (Patient_ID, Doctor_ID, Content) VALUES(?, ?, ?)";

        try (Connection connection = DriverManager.getConnection(url)) {
            PreparedStatement preparedInsertStatement = connection.prepareStatement(insertQuery);
            PreparedStatement preparedConfirmationStatement = connection.prepareStatement(confirmationQuery);

            // Get the patient ID from GlobalVariables
            int patientID = GlobalVariables.currentPatientID;

            // Get the doctor ID from GlobalVariables
            int doctorID = GlobalVariables.currentDoctorID;

            // Set the parameters for the SQL query
            preparedInsertStatement.setInt(1, patientID);
            preparedInsertStatement.setInt(2, doctorID);
            preparedInsertStatement.setString(3, date);
            preparedInsertStatement.setString(4, time);

            preparedConfirmationStatement.setInt(1, patientID);
            preparedConfirmationStatement.setInt(2, doctorID);
            preparedConfirmationStatement.setString(3, confirmation);

            // Execute the query to insert the booking into the database
            preparedInsertStatement.executeUpdate();
            preparedConfirmationStatement.executeUpdate();

            String logQuery = "INSERT INTO Access_Logs VALUES (?, ?, ?)";

            PreparedStatement logStatement = connection.prepareStatement(logQuery);

            logStatement.setInt(1, GlobalVariables.currentPatientID);
            logStatement.setString(2, "New Booking");
            logStatement.setLong(3, (System.currentTimeMillis()));

            logStatement.executeUpdate();

            // Show a success message
            JOptionPane.showMessageDialog(frame, "Your booking has been confirmed.", "Booking Confirmed", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(frame, "An error occurred while confirming your booking. Please try again later.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}