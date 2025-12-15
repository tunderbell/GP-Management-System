package UI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class homePage {
    private JFrame frame;
    private JButton loginButton;
    private JButton registerButton;

    public static void main(String[] args) {
        homePage ui = new homePage();
        ui.setupInterface(); // Initialize and display the home page UI
    }

    void setupInterface() {
        frame = new JFrame("Home Page");
        frame.setSize(1920, 1080); // Set window size
        frame.setLayout(new GridBagLayout()); // Use GridBagLayout for positioning
        frame.setLocationRelativeTo(null); // Center the window on screen

        // Create and add Login button
        loginButton = new JButton("Login");
        frame.add(loginButton);

        // Create and add Register button
        registerButton = new JButton("Register");
        frame.add(registerButton);

        // Add action listener to Login button
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loginPage login = new loginPage(); // Open login page
                login.setupInterface();
                frame.dispose(); // Close the home page
            }
        });

        // Add action listener to Register button
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registerPage register = new registerPage(); // Open register page
                register.setupInterface();
                frame.dispose(); // Close the home page
            }
        });

        frame.setVisible(true); // Make the frame visible
    }
}