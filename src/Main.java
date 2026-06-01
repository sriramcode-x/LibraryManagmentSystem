import main.java.com.library.Observer.LibraryEvent;
import main.java.com.library.model.*;
import main.java.com.library.services.LibrarySystem;
import main.java.com.library.services.RecommendationService;

import java.util.List;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        System.out.println();
        System.out.println("Library Management System ");
        System.out.println();
        LibrarySystem library = new LibrarySystem();

        // Multi-Branch Setup
        section("1. Setting Up Library Branches");
        Branch central  = library.createBranch("BR01", "Central Library", "123 White House");
        Branch keralaBranch = library.createBranch("BR02", "Kerala Branch", "456 TVM #23");
        System.out.println("Created: " + central);
        System.out.println("Created: " + keralaBranch);

        // Add Books
        section("2. Adding Books to Inventory");
        Book b1 = library.addBook("9780132350884", "Clean Code", "Robert C. Martin", 2008, "Technology");
        Book b2 = library.addBook("9780201633610", "Design Patterns", "Gang of Four", 1994, "Technology");
        Book b3 = library.addBook("9780135957059", "The Pragmatic Programmer", "David Thomas", 2019, "Technology");
        Book b4 = library.addBook("9780061965784", "Sapiens", "Yuval Noah Harari", 2011, "History");
        Book b5 = library.addBook("9780743273565", "The Great Gatsby", "F. Scott Fitzgerald", 1925, "Fiction");
        Book b6 = library.addBook("9780062316097", "The Alchemist", "Paulo Coelho", 1988, "Fiction");

        // Assign books to branches
        library.addBookToBranch("BR01", b1);
        library.addBookToBranch("BR01", b2);
        library.addBookToBranch("BR01", b3);
        library.addBookToBranch("BR01", b4);
        library.addBookToBranch("BR02", b5);
        library.addBookToBranch("BR02", b6);

        System.out.println("Added " + library.getAllBooks().size() + " books to inventory.");
        library.getAllBooks().forEach(b -> System.out.println("  " + b));

        // Register Patrons
        section("3. Registering Patrons");
        Patron sriram = library.registerPatronWithId("P001", "Sriram Viswanathan",   "sriram@email.com",  "9876543210");
        Patron ashray   = library.registerPatronWithId("P002", "Ashray",      "Ashray@email.com",    "9123456789");
        Patron pawan = library.registerPatronWithId("P003", "Pawan Kumar",   "pawan@email.com",  "9000000001");
        System.out.println("Registered: " + sriram);
        System.out.println("Registered: " + ashray);
        System.out.println("Registered: " + pawan);

        // Set genre preferences
        library.addPatronGenrePreference("P001", "Technology");
        library.addPatronGenrePreference("P001", "Fiction");
        library.addPatronGenrePreference("P002", "History");

        // Search Books
        section("4. Searching Books");
        System.out.println("Search by title 'code':");
        library.searchByTitle("code").forEach(b -> System.out.println("  " + b));

        System.out.println("Search by author 'Martin':");
        library.searchByAuthor("Martin").forEach(b -> System.out.println("  " + b));

        System.out.println("Search by genre 'Fiction':");
        library.searchByGenre("Fiction").forEach(b -> System.out.println("  " + b));

        System.out.println("Search by ISBN '9780132350884':");
        library.searchByIsbn("9780132350884").forEach(b -> System.out.println("  " + b));

        // Checkout Books
        section("5. Book Checkout");
        LendingRecord lr1 = library.checkoutBook("P001", "9780132350884");
        LendingRecord lr2 = library.checkoutBook("P002", "9780061965784");
        System.out.println("Sriram checked out: Clean Code → " + lr1.getRecordId());
        System.out.println("Ashary checked out: The Alchemist → " + lr2.getRecordId());

        // Show inventory after checkouts
        System.out.println("\nAvailable after checkouts: " + library.getInventoryService().getAvailableCount());

        // Reservation System
        section("6. Reservation System");
        // Carol tries to reserve a book that's already checked out
        Reservation res1 = library.reserveBook("P003", "9780132350884");
        System.out.println("Carol reserved 'Clean Code' (currently borrowed by Alice): " + res1.getReservationId());

        // Try another reservation
        Reservation res2 = library.reserveBook("P002", "9780132350884");
        System.out.println("Bob also reserved 'Clean Code' (queue position 2): " + res2.getReservationId());

        //Return Book + Auto Notification
        section("7. Book Return + Reservation Notification");
        System.out.println("Alice returns 'Clean Code'...");
        library.returnBook("P001", "9780132350884");// This should trigger a notification

        //8. Update Book and Patron
        section("8. Update Operations");
        Book updated = library.updateBook("9780743273565", "The Great Gatsby (Centennial Edition)", null, 0, null);
        System.out.println("Updated book: " + updated.getTitle());

        Patron updatedPatron = library.updatePatron("P001", null, "alice.newemail@email.com", null);
        System.out.println("Updated patron email: " + updatedPatron.getEmail());

        // Multi-Branch Transfer
        section("9. Inter-Branch Transfer");
        System.out.println("Transferring 'Design Patterns' from Central to Kerala TVM branch...");
        library.transferBook("BR01", "BR02", "9780201633610");
        System.out.println("Kerala TVM books after transfer:");
        library.getBranchService().getBooksInBranch("BR02")
                .forEach(b -> System.out.println("  " + b));

        // Recommendations
        section("10. Book Recommendations");

        // Alice prefers Technology + Fiction — should see matching books
        List<Book> aliceRecs = library.getRecommendations("P001", 3);
        System.out.println("Recommendations for Alice (Tech + Fiction fan):");
        aliceRecs.forEach(b -> System.out.println("  " + b.getTitle() + " [" + b.getGenre() + "]"));

        // Switch to popularity-based strategy
        library.getRecommendationService().setStrategy(
                new RecommendationService.PopularityBasedRecommendation(
                        library.getLendingService().getAllRecords().stream()
                                .collect(java.util.stream.Collectors.toMap(
                                        LendingRecord::getIsbn, lr -> 1, Integer::sum))));
        List<Book> popRecs = library.getRecommendations("P003", 3);
        System.out.println("\nPopularity-based recommendations for Carol:");
        popRecs.forEach(b -> System.out.println("  " + b.getTitle()));

        // Inventory Report
        section("11. Inventory Report");
        library.printInventoryReport();

        //Patron History
        section("12. Patron Borrowing History");
        System.out.println("Sriram's borrowing history:");
        library.getPatronHistory("P001").forEach(r -> System.out.println("  " + r));

        //Audit Trail
        section("13. Audit Trail (last 5 events)");
        List<LibraryEvent> trail = library.getAuditTrail();
        int from = Math.max(0, trail.size() - 5);
        trail.subList(from, trail.size()).forEach(e -> System.out.println("  " + e));


    }

    private static void section(String title) {
        System.out.println("\n── " + title + " ──────────────────");
    }
}