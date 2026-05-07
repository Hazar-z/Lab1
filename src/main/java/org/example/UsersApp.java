package org.example;

import java.io.File; // Tool for finding files from our own disk
import java.io.FileNotFoundException;   //exceptions
import java.util.ArrayList;  // a 'dynamic' array that can grow or shrink in size
import java.util.Collections;  // a utility class with built-in algorithms like sorting.
import java.util.Scanner;  //Tool for reading text from a file or keyboard

public class UsersApp {
    public static void main(String[] args) {
        ArrayList<User> users = new ArrayList<>(); //array that holds User obj.
        File file = new File("users.txt");  //pointing to our own text file (locates it).

        //try-catch exceptions:
        try (Scanner reader = new Scanner(file)) {
            while (reader.hasNextLine()) {    //is there another line of text waiting?
                String line = reader.nextLine();        // grabs entire line of text and saves it as a String
                String trimmed = line.trim();          // removes invisible spaces

                // condition to check if the line has zero characters and skips the loop
                if (trimmed.isEmpty()) {
                    continue;
                }

                String[] parts = trimmed.split("\\s+");  //breaks the string into pieces wherever it finds spaces.

                if (parts.length != 2) {
                    System.out.println(line);
                    System.out.println("Please enter a valid Email as username");
                    continue;
                }
                // store the piece into and array where parts[0]=email and parts[1]=password.
                String username = parts[0];
                String password = parts[1];

                // Calling constructor of User.java. if User class throws and error this block catches it
                try {
                    User user = new User(username, password);
                    users.add(user);
                } catch (IllegalArgumentException e) {
                    System.err.println(line);             // prints the line to the Terminal
                    System.err.println(e.getMessage());   // prints the error to the Terminal
                }
            }

            //  This organizes the list. it uses compareTo logic (override)
            Collections.sort(users);

            // create and 'out.txt' file to fill the sorted users.
            try (java.io.FileWriter writer = new java.io.FileWriter("out.txt")) {
                for (User user : users) {
                    writer.write(user.toString() + "\n");
                }
            } catch (java.io.IOException e) {
                System.err.println("Could not write to out.txt");
            }

        } catch (FileNotFoundException e) {   // exception if the File object can't fine the file on the computer.
        }
    }
}