package UI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class bookingMenuPage {
    private JFrame frame;
    private JButton newBookingButton;
    private JButton viewBookingsButton;
    private JButton rescheduleBookingButton;
    private JButton backButton;

    public static void main(String[] args) {
        homePage ui = new homePage();
        ui.setupInterface(); // Initialize and display the home page UI
    }

    void setupInterface() {
        frame = new JFrame("Bookings Menu");
        frame.setSize(1920, 1080); // Set window size
        frame.setLayout(new GridBagLayout()); // Use GridBagLayout for positioning
        frame.setLocationRelativeTo(null); // Center the window on screen

        // Create and add New Booking button
        newBookingButton = new JButton("Schedule Booking");
        frame.add(newBookingButton);

        // Create and add View Bookings button
        viewBookingsButton = new JButton("View Future Bookings");
        frame.add(viewBookingsButton);

        // Create and add Reschedule Booking button
        rescheduleBookingButton = new JButton("Reschedule Booking");
        frame.add(rescheduleBookingButton);

        // Back button
        backButton = new JButton("Back");
        frame.add(backButton);

        // Add action listener to New Booking button
        newBookingButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                newBookingPage newBooking = new newBookingPage(); // Open new booking page
                newBooking.setupInterface();
                frame.dispose(); // Close the booking menu page
            }
        });

        // Add action listener to View Bookings button
        viewBookingsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                viewBookingsPage viewBookings = new viewBookingsPage(); // Open view bookings page
                viewBookings.setupInterface();
                frame.dispose(); // Close the booking menu page
            }
        });

        // Add action listener to Reschedule Booking button
        rescheduleBookingButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                rescheduleBookingPage rescheduleBooking = new rescheduleBookingPage(); // Open view bookings page
                rescheduleBooking.setupInterface();
                frame.dispose(); // Close the booking menu page
            }
        });

        // Navigate back to patient GUI page
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                patientGUIPage patientGUI = new patientGUIPage(); // Open patient GUI page
                patientGUI.setupInterface();
                frame.dispose(); // Close booking menu page
            }
        });

        frame.setVisible(true); // Make the frame visible
    }
}