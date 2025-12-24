import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import java.util.*;

public class CustomerPersonaBuilder {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String uri = "mongodb://localhost:27017";
        MongoClient mongoClient = MongoClients.create(uri);
        MongoDatabase database = mongoClient.getDatabase("marketing");
        MongoCollection<Document> collection = database.getCollection("customers");

        System.out.println("---- Customer Persona Builder ----");

        while (true) {
            System.out.println("\n1. Add Customer");
            System.out.println("2. Generate Persona");
            System.out.println("3. View All Personas");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            if (choice == 1) {
                System.out.print("Enter customer name: ");
                String name = sc.nextLine();
                System.out.print("Enter age: ");
                int age = sc.nextInt();
                sc.nextLine();
                System.out.print("Enter gender (Male/Female/Other): ");
                String gender = sc.nextLine();
                System.out.print("Enter location: ");
                String location = sc.nextLine();
                System.out.print("Enter interests (comma-separated): ");
                String interests = sc.nextLine();
                System.out.print("Enter average monthly spending: ");
                double spending = sc.nextDouble();
                sc.nextLine();

                String personaCategory = categorizePersona(age, spending);

                Document doc = new Document("name", name)
                        .append("age", age)
                        .append("gender", gender)
                        .append("location", location)
                        .append("interests", Arrays.asList(interests.split(",")))
                        .append("spending", spending)
                        .append("personaCategory", personaCategory);

                collection.insertOne(doc);
                System.out.println("Customer added successfully!\n");
            }

            else if (choice == 2) {
                System.out.print("Enter customer name to generate persona: ");
                String name = sc.nextLine();
                Document customer = collection.find(new Document("name", name)).first();
                if (customer == null) {
                    System.out.println("Customer not found.\n");
                } else {
                    displayPersona(customer);
                }
            }

            else if (choice == 3) {
                for (Document doc : collection.find()) {
                    displayPersona(doc);
                }
            }

            else if (choice == 4) {
                System.out.println("Exiting...");
                mongoClient.close();
                break;
            }

            else {
                System.out.println("Invalid choice. Try again.\n");
            }
        }
    }

    // Function to categorize customers based on age & spending
    private static String categorizePersona(int age, double spending) {
        if (age < 25 && spending < 1000) return "Budget-Conscious Youth";
        else if (age < 25 && spending >= 1000) return "Trendy Young Spender";
        else if (age >= 25 && age < 45 && spending < 3000) return "Working Professional";
        else if (age >= 25 && age < 45 && spending >= 3000) return "Affluent Professional";
        else if (age >= 45 && spending < 2000) return "Practical Saver";
        else return "Luxury Enthusiast";
    }

    // Function to display customer persona
    private static void displayPersona(Document doc) {
        System.out.println("\n--- Customer Persona ---");
        System.out.println("Name: " + doc.getString("name"));
        System.out.println("Age: " + doc.getInteger("age"));
        System.out.println("Gender: " + doc.getString("gender"));
        System.out.println("Location: " + doc.getString("location"));
        System.out.println("Interests: " + doc.getList("interests", String.class));
        System.out.println("Spending: $" + doc.getDouble("spending"));
        System.out.println("Persona Category: " + doc.getString("personaCategory"));
        System.out.println("----------------------------");
    }
}
