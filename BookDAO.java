import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    // Add a book
    public void addBook(Book book) throws SQLException {
        String sql = "INSERT INTO Books (isbn, title, author, genre, availability) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, book.getISBN());
            ps.setString(2, book.getTitle());
            ps.setString(3, book.getAuthor());
            ps.setString(4, book.getGenre());
            ps.setBoolean(5, book.isAvailability());

            ps.executeUpdate();
        }
    }

    // Load all books
    public List<Book> loadBooks() throws SQLException {
        List<Book> books = new ArrayList<>();

        String sql = "SELECT * FROM Books";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Book book = new Book(
                    rs.getString("isbn"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("genre")
                );

                book.setAvailability(rs.getBoolean("availability"));
                books.add(book);
            }
        }

        return books;
    }

    // Remove a book
    public void removeBook(String isbn) throws SQLException {
        String sql = "DELETE FROM Books WHERE isbn = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, isbn);
            ps.executeUpdate();
        }
    }
}