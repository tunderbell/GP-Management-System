package UI;

import org.example.GlobalVariables;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public class viewBookingsPage {
    private JFrame frame;
    private JSpinner dateSpinner;
    private JButton backButton;
    private JButton loadButton;
    private JTable bookingList;

    public static void main(String[] args) {
        viewBookingsPage ui = new viewBookingsPage();
        ui.setupInterface(); // Initialize and display the view bookings page UI
    }

    void setupInterface() {
        frame = new JFrame("View Bookings");
        frame.setSize(1920, 1080); // Set window size
        frame.setLayout(new GridBagLayout()); // Use GridBagLayout for positioning
        frame.setLocationRelativeTo(null); // Center the window on screen

        GridBagConstraints constraint = new GridBagConstraints();
        constraint.insets = new Insets(5, 5, 5, 5); // Add padding between components

        // Create and add booking list table
        bookingList = new JTable();
        String[] columnNames = {"Doctor Name", "Date", "Time"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        bookingList = new JTable(model);

        bookingList.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(bookingList);
        frame.add(scrollPane, constraint);
        bookingList.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                JOptionPane.showMessageDialog(null, bookingList.getValueAt(bookingList.rowAtPoint(e.getPoint()), bookingList.columnAtPoint(e.getPoint())));
            }
        });

        // Initialize the JSpinner before using it
        dateSpinner = new JSpinner();

        // Set JSpinner to use a date model
        SpinnerDateModel dateModel = new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH);
        dateSpinner.setModel(dateModel);

        // Format the date display
        JSpinner.DateEditor editor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM");
        dateSpinner.setEditor(editor);


        // Add the dateSpinner to the frame
        frame.add(dateSpinner, constraint);

        // Load button
        loadButton = new JButton("Load");
        constraint.gridx = 0;
        constraint.gridy = 2;
        frame.add(loadButton, constraint);
        loadButton.addActionListener(e -> fetchBookingData()); // Load bookings when clicked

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
        String[] columnNames = {"Doctor Name", "Date", "Time"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        bookingList.setModel(model);

        String url = "jdbc:sqlite:database.db";

        Date selectedDate = (Date) dateSpinner.getValue();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM");
        String formattedDate = dateFormat.format(selectedDate);
        String formattedCurrentDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

        int patientID = GlobalVariables.currentPatientID; // Get the logged-in patient's ID

        try (Connection connection = DriverManager.getConnection(url)) {
            String query = """
                SELECT (d.First_Name || ' ' || d.Last_Name) AS "Doctor Name",
                    b.Date, b.Time
                FROM Bookings b
                JOIN Doctor d ON b.Doctor_ID = d.Doctor_ID
                WHERE strftime('%Y-%m', b.Date) = ?
                AND (b.Date || ' ' || b.Time) >= ?
                AND b.Patient_ID = ?
                ORDER BY b.Date ASC, b.Time ASC"""; // Sort to show nearest upcoming visits first

            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, formattedDate);
            preparedStatement.setString(2, formattedCurrentDate);
            preparedStatement.setInt(3, patientID);
            ResultSet resultSet = preparedStatement.executeQuery();

            String logQuery = "INSERT INTO Access_Logs VALUES (?, ?, ?)";

            PreparedStatement logStatement = connection.prepareStatement(logQuery);

            logStatement.setInt(1, GlobalVariables.currentPatientID);
            logStatement.setString(2, "View Bookings");
            logStatement.setLong(3, (System.currentTimeMillis()));

            logStatement.executeUpdate();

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
}