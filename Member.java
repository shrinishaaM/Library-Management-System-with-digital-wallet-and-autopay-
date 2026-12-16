

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

public class Member {
	private int memberId;
	private String name;
	private String contact;
    private List<Book> borrowedBooks;
	private double walletBalance;
    private boolean autoPayEnabled;
	private Map<Book, LocalDate> borrowDates;
	private List<String> transactions;
	
    
	public Member(int memberId, String name, String contact) {
		  if (memberId <= 0) {
	            throw new IllegalArgumentException("Member ID must be positive.");
	        }

	        if (name == null || name.isBlank()) {
	            throw new IllegalArgumentException("Member name cannot be empty.");
	        }

	        if (contact == null || !contact.matches("\\d{10}")) {
    throw new IllegalArgumentException("Contact must contain exactly 10 digits.");
}
		this.memberId = memberId;
		this.name = name;
		this.contact = contact;
        this.borrowedBooks = new ArrayList<>();
		this.walletBalance = 200.0;
        this.autoPayEnabled = false;
		this.borrowDates = new HashMap<>();
		this.transactions = new ArrayList<>();

	}

	public int getMemberId() {
		return memberId;
	}

	public void setMemberId(int memberId) {
		this.memberId = memberId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getContact() {
		return contact;
	}

	public void setContact(String contact) {
		this.contact = contact;
	}

	public List<Book> getBorrowedBooks() {
		return borrowedBooks;
	}
	public LocalDate getBorrowDate(Book book) {
    return borrowDates.get(book);
}
public void loadBorrowedBook(Book book, LocalDate borrowDate) {

    if (!borrowedBooks.contains(book)) {
        borrowedBooks.add(book);
        borrowDates.put(book, borrowDate);
    }
}

	public void setBorrowedBooks(List<Book> borrowedBooks) {
		this.borrowedBooks = borrowedBooks;
	}
	public double getWalletBalance() {
    return walletBalance;
}
public void setWalletBalance(double walletBalance) {
    this.walletBalance = walletBalance;
}

public void addMoney(double amount) {

    if (!Double.isFinite(amount) || amount <= 0) {
        System.out.println("Invalid amount!");
        return;
    }

    walletBalance += amount;
    transactions.add("Money added: Rs." + amount);

    System.out.println("Money added successfully!");
}
public boolean deductMoney(double amount) {

    if (!Double.isFinite(amount) || amount <= 0 || walletBalance < amount) {
        return false;
    }

    walletBalance -= amount;
    transactions.add("Fine paid: Rs." + amount);

    return true;
}

public boolean isAutoPayEnabled() {
    return autoPayEnabled;
}

public void setAutoPayEnabled(boolean autoPayEnabled) {
    this.autoPayEnabled = autoPayEnabled;
}
	
	 public boolean borrowBook(Book book){
		
		    if (book == null) {
	            System.out.println("Invalid book.");
	            return false;
	        }
	        if (borrowedBooks.contains(book)) {
	            System.out.println("You have already borrowed this book.");
	            return false;
	        }

	        if (!book.isAvailability()) {
	            System.out.println("Book is currently unavailable.");
	            return false;
	        }

	        if (!book.borrowBook()) {
	            System.out.println("Unable to borrow the book.");
	            return false;
	        }

	        borrowedBooks.add(book);
			borrowDates.put(book, LocalDate.now());

	        System.out.println("Book borrowed successfully: "+ book.getTitle());
	        
	        return true;
		
	}


	
	public double calculateFine(Book book, LocalDate returnDate) {
        if (returnDate == null) {
    throw new IllegalArgumentException("Return date cannot be empty.");
}

    LocalDate borrowDate = borrowDates.get(book);

    if (borrowDate == null) {
        return 0;
    }

    LocalDate dueDate = borrowDate.plusDays(28);

    long overdueDays = ChronoUnit.DAYS.between(dueDate, returnDate);

    if (overdueDays > 0) {
        return overdueDays * 2;
    }

    return 0;
}
public double calculateFine(Book book) {
    return calculateFine(book, LocalDate.now());
}

public LocalDate getDueDate(Book book) {
    LocalDate borrowDate = borrowDates.get(book);

    if (borrowDate == null) {
        return null;
    }

    return borrowDate.plusDays(28);
}

public long getDaysRemaining(Book book) {
    LocalDate dueDate = getDueDate(book);

    if (dueDate == null) {
        return 0;
    }

    return ChronoUnit.DAYS.between(LocalDate.now(), dueDate);
}

public long getOverdueDays(Book book) {
    LocalDate dueDate = getDueDate(book);

    if (dueDate == null || !LocalDate.now().isAfter(dueDate)) {
        return 0;
    }

    return ChronoUnit.DAYS.between(dueDate, LocalDate.now());
}

public void processFine(Book book, LocalDate returnDate) {

    double fine = calculateFine(book, returnDate);
    if (fine <= 0) {
    return;
}

    if (fine > 0) {

        System.out.println("Fine: Rs." + fine);

        if (autoPayEnabled) {

            if (deductMoney(fine)) {
                System.out.println("Fine paid automatically from wallet.");
            } else {
                System.out.println("Insufficient wallet balance.");
                pendingFine += fine;
            }

        } else {
            pendingFine += fine;
            System.out.println("Fine added to pending payment.");
        }
    }
}




   
	
	public boolean returnBook(Book book) {
    return returnBook(book, LocalDate.now());
}

public boolean returnBook(Book book, LocalDate returnDate) {

    if (returnDate == null) {
    throw new IllegalArgumentException("Return date cannot be empty.");
}

    if (book == null || !borrowedBooks.contains(book)) {
        System.out.println("Invalid book return.");
        return false;
    }

    LocalDate borrowDate = borrowDates.get(book);

    if (borrowDate == null || returnDate.isBefore(borrowDate)) {
        System.out.println("Invalid return date.");
        return false;
    }

    if (!book.returnBook()) {
        System.out.println("Unable to return the book.");
        return false;
    }

    processFine(book, returnDate);

    borrowDates.remove(book);
    borrowedBooks.remove(book);

    System.out.println("Book returned successfully: " + book.getTitle());

    return true;
}

	 @Override
	 public String toString() {
		return "Member [memberId=" + memberId + ", name=" + name + ", contact=" + contact + ", borrowedBooks="
				+ borrowedBooks + "]";
	 }
	 public void showTransactions() {
    System.out.println("\nTransaction History:");

    if (transactions.isEmpty()) {
        System.out.println("No transactions found.");
    } else {
        for (String transaction : transactions) {
            System.out.println(transaction);
        }
    }
}
private double pendingFine = 0;

public double getPendingFine() {
    return pendingFine;
}
public void setPendingFine(double pendingFine) {
    this.pendingFine = pendingFine;
}
public void payFine() {

    if (pendingFine <= 0) {
        System.out.println("No pending fine.");
        return;
    }

    if (deductMoney(pendingFine)) {

        pendingFine = 0;
        System.out.println("Fine paid successfully!");

    } else {
        System.out.println("Insufficient wallet balance!");
    }
}
}