import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {

    // Add a member
  public void addMember(Member member) throws SQLException {

    String sql = "INSERT INTO Members (member_id, name, contact) VALUES (?, ?, ?)";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, member.getMemberId());
        ps.setString(2, member.getName());
        ps.setString(3, member.getContact());

        ps.executeUpdate();
    }
}
    // Load all members
    public List<Member> loadMembers() throws SQLException {
        List<Member> members = new ArrayList<>();

        String sql = "SELECT * FROM Members";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Member member = new Member(
                    rs.getInt("member_id"),
                    rs.getString("name"),
                    rs.getString("contact")
                );

                member.setWalletBalance(rs.getDouble("wallet_balance"));
                member.setAutoPayEnabled(rs.getBoolean("auto_pay_enabled"));
                member.setPendingFine(rs.getDouble("pending_fine"));

                members.add(member);
            }
        }

        return members;
    }

    // Update wallet balance
    public void updateWalletBalance(int memberId, double balance) throws SQLException {
        String sql = "UPDATE Members SET wallet_balance = ? WHERE member_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDouble(1, balance);
            ps.setInt(2, memberId);
            ps.executeUpdate();
        }
    }

    // Update wallet and pending fine
    public void updateWalletAndFine(int memberId, double balance, double fine) throws SQLException {
        String sql = "UPDATE Members SET wallet_balance = ?, pending_fine = ? WHERE member_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDouble(1, balance);
            ps.setDouble(2, fine);
            ps.setInt(3, memberId);
            ps.executeUpdate();
        }
    }

    // Update AutoPay
    public void updateAutoPay(int memberId, boolean enabled) throws SQLException {
        String sql = "UPDATE Members SET auto_pay_enabled = ? WHERE member_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBoolean(1, enabled);
            ps.setInt(2, memberId);
            ps.executeUpdate();
        }
    }
    public void removeMember(int memberId) throws SQLException {

    String sql = "DELETE FROM Members WHERE member_id = ?";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, memberId);
        ps.executeUpdate();
    }
}
}