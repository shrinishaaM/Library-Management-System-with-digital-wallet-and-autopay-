

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class LibrarySystem {
	
	 private static final Scanner scanner = new Scanner(System.in);
	    private static final Library library = new Library();

	  public static void main(String[] args) {
library.loadBooksFromDatabase();
library.loadMembersFromDatabase();
library.loadBorrowRecordsFromDatabase();
showWelcomeMessage();


	        int choice;

	        do {
	            displayMenu();
	            choice =readInt("Enter your choice: ");
	            System.out.println();
	            try {

	                switch (choice) {
						case 1:
							if (adminLogin()) 
								addBook();
							     break;
						case 2:
                             if (adminLogin()) 
                                 removeBook();
                                break;

                        case 3:
                             if (adminLogin()) 
                                 addMember();
								 break;

                        case 4:
                             if (adminLogin()) 
                                 removeMember();
								break;
	                    case 5:
	                        borrowBook();
	                        break;

	                    case 6:
	                        returnBook();
	                        break;

	                    case 7:
	                        searchBook();
	                        break;

	                    case 8:
	                        displayAllBooks();
	                        break;

	                    case 9:
							if (adminLogin()) {
								displayAllMembers();
							}break;

						case 10:
							addWalletMoney();
							break;

                        case 11:
                            checkWalletBalance();
                            break;

                         case 12:
                            toggleAutoPay();
                            break;

                        case 13:
                            viewTransactions();
                            break;
						case 14:
							viewPendingFine();
							break;
						case 15:
							payPendingFine();
							break;	
						case 16:
							viewBorrowedBooks();
							break;

	                    case 0:
	                        exitApplication();
	                        break;

	                    default:
	                     System.out.println(  " Invalid choice. Please select an option from 0 to 16.");
	                }

	            } catch (Exception e) {

	                System.out.println();
	                System.out.println(" Operation Failed");
	                System.out.println("Reason: " + e.getMessage());
	            }

	            if (choice != 0) {
	                pause();
	            }

	        } while (choice != 0);

	        scanner.close();
	    }


	    private static void displayMenu() {

	        System.out.println();

	        System.out.println("╔════════════════════════════════════════════════════╗");
	        System.out.println("║              LIBRARY MANAGEMENT SYSTEM             ║");
	        System.out.println("╠════════════════════════════════════════════════════╣");
	        System.out.println("║                                                    ║");
	        System.out.println("║  BOOK MANAGEMENT                                   ║");
	        System.out.println("║  1. Add Book                                       ║");
	        System.out.println("║  2. Remove Book                                    ║");
	        System.out.println("║                                                    ║");
	        System.out.println("║  MEMBER MANAGEMENT                                 ║");
	        System.out.println("║  3. Add Member                                     ║");
	        System.out.println("║  4. Remove Member                                  ║");
	        System.out.println("║                                                    ║");
	        System.out.println("║  LIBRARY OPERATIONS                                ║");
	        System.out.println("║  5. Borrow Book                                    ║");
	        System.out.println("║  6. Return Book                                    ║");
	        System.out.println("║  7. Search Book                                    ║");
	        System.out.println("║                                                    ║");
	        System.out.println("║  REPORTS                                           ║");
	        System.out.println("║  8. View All Books                                 ║");
	        System.out.println("║  9. View All Members                               ║");
			System.out.println("║                                                    ║");
            System.out.println("║  DIGITAL WALLET                                    ║");
            System.out.println("║  10. Add Money                                     ║");
            System.out.println("║  11. Check Wallet Balance                          ║");
            System.out.println("║  12. Enable/Disable AutoPay                        ║");
            System.out.println("║  13. View Transaction History                      ║");
			System.out.println("║  14. View Pending Fine                             ║");
            System.out.println("║  15. Pay Pending Fine                              ║");
			System.out.println("║  16. View Borrowed Books                           ║");
	        System.out.println("║  0. Exit                                           ║");
	        System.out.println("║                                                    ║");
	        System.out.println("╚════════════════════════════════════════════════════╝" );
	    }

	
	    private static void addBook() {

    System.out.println("========== ADD BOOK ==========");

    String isbn = readString("Enter ISBN: ");
    String title = readString("Enter title: ");
    String author = readString("Enter author: ");
    String genre = readString("Enter genre: ");

    Book book = new Book(isbn, title, author, genre);

    if (library.addBook(book)) {
        System.out.println("Book added successfully!");
    }
}


	    private static void removeBook(){

	        System.out.println("========== REMOVE BOOK ==========");

	        String isbn = readString("Enter ISBN: ");
	        if (library.removeBook(isbn)) {
    System.out.println("Book removed successfully!");
}
		}

	    
	    private static void addMember(){
	    	
	        System.out.println("========== ADD MEMBER ==========");

	        int memberId = readInt("Enter member ID: ");
			
	        String name = readString("Enter member name: ");
	        String contact =readString("Enter contact number: ");

	        Member member = new Member(memberId,name,contact);
	        if (library.addMember(member)) {
    System.out.println("Member added successfully!");
}
		}

	
	    private static void removeMember(){

	        System.out.println("========== REMOVE MEMBER ==========");

	        int memberId = readInt("Enter member ID: ");

	        if (library.removeMember(memberId)) {
    System.out.println("Member removed successfully!");
}}


	  private static void borrowBook() {

    System.out.println("========== BORROW BOOK ==========");

    int memberId = readInt("Enter member ID: ");

    String isbn = readString("Enter book ISBN: ");

    if (library.borrowBook(memberId, isbn)) {

        Book book = library.findBookByISBN(isbn);
        Member member = library.findMemberById(memberId);

        System.out.println();
        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║          BOOK BORROWED SUCCESSFULLY          ║");
        System.out.println("╠══════════════════════════════════════════════╣");
        System.out.printf(" ║ Member : %-34s ║%n", member.getName());
        System.out.printf(" ║ Book   : %-34s ║%n", book.getTitle());
        System.out.printf(" ║ ISBN   : %-34s ║%n", book.getISBN());
        System.out.println("╚══════════════════════════════════════════════╝");
    }
}

	private static void returnBook() {

    System.out.println("========== RETURN BOOK ==========");

    int memberId = readInt("Enter member ID: ");
    String isbn = readString("Enter book ISBN: ");

    try {
        String dateInput = readString("Enter actual return date (yyyy-MM-dd): ");

        LocalDate returnDate = LocalDate.parse(dateInput);

        if (library.returnBook(memberId, isbn, returnDate)) {
            System.out.println();
            System.out.println("Book returned successfully!");
        }

    } catch (java.time.format.DateTimeParseException e) {
        System.out.println("Invalid date format! Please use yyyy-MM-dd.");

    } catch (IllegalArgumentException | IllegalStateException e) {
        System.out.println(e.getMessage());
    }
}
	    private static void searchBook() {

	        System.out.println("========== SEARCH BOOK ==========");

	        String keyword = readString("Enter title or author : ");

	        List<Book> results =library.searchBook(keyword);

	        if (results.isEmpty()) {

	            System.out.println();
	            System.out.println(" No books found.");

	            return;
	        }

	        System.out.println();
	        System.out.println(" Search Results");
	        System.out.println("-----------------------------------------------");

	        for (Book book : results) {
	            System.out.println(book);
	        }

	        System.out.println("-----------------------------------------------");
	        System.out.println("Total results: " + results.size());
	    }

		private static void addWalletMoney() {

    int id = readInt("Enter member ID: ");

    if (id <= 0) {
        System.out.println("Invalid Member ID!");
        return;
    }

    Member member = library.findMemberById(id);

    if (member == null) {
        System.out.println("Member not found!");
        return;
    }

    double amount;

    try {
        amount = Double.parseDouble(readString("Enter amount: "));
    } catch (NumberFormatException e) {
        System.out.println("Invalid amount!");
        return;
    }

    if (!Double.isFinite(amount) || amount <= 0) {
        System.out.println("Invalid amount!");
        return;
    }

    member.addMoney(amount);

    library.updateWalletBalance(
        member.getMemberId(),
        member.getWalletBalance()
    );

    library.saveTransaction(
        member.getMemberId(),
        "DEPOSIT",
        amount,
        "Money added to wallet"
    );

    System.out.println("Wallet Balance: Rs." + member.getWalletBalance());
}
        private static void checkWalletBalance() {
			int id = readInt("Enter member ID: ");
			Member member = library.findMemberById(id);
			if (member == null) {
				System.out.println("Member not found!");
				 return;
    }
	System.out.println("Wallet Balance: Rs." + member.getWalletBalance());
}

       
private static void toggleAutoPay() {
    int id = readInt("Enter member ID: ");
    Member member = library.findMemberById(id);

    if (member == null) {
        System.out.println("Member not found!");
        return;
    }

    member.setAutoPayEnabled(!member.isAutoPayEnabled());

    if (member.isAutoPayEnabled()) {

        double pendingFine = member.getPendingFine();

        if (pendingFine > 0) {
            

            if (member.deductMoney(pendingFine)) {
                member.setPendingFine(0);

                library.updateWalletAndFine(
                    member.getMemberId(),
                    member.getWalletBalance(),
                    member.getPendingFine()
                );

                library.saveTransaction(
                    member.getMemberId(),
                    "AUTOPAY_FINE",
                    pendingFine,
                    "Pending fine automatically paid"
                );

                System.out.println("Pending fine paid automatically!");
            } else {
                System.out.println("Insufficient wallet balance!");
            }
        }
    }

    library.updateAutoPay(
        member.getMemberId(),
        member.isAutoPayEnabled()
    );

    System.out.println("AutoPay is now " +
        (member.isAutoPayEnabled() ? "ENABLED" : "DISABLED"));
}

        private static void viewTransactions() {
			int id = readInt("Enter member ID: ");
			Member member = library.findMemberById(id);

			if (member == null) {
				 System.out.println("Member not found!");
				 return;
    }
	library.viewTransactions(member.getMemberId());
	
	
	
}     

	   
	    private static void displayAllBooks() {

	        System.out.println("========== ALL BOOKS ==========");
	        library.displayAllBooks();
	    }
		


	    private static void displayAllMembers() {

	        System.out.println("========== ALL MEMBERS ==========");
	                library.displayAllMembers();
	    }


	   
	    private static void showWelcomeMessage() {

	        System.out.println();
	        System.out.println("╔══════════════════════════════════════════════╗");
	        System.out.println("║                                              ║");
	        System.out.println("║        WELCOME TO LIBRARY SYSTEM             ║");
	        System.out.println("║                                              ║");
	        System.out.println("║     Manage Books   Members   Borrowing       ║");
	        System.out.println("║                                              ║");
	        System.out.println("╚══════════════════════════════════════════════╝");
	    }

	    private static int readInt(String message) {

	        while (true) {

	            try {

	                System.out.print(message);
	                return Integer.parseInt(scanner.nextLine().trim());

	            } catch (NumberFormatException e) {
	                System.out.println("Please enter a valid number.");
	            }
	        }
	    }
	    
	    private static String readString(String message) {

	        while (true) {

	            System.out.print(message);

	            String input = scanner.nextLine().trim();

	            if (!input.isEmpty()) {
	                return input;
	            }

	            System.out.println("Input cannot be empty.");
	        }
	    }

	    // =========================================================
	    // EXIT
	    // =========================================================

	    private static void exitApplication() {

	        System.out.println();
	        System.out.println(
	                " Thank you for using Library Management System!"
	        );
	    }

	    // =========================================================
	    // PAUSE
	    // =========================================================

	    private static void pause() {

	        System.out.println();

	        System.out.print(
	                "Press ENTER to continue..."
	        );

	        scanner.nextLine();
	    }
		private static void viewPendingFine() {
    int id = readInt("Enter member ID: ");
    Member member = library.findMemberById(id);

    if (member == null) {
        System.out.println("Member not found!");
        return;
    }

    System.out.println("Pending Fine: Rs." + member.getPendingFine());
}

        private static void payPendingFine() {

    int id = readInt("Enter member ID: ");
	if (id <= 0) {
    System.out.println("Invalid Member ID!");
    return;
}

    Member member = library.findMemberById(id);

    if (member == null) {
        System.out.println("Member not found!");
        return;
    }

    double fineAmount = member.getPendingFine();

    if (fineAmount <= 0) {
        System.out.println("No pending fine to pay!");
        return;
    }

    member.payFine();

    if (fineAmount > 0 && member.getPendingFine() == 0) {

        library.saveTransaction(
            member.getMemberId(),
            "FINE_PAYMENT",
            fineAmount,
            "Pending fine paid"
        );

        library.updateWalletAndFine(
            member.getMemberId(),
            member.getWalletBalance(),
            member.getPendingFine()
        );
    }
}
private static void viewBorrowedBooks() {

    int id = readInt("Enter member ID: ");

    Member member = library.findMemberById(id);

    if (member == null) {
        System.out.println("Member not found!");
        return;
    }

    if (member.getBorrowedBooks().isEmpty()) {
        System.out.println("No books currently borrowed.");
        return;
    }

    System.out.println("\n========== BORROWED BOOK DETAILS ==========");

    for (Book book : member.getBorrowedBooks()) {

        System.out.println("-------------------------------------------");
        System.out.println("Book Title    : " + book.getTitle());
        System.out.println("Borrow Date   : " + member.getBorrowDate(book));
        System.out.println("Due Date      : " + member.getDueDate(book));

        long overdue = member.getOverdueDays(book);

        if (overdue > 0) {
            System.out.println("Overdue Days  : " + overdue);
            System.out.println("Current Fine  : Rs." + member.calculateFine(book));
        } else {
            System.out.println("Days Remaining: " + member.getDaysRemaining(book));
            System.out.println("Current Fine  : Rs.0.0");
        }

        System.out.println("-------------------------------------------");
    }
}
private static boolean adminLogin() {

    System.out.print("Enter Admin Username: ");
    String username = scanner.nextLine();

    System.out.print("Enter Admin Password: ");
    String password = scanner.nextLine();

    if (username.equals("admin") && password.equals("admin123")) {
        System.out.println("Admin Login Successful!");
        return true;
    }

    System.out.println("Access Denied! Admin only.");
    return false;
}

}
