import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class TransactionDAO {

    // Save transaction
    public void saveTransaction(int memberId, String type,
                                double amount, String description) throws SQLException {

        String sql = "INSERT INTO Transactions "
                   + "(member_id, transaction_type, amount, description, transaction_date) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, memberId);
            ps.setString(2, type);
            ps.setDouble(3, amount);
            ps.setString(4, description);
            ps.setDate(5, java.sql.Date.valueOf(LocalDate.now()));

            ps.executeUpdate();
        }
    }

    // View transaction history
    public void viewTransactions(int memberId) throws SQLException {

        String sql = "SELECT * FROM Transactions "
                   + "WHERE member_id = ? ORDER BY transaction_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, memberId);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n--- Transaction History ---");

                while (rs.next()) {
                    System.out.println("Type: " + rs.getString("transaction_type"));
                    System.out.println("Amount: Rs. " + rs.getDouble("amount"));
                    System.out.println("Description: " + rs.getString("description"));
                    System.out.println("Date: " + rs.getDate("transaction_date"));
                    System.out.println("-------------------------");
                }
            }
        }
    }
}