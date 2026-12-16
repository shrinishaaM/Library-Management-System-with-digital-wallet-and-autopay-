
import java.sql.SQLException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Library {
	
	    private List<Book> books;
	    private List<Member> members;
        private BookDAO bookDAO = new BookDAO();
private MemberDAO memberDAO = new MemberDAO();
private BorrowDAO borrowDAO = new BorrowDAO();
private TransactionDAO transactionDAO = new TransactionDAO();
	    
	    public Library() {
	        books = new ArrayList<>();
	        members = new ArrayList<>();
	    }
	    
	  //<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<BOOK>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>
	    
	    public boolean addBook(Book book){

    if (book == null) {
        throw new IllegalArgumentException("Book cannot be null.");
    }
    String isbn = book.getISBN();
String title = book.getTitle();
String author = book.getAuthor();
String genre = book.getGenre();

if (isbn.trim().isEmpty() || !isbn.matches("[A-Za-z]\\d+") ||
    title.trim().isEmpty() || title.matches("\\d+") ||
    author.trim().isEmpty() || author.matches("\\d+") ||
    genre.trim().isEmpty() || genre.matches("\\d+")) {

    System.out.println("Invalid input! Please enter valid details.");
    return false;
}

    if (findBookByISBN(book.getISBN()) != null) {
        throw new IllegalArgumentException("Book with this ISBN already exists.");
    }

    try {
        bookDAO.addBook(book);
        books.add(book);
        return true;

    } catch (SQLException e) {

        e.printStackTrace();
        return false;
    }
}
public void loadBooksFromDatabase() {

    try {
        List<Book> loadedBooks = bookDAO.loadBooks();

        for (Book book : loadedBooks) {
            if (findBookByISBN(book.getISBN()) == null) {
                books.add(book);
            }
        }

        System.out.println("Books loaded from database.");

    } catch (SQLException e) {
        System.out.println("Error loading books from database.");
        e.printStackTrace();
    }
}

public void loadMembersFromDatabase() {

    try {
        List<Member> loadedMembers = memberDAO.loadMembers();

        for (Member member : loadedMembers) {
            if (findMemberById(member.getMemberId()) == null) {
                members.add(member);
            }
        }

        System.out.println("Members loaded from database.");

    } catch (SQLException e) {
        System.out.println("Error loading members from database.");
        e.printStackTrace();
    }
}
public void loadBorrowRecordsFromDatabase() {

    try {
        borrowDAO.loadBorrowRecords(members, books);

        System.out.println("Borrow records loaded successfully.");

    } catch (SQLException e) {
        System.out.println("Error loading borrowing records.");
        e.printStackTrace();
    }
}


public void updateWalletBalance(int memberId, double balance) {

    try {
        memberDAO.updateWalletBalance(memberId, balance);

    } catch (SQLException e) {
        System.out.println("Error updating wallet balance.");
        e.printStackTrace();
    }
}
public void updateWalletAndFine(int memberId, double balance, double pendingFine) {

    try {
        memberDAO.updateWalletAndFine(memberId, balance, pendingFine);

    } catch (SQLException e) {
        System.out.println("Error updating wallet and fine.");
        e.printStackTrace();
    }
}
public void saveTransaction(int memberId, String type, double amount, String description) {

    try {
        transactionDAO.saveTransaction(memberId, type, amount, description);

    } catch (SQLException e) {
        System.out.println("Error saving transaction.");
        e.printStackTrace();
    }
}
public void viewTransactions(int memberId) {

    try {
        transactionDAO.viewTransactions(memberId);

    } catch (SQLException e) {
        System.out.println("Error retrieving transactions.");
        e.printStackTrace();
    }
}
public void updateAutoPay(int memberId, boolean enabled) {

    try {
        memberDAO.updateAutoPay(memberId, enabled);

        System.out.println("AutoPay preference saved.");

    } catch (SQLException e) {
        System.out.println("Error updating AutoPay.");
        e.printStackTrace();
    }
}
public boolean removeBook(String isbn) {

    if (isbn == null || !isbn.matches("[A-Za-z]\\d+")) {
        System.out.println("Invalid ISBN!");
        return false;
    }

    Book book = findBookByISBN(isbn);

    if (book == null) {
        System.out.println("Book not found.");
        return false;
    }

    if (!book.isAvailability()) {
        System.out.println("Cannot remove a borrowed book.");
        return false;
    }

    try {
        bookDAO.removeBook(isbn);
        books.remove(book);
        return true;

    } catch (SQLException e) {
        System.out.println("Error removing book from database.");
        e.printStackTrace();
        return false;
    }
}

	    public Book findBookByISBN(String isbn) {

	        for (Book book : books) {
	            if (book.getISBN().equalsIgnoreCase(isbn)) {
	                return book;
	            }
	        }

	        return null;
	    }

	  //<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<MEMBER>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>
	    
	   public boolean addMember(Member member) {

    if (member == null) {
        System.out.println("Invalid member details!");
        return false;
    }

    if (member.getMemberId() <= 0) {
        System.out.println("Invalid Member ID!");
        return false;
    }

    if (findMemberById(member.getMemberId()) != null) {
        System.out.println("Member with this ID already exists.");
        return false;
    }

    if (member.getName() == null ||
        !member.getName().matches("[a-zA-Z ]+") ||
        member.getContact() == null ||
        !member.getContact().matches("\\d{10}")) {

        System.out.println("Invalid member details!");
        return false;
    }

    try {
        memberDAO.addMember(member);
        members.add(member);

        return true;

    } catch (SQLException e) {
        System.out.println("Error adding member to database.");
        e.printStackTrace();
        return false;
    }
}
public boolean removeMember(int memberId) {

    if (memberId <= 0) {
        System.out.println("Invalid Member ID!");
        return false;
    }

    Member member = findMemberById(memberId);

    if (member == null) {
        System.out.println("Member not found.");
        return false;
    }

    if (!member.getBorrowedBooks().isEmpty()) {
        System.out.println("Cannot remove a member who has borrowed books.");
        return false;
    }

    try {
        memberDAO.removeMember(memberId);
        members.remove(member);
        return true;

    } catch (SQLException e) {
        System.out.println("Error deleting member from database.");
        e.printStackTrace();
        return false;
    }
}
	    public Member findMemberById(int memberId) {

	        for (Member member : members) {
	            if (member.getMemberId() == memberId) {
	                return member;
	            }
	        }

	        return null;
	    }
	    
	//<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<BORROW BOOK>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>

public boolean borrowBook(int memberId, String isbn) {

    Member member = findMemberById(memberId);
    Book book = findBookByISBN(isbn);

    if (member == null)
        throw new IllegalArgumentException("Member not found.");

    if (book == null)
        throw new IllegalArgumentException("Book not found.");

    if (!book.isAvailability())
        throw new IllegalStateException("Book is currently unavailable.");

    if (!member.borrowBook(book))
        return false;

    try {
        borrowDAO.saveBorrowRecord(
            memberId,
            isbn,
            LocalDate.now(),
            member.getDueDate(book)
        );

        System.out.println("Borrowing details saved successfully.");
        return true;

    }catch (SQLException e) {
    member.returnBook(book);
    System.out.println("Error saving borrowing details.");
    e.printStackTrace();
    return false;
}
    }

	 //<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<RETURN BOOK>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>

public boolean returnBook(int memberId, String isbn, LocalDate returnDate) {

    Member member = findMemberById(memberId);
    Book book = findBookByISBN(isbn);

    if (member == null)
        throw new IllegalArgumentException("Member not found.");

    if (book == null)
        throw new IllegalArgumentException("Book not found.");

    if (returnDate == null)
        throw new IllegalArgumentException("Return date cannot be empty.");

    

    if (book.isAvailability())
        throw new IllegalStateException("This book has not been borrowed.");

    LocalDate borrowDate = member.getBorrowDate(book);

    if (borrowDate == null)
        throw new IllegalStateException("This member has not borrowed this book.");

    if (returnDate.isBefore(borrowDate))
        throw new IllegalArgumentException("Return date cannot be before borrow date.");

    double previousBalance = member.getWalletBalance();
    double previousPendingFine = member.getPendingFine();
    

    double fine = member.calculateFine(book, returnDate);



if (fine > previousBalance) {
    System.out.println("Insufficient wallet balance. Please add money to return this book.");
    return false;
}

if (!member.returnBook(book, returnDate))
    return false;

    double paidFine = previousBalance - member.getWalletBalance();

    if (paidFine > 0) {
        saveTransaction(
            memberId,
            "AUTOPAY_FINE",
            paidFine,
            "Fine automatically paid"
        );
    }

    try {
        borrowDAO.saveReturnDetails(
            memberId,
            isbn,
            returnDate,
            fine,
            member.getWalletBalance(),
            member.getPendingFine()
        );

        System.out.println("Return details saved successfully.");
        return true;

    } catch (SQLException e) {
        member.setWalletBalance(previousBalance);
member.setPendingFine(previousPendingFine);
book.setAvailability(false);
member.loadBorrowedBook(book, borrowDate);

System.out.println("Error updating return details.");
e.printStackTrace();
return false;
    }
}
    //<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<SEARCH BOOK>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>
  
	    public List<Book> searchBook(String keyword) {

	        List<Book> result = new ArrayList<>();

	        for (Book book : books) {
	            if (book.getTitle()
	                    .toLowerCase()
	                    .contains(keyword.toLowerCase()) 
	                    ||book.getAuthor()
	                    .toLowerCase()
	                    .contains(keyword.toLowerCase())) {

	                result.add(book);
	            }
	        }

	        return result;
	    }

	   
	    
	//<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<DISPLAY>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>
 
	    public void displayAllBooks() {

	        if (books.isEmpty()) {
	            System.out.println("No books available in library.");
	            return;
	        }

	        System.out.println("\n========== ALL BOOKS ==========");

	        for (Book book : books) {
	            System.out.println(book);
	        }
	    }

	    public void displayAllMembers() {

	        if (members.isEmpty()) {
	            System.out.println("No members registered.");
	            return;
	        }

	        System.out.println("\n========== ALL MEMBERS ==========");

	        for (Member member : members) {
	            System.out.println(member);
	        }
	    }
	}

