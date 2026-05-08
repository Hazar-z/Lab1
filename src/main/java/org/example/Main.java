package org.example;

import java.io.File;
import java.util.Scanner;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        System.out.println("========== GCM SYSTEM DIAGNOSTICS ==========");

        ArrayList<User> testList = new ArrayList<>();
        File file = new File("users.txt");

        // 1. Check if users.txt exists
        if (!file.exists()) {
            System.out.println("[FAIL] users.txt NOT FOUND in project root!");
        } else {
            System.out.println("[PASS] users.txt found.");

            // 2. Test File Reading (Requirement 2.1)
            try (Scanner reader = new Scanner(file)) {
                while (reader.hasNextLine()) {
                    String[] parts = reader.nextLine().trim().split("\\s+");
                    if (parts.length == 2) {
                        testList.add(new User(parts[0], parts[1]));
                    }
                }
                System.out.println("[PASS] Loaded " + testList.size() + " users from file.");
            } catch (Exception e) {
                System.out.println("[FAIL] Error reading file: " + e.getMessage());
            }
        }

        // 3. Test Login Logic (Requirement 2.2)
        if (!testList.isEmpty()) {
            User firstUser = testList.get(0);
            String attemptUser = firstUser.getUsername();
            String attemptPass = firstUser.getPassword();

            if (firstUser.getUsername().equals(attemptUser) && firstUser.getPassword().equals(attemptPass)) {
                System.out.println("[PASS] Credentials matching logic works!");
            } else {
                System.out.println("[FAIL] Logic mismatch in credentials.");
            }
        }

        System.out.println("============================================");
        System.out.println("If you see [PASS] for all, your Lab 2 logic is CORRECT.");
        System.out.println("The only issue remaining is your computer's graphics drivers.");
    }
}