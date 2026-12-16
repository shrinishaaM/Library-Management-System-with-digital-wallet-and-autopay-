import java.sql.Connection;

public class TestConnection {
public static void main(String[] args) {
    try (Connection con = DBConnection.getConnection()) {
        if (con.isValid(2)) {
            System.out.println("Connection test successful!");
        }
    } catch (Exception e) {
        System.out.println("Connection test failed!");
        e.printStackTrace();
    }
}
}
