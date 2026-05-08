package org.example;  // this file lives in org/example folder

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import java.util.ArrayList;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
public class loginController {

    // matching the fx:id we set in Scene Builder with fxml elements:
    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    //  store the users from the text file
    private ArrayList<User> userList = new ArrayList<>();

    @FXML
    public void initialize() {
        // This runs automatically when the FXML is loaded
        File file = new File("users.txt");
        try (Scanner reader = new Scanner(file)) {
            while (reader.hasNextLine()) {
                String[] parts = reader.nextLine().trim().split("\\s+");
                if (parts.length == 2) {
                    // Try to create a User (this uses your validation logic)
                    try {
                        userList.add(new User(parts[0], parts[1]));
                    } catch (IllegalArgumentException e) {
                        System.err.println("Skipping invalid user in file: " + e.getMessage());
                    }
                }
            }
            System.out.println("Controller loaded " + userList.size() + " users.");
        } catch (FileNotFoundException e) {
            errorLabel.setText("Critical Error: users.txt not found!");
        }
    }

    private void recordActivity(String username, String result) {
        // This creates/appends to a file named log.txt in your project folder
        try (FileWriter fw = new FileWriter("log.txt", true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {

            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
            String now = dtf.format(LocalDateTime.now());

            out.println(now + " - User: " + username + " - Attempt Result: " + result);
        } catch (IOException e) {
            System.err.println("Logging failed: " + e.getMessage());
        }
    }

    // comparing what the user typed into the GUI fields with the list of users in the array:
    @FXML
    void onLoginButtonClick(ActionEvent event) {
        // 1. Get the text currently typed in the boxes
        String typedUser = usernameField.getText();
        String typedPass = passwordField.getText();

        boolean isMatch = false;

        // 2. Search the ArrayList for a match
        for (User u : userList) {
            // We use .equals() for Strings, not ==
            if (u.getUsername().equals(typedUser) && u.getPassword().equals(typedPass)) {
                isMatch = true;
                break; // We found them, no need to keep looking
            }
        }

        // 3. Update the UI based on the result
        if (isMatch) {
            recordActivity(typedUser, "SUCCESS"); // LOG SUCCESS
            errorLabel.setText("");
            showWelcomeScreen(event); // We will write this next
        } else {
            recordActivity(typedUser, "FAILURE"); // LOG FAILURE
            errorLabel.setText("Username or Password do not match! Please try again.");
        }
    }
    private void writeToLog(String username, String status) {
        // We use 'true' to append to the file instead of overwriting it
        try (FileWriter fw = new FileWriter("log.txt", true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {

            String timeStamp = new java.util.Date().toString();
            out.println(timeStamp + " - User: " + username + " - Status: " + status);

        } catch (IOException e) {
            System.err.println("Could not write to log file.");
        }
    }

    private void showWelcomeScreen(ActionEvent event) {
        try {
            Parent welcomeView = FXMLLoader.load(getClass().getResource("/welcome.fxml"));
            javafx.stage.Stage stage = (javafx.stage.Stage)((javafx.scene.Node)event.getSource()).getScene().getWindow();

            // 1. Set the initial opacity to 0 (invisible)
            welcomeView.setOpacity(0);

            // 2. Put the new scene on the stage
            stage.setScene(new javafx.scene.Scene(welcomeView));
            stage.show();

            // 3. Create a Fade Transition (lasts for 1 second)
            javafx.animation.FadeTransition fadeIn = new javafx.animation.FadeTransition(javafx.util.Duration.seconds(1), welcomeView);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);
            fadeIn.play();

        } catch (IOException e) {
            errorLabel.setText("Error loading welcome screen.");
            e.printStackTrace();
        }
    }

    @FXML
    void onLogoutButtonClick(ActionEvent event) {
        try {
            Parent loginView = FXMLLoader.load(getClass().getResource("/login.fxml"));
            javafx.stage.Stage stage = (javafx.stage.Stage)((javafx.scene.Node)event.getSource()).getScene().getWindow();

            loginView.setOpacity(0); // Start invisible
            stage.setScene(new javafx.scene.Scene(loginView));

            javafx.animation.FadeTransition fadeIn = new javafx.animation.FadeTransition(javafx.util.Duration.seconds(1), loginView);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);
            fadeIn.play();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}