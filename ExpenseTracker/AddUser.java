import java.sql.*;
import java.util.Scanner;

public class AddUser {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/savings_tracker";
        String user = "root";
        String password = "Prajith@123";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Scanner sc = new Scanner(System.in)) {

            System.out.println("✅ Connected to MySQL!");

            // Ask user details
            System.out.print("Enter Username: ");
            String username = sc.nextLine();

            System.out.print("Enter Password: ");
            String userPass = sc.nextLine();

            System.out.print("Enter Email: ");
            String email = sc.nextLine();

            // Insert into users table
            String sql = "INSERT INTO users (username, password, email) VALUES (?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, userPass);
            pstmt.setString(3, email);

            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                System.out.println("🎉 User added successfully!");
            } else {
                System.out.println("⚠️ Failed to add user!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
