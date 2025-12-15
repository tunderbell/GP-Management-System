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
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public class rescheduleBookingPage {
    private JFrame frame;
    private JSpinner dateSpinner;
    private JComboBox timeComboBox;
    private JButton backButton;
    private JButton rescheduleButton;
    private JTable bookingList;
    private String selectedDoctorName;
    private String selectedBookingDate;
    private String selectedBookingTime;
    private String selectedDoctorFirstName;
    private String selectedDoctorLastName;

    public static void main(String[] args) {
        rescheduleBookingPage ui = new rescheduleBookingPage();
        ui.setupInterface(); // Initialize and display the reschedule booking page UI
    }

    void setupInterface() {
        frame = new JFrame("Reschedule Booking");
        frame.setSize(1920, 1080); // Set window size
        frame.setLayout(new GridBagLayout()); // Use GridBagLayout for positioning
        frame.setLocationRelativeTo(null); // Center the window on screen

        GridBagConstraints constraint = new GridBagConstraints();
        constraint.insets = new Insets(5, 5, 5, 5); // Add padding between components

        // Create and add booking list table
        bookingList = new JTable();
        JScrollPane scrollPane = new JScrollPane(bookingList);
        frame.add(scrollPane, constraint);

        bookingList.getTableHeader().setReorderingAllowed(false);

        // Initialize the JSpinner before using it
        dateSpinner = new JSpinner();

        // Set JSpinner to use a date model
        SpinnerDateModel dateModel = new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH);
        dateSpinner.setModel(dateModel);

        // Format the date display
        JSpinner.DateEditor editor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(editor);

        // Position and add the dateSpinner to the frame
        constraint.gridx = 1;
        constraint.gridy = 0; // Adjust the grid position as necessary
        frame.add(dateSpinner, constraint);

        // Create a JComboBox (dropdown menu) with static options
        String[] timeslots = {"09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00"};
        timeComboBox = new JComboBox<>(timeslots);

        // Position and add the JComboBox (dropdown) to the frame
        constraint.gridx = 2; // Place it to the right of the dateSpinner
        constraint.gridy = 0;
        frame.add(timeComboBox, constraint);

        fetchBookingData();

        // Capture selection event from the booking list
        bookingList.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting() && bookingList.getSelectedRow() != -1) {
                    int selectedRow = bookingList.getSelectedRow();
                    selectedDoctorName = (String) bookingList.getValueAt(selectedRow, 0);
                    selectedBookingDate = (String) bookingList.getValueAt(selectedRow, 1);
                    selectedBookingTime = (String) bookingList.getValueAt(selectedRow, 2);
                    String[] nameParts = selectedDoctorName.split(" ", 2); // Split into two parts at the first space

                    selectedDoctorFirstName = nameParts[0]; // First name
                    selectedDoctorLastName = nameParts[1]; // Last name

                    rescheduleButton.setEnabled(true); // Enable only when a row is selected
                }
                else {
                    rescheduleButton.setEnabled(false);
                }
            }
        });

        // Reschedule button
        rescheduleButton = new JButton("Reschedule");
        constraint.gridx = 0;
        constraint.gridy = 2;
        frame.add(rescheduleButton, constraint);
        rescheduleButton.setEnabled(false);
        rescheduleButton.addActionListener(e -> {
            int selectedRow = bookingList.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(frame, "Please select a booking to reschedule.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            confirmBooking(selectedDoctorFirstName, selectedDoctorLastName, selectedBookingDate, selectedBookingTime); // Proceed to reschedule booking when clicked if a row is selected
        });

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
 
    //fetchBookingData method to retrieve booking data from the database
    private void fetchBookingData() {
        String[] columnNames = {"Doctor Name", "Date", "Time",};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        bookingList.setModel(model);

        String url = "jdbc:sqlite:database.db";

        String formattedDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

        int patientID = GlobalVariables.currentPatientID; // Get the logged-in patient's ID

        try (Connection connection = DriverManager.getConnection(url)) {
            String query = """
                SELECT (d.First_Name || ' ' || d.Last_Name) AS "Doctor Name",
                    b.Date, b.Time
                FROM Bookings b
                JOIN Doctor d ON b.Doctor_ID = d.Doctor_ID
                WHERE (b.Date || ' ' || b.Time) >= ?
                AND b.Patient_ID = ?
                ORDER BY b.Date ASC, b.Time ASC"""; // Sort to show nearest upcoming visits first

            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, formattedDate);
            preparedStatement.setInt(2, patientID);
            ResultSet resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                String doctorName = resultSet.getString("Doctor Name");
                String date = resultSet.getString("Date");
                String time = resultSet.getString("Time");
                model.addRow(new Object[]{doctorName, date, time}); // Add data to table
            }
        } catch (SQLException e) {
            e.printStackTrace(); // Print error if database query fails
        }
    }

    //Method to confirm booking rescheduling
    // This method checks if the selected date and time are valid and if the doctor is available
    private void confirmBooking(String firstName, String lastName, String date, String time) {
        // Get the selected date and time from the UI
        Date selectedDate = (Date) dateSpinner.getValue();
        String selectedTime = (String) timeComboBox.getSelectedItem();

        // Convert Date to desired string format (yyyy-MM-dd)
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String formattedDate = dateFormat.format(selectedDate);

        // Check if the selected date and time are the same as the original booking
        if (formattedDate.equals(selectedBookingDate) && selectedTime.equals(selectedBookingTime)) {
            JOptionPane.showMessageDialog(frame, "You have selected the same date and time as the original booking. Please choose a different time.", "Same Booking Time", JOptionPane.WARNING_MESSAGE);
            return; // Exit early without rescheduling
        }

        // Check if the doctor is available for the chosen date and time
        if (isDoctorAvailable(formattedDate, selectedTime)) {
            // If the doctor is available, check if the date is in the past
            if (isDateInThePast(formattedDate, selectedTime)) {
                // Show a message for past date and time
                JOptionPane.showMessageDialog(frame, "You cannot reschedule a booking in the past. Please select a future date and time.", "Invalid Booking Time", JOptionPane.WARNING_MESSAGE);
            } else {
                // Proceed with deleting the old and inserting the new booking into the database
                deleteSelectedBooking(firstName, lastName, date, time);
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

    // Method to delete the selected booking from the database
    private void deleteSelectedBooking(String firstName, String lastName, String date, String time) {
        String url = "jdbc:sqlite:database.db";

        String deleteQuery = """
        DELETE FROM Bookings 
        WHERE Patient_ID = ? 
        AND Doctor_ID = (SELECT Doctor_ID FROM Doctor WHERE First_Name = ? AND Last_Name = ?) 
        AND Date = ? 
        AND Time = ?
    """;

        try (Connection connection = DriverManager.getConnection(url)) {
            PreparedStatement preparedDeleteStatement = connection.prepareStatement(deleteQuery);

            // Get the patient ID from GlobalVariables
            int patientID = GlobalVariables.currentPatientID;

            // Set the parameters for the DELETE query
            preparedDeleteStatement.setInt(1, patientID);
            preparedDeleteStatement.setString(2, firstName);
            preparedDeleteStatement.setString(3, lastName);
            preparedDeleteStatement.setString(4, date);
            preparedDeleteStatement.setString(5, time);

            // Execute the delete query
            int rowsAffected = preparedDeleteStatement.executeUpdate();

            if (rowsAffected > 0) {
                fetchBookingData(); // Refresh booking list
            } else {
                JOptionPane.showMessageDialog(frame, "No matching booking found.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(frame, "An error occurred while deleting the booking.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Method to check if the doctor is available for the selected date and time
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

    // Method to check if the selected date and time are in the past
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

    // Method to insert a new booking into the database
    private void insertBooking(String date, String time) {
        String url = "jdbc:sqlite:database.db";
        String confirmation = "Confirmation: Booking rescheduled for " + date + " at " + time + ".";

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
            logStatement.setString(2, "Rescheduled Booking");
            logStatement.setLong(3, (System.currentTimeMillis()));

            logStatement.executeUpdate();

            // Show a success message
            JOptionPane.showMessageDialog(frame, "Your booking has been rescheduled.", "Booking Rescheduled", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(frame, "An error has occurred while rescheduling your booking. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
