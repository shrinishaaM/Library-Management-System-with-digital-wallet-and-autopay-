import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class BorrowDAO {

    // Load borrowed books
    public void loadBorrowRecords(List<Member> members, List<Book> books) throws SQLException {

        String sql = "SELECT * FROM BorrowRecords WHERE status = 'BORROWED'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                int memberId = rs.getInt("member_id");
                String isbn = rs.getString("isbn");
                LocalDate borrowDate = rs.getDate("borrow_date").toLocalDate();

                Member member = null;
                Book book = null;

                for (Member m : members) {
                    if (m.getMemberId() == memberId) {
                        member = m;
                        break;
                    }
                }

                for (Book b : books) {
                    if (b.getISBN().equalsIgnoreCase(isbn)) {
                        book = b;
                        break;
                    }
                }

                if (member != null && book != null) {
                    member.loadBorrowedBook(book, borrowDate);
                    book.setAvailability(false);
                }
            }
        }
    }

    // Save borrowing details
    public void saveBorrowRecord(int memberId, String isbn,
                                 LocalDate borrowDate, LocalDate dueDate) throws SQLException {

        String sql = "INSERT INTO BorrowRecords "
                   + "(member_id, isbn, borrow_date, due_date, status) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, memberId);
            ps.setString(2, isbn);
            ps.setDate(3, java.sql.Date.valueOf(borrowDate));
            ps.setDate(4, java.sql.Date.valueOf(dueDate));
            ps.setString(5, "BORROWED");

            ps.executeUpdate();
            if (ps.executeUpdate() == 0) {
    throw new SQLException("No active borrowing record found.");
}
        

            String updateBook = "UPDATE Books SET availability = false WHERE isbn = ?";

            try (PreparedStatement updatePs = con.prepareStatement(updateBook)) {
                updatePs.setString(1, isbn);
                updatePs.executeUpdate();
            }

            int rows = ps.executeUpdate();

if (rows == 0) {
    throw new SQLException("No active borrowing record found.");
}
        }
    }

    // Save return details
    public void saveReturnDetails(int memberId, String isbn,
                                  LocalDate returnDate, double fine,
                                  double walletBalance, double pendingFine) throws SQLException {

        try (Connection con = DBConnection.getConnection()) {

            String sql = "UPDATE BorrowRecords SET return_date = ?, "
                       + "fine_amount = ?, status = 'RETURNED' "
                       + "WHERE member_id = ? AND isbn = ? AND status = 'BORROWED'";

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setDate(1, java.sql.Date.valueOf(returnDate));
                ps.setDouble(2, fine);
                ps.setInt(3, memberId);
                ps.setString(4, isbn);
                ps.executeUpdate();
            }

            String updateBook = "UPDATE Books SET availability = true WHERE isbn = ?";

            try (PreparedStatement ps = con.prepareStatement(updateBook)) {
                ps.setString(1, isbn);
                ps.executeUpdate();
            }

            String walletSql = "UPDATE Members SET wallet_balance = ?, "
                             + "pending_fine = ? WHERE member_id = ?";

            try (PreparedStatement ps = con.prepareStatement(walletSql)) {
                ps.setDouble(1, walletBalance);
                ps.setDouble(2, pendingFine);
                ps.setInt(3, memberId);
                ps.executeUpdate();
            }
        }
    }
}