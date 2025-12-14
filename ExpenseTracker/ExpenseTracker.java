import java.sql.*;

public class ExpenseTracker {
    public static void main(String[] args) {
        // JDBC URL for MySQL
        String url = "jdbc:mysql://localhost:3306/savings_tracker";
        String user = "root"; 
        String password = "Prajith@123"; // your MySQL password

        try {
            // Load the MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Connect to MySQL
            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("✅ Connected to MySQL successfully!");

            // Example: show all categories
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM categories");

            System.out.println("\n📂 Expense Categories:");
            while (rs.next()) {
                System.out.println("- " + rs.getString("category_name"));
            }

            // Close connection
            rs.close();
            stmt.close();
            conn.close();
            System.out.println("\n✅ Connection closed.");
        } 
        catch (Exception e) {
            e.printStackTrace();
        }
    }
}
