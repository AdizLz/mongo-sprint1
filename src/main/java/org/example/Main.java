/**
 * Main.java
 *
 * Project: Non-Relational-DB-Challenge (MongoDB)
 * Version: 1.0.3
 * Date: 2025-10-07
 *
 * Description:
 * This program serves as a Console-based client to insert restaurant documents
 * into the 'Restaurantes' collection of the 'Challenge4' MongoDB database.
 * The code has been refactored for clarity, separating the UI input logic
 * from the core database operations.
 *
 * Versioning Guidelines (X.X.X):
 * 1 (Major Version): Initial stable release of the NoSQL database environment.
 * 0 (New Features): No new programming features; focuses solely on configuration and scripts.
 * 3 (Revisions): Code refactoring for modularity and clarity.
 */
package org.example;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

   
    public static void main(String[] args) {
        String mongoUri = "mongodb://localhost:27017";
        Scanner consoleReader = new Scanner(System.in);
        List<Document> restaurantDocuments = new ArrayList<>();

        // The try-with-resources block ensures that the MongoDB client shuts down gracefully
        try (MongoClient mongoClient = MongoClients.create(mongoUri)) {

            // data entry
            while (shouldContinue(consoleReader)) {
                Document newRestaurant = readRestaurantData(consoleReader);
                restaurantDocuments.add(newRestaurant);
            }

            // 2. Insertion and verification
            if (!restaurantDocuments.isEmpty()) {
                insertData(mongoClient, restaurantDocuments);
            } else {
                System.out.println("No data was entered. Closing application.");
            }

        } catch (Exception e) {
            System.err.println("Database Error: Could not connect or insert data. Details: " + e.getMessage());
        } finally {
            consoleReader.close();
        }
    }

    private static Document readRestaurantData(Scanner reader) {
        System.out.println("\n--- Entering New Restaurant Details ---");

        System.out.print("Restaurant Name: ");
        String name = reader.nextLine();

        System.out.print("Rating (e.g., 4.0): ");
        double rating = Double.parseDouble(reader.nextLine());

        System.out.print("Review Text: ");
        String review = reader.nextLine();

        System.out.print("Service Date (YYYY-MM-DD): ");
        String date = reader.nextLine();

        // Sub-Document creation for Address
        System.out.print("Building Number: ");
        String building = reader.nextLine();

        System.out.print("Street Name: ");
        String street = reader.nextLine();

        System.out.print("Postal Code: ");
        String postalCode = reader.nextLine();

        Document addressSubDocument = new Document("building", building)
                .append("street", street)
                .append("postalCode", postalCode);

        // Document creation using a BSON structure approach
        return new Document("restaurantName", name)
                .append("customerRating", rating)
                .append("customerReview", review)
                .append("serviceDate", date)
                .append("locationAddress", addressSubDocument);
    }

    /**
     * Asks the user if they want to continue the data entry loop.
     */
    private static boolean shouldContinue(Scanner reader) {
        System.out.println("-------------------------------------");
        System.out.println("Do you want to add another restaurant?");
        System.out.println("1 - Yes, add more");
        System.out.println("2 - No, finish and save");

        try {
            int choice = Integer.parseInt(reader.nextLine());
            return choice == 1;
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Assuming 'No, finish and save'.");
            return false;
        }
    }

    /**
     * Connect to the database, insert documents, and display the content.
     * @param client El cliente de MongoDB ya conectado.
     * @param documentsToInsert La lista de documentos a guardar.
     */
    private static void insertData(MongoClient client, List<Document> documentsToInsert) {
        MongoDatabase challengeDB = client.getDatabase("Challenge4");
        MongoCollection<Document> restaurantCollection = challengeDB.getCollection("Restaurantes");

        // Insercion
        restaurantCollection.insertMany(documentsToInsert);
        System.out.println("\nSUCCESS: " + documentsToInsert.size() + " new records added successfully.");

        // Verification deployment
        System.out.println("\n--- Current Contents of the 'Restaurantes' collection ---");
        for (Document doc : restaurantCollection.find()) {
            System.out.println(doc.toJson());
        }
    }
}
