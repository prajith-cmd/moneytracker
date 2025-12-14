import java.sql.*;
import java.util.Scanner;

public class ExpenseTrackercomb {
    static final String URL = "jdbc:mysql://localhost:3306/savings_tracker";
    static final String USER = "root";
    static final String PASS = "Prajith@123";

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             Scanner sc = new Scanner(System.in)) {

            System.out.println("✅ Connected to MySQL!");

            while (true) {
                System.out.println("\n=== EXPENSE TRACKER MENU ===");
                System.out.println("1. Add New User");
                System.out.println("2. Add Transaction");
                System.out.println("3. View Summary");
                System.out.println("4. Exit");
                System.out.print("Choose an option: ");
                int choice = sc.nextInt();
                sc.nextLine(); // consume newline

                switch (choice) {
                    case 1:
                        addUser(conn, sc);
                        break;
                    case 2:
                        addTransaction(conn, sc);
                        break;
                    case 3:
                        viewSummary(conn, sc);
                        break;
                    case 4:
                        System.out.println("👋 Exiting... Goodbye!");
                        return;
                    default:
                        System.out.println("❌ Invalid choice. Try again.");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 1️⃣ Add User
    private static void addUser(Connection conn, Scanner sc) {
        try {
            System.out.print("Enter Username: ");
            String username = sc.nextLine();
            System.out.print("Enter Password: ");
            String password = sc.nextLine();
            System.out.print("Enter Email: ");
            String email = sc.nextLine();

            String sql = "INSERT INTO users (username, password, email) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, email);
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                System.out.println("🎉 User added successfully! User ID: " + rs.getInt(1));
            } else {
                System.out.println("⚠️ User added but ID not retrieved.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 2️⃣ Add Transaction
    private static void addTransaction(Connection conn, Scanner sc) {
        try {
            System.out.print("Enter User ID: ");
            int userId = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter Category ID: ");
            int categoryId = sc.nextInt();
            sc.nextLine();

            System.out.print("Type (income/expense): ");
            String type = sc.nextLine();

            System.out.print("Amount: ");
            double amount = sc.nextDouble();
            sc.nextLine();

            System.out.print("Enter Description: ");
            String desc = sc.nextLine();

            String sql = "INSERT INTO transactions (user_id, category_id, type, amount, description, date) VALUES (?, ?, ?, ?, ?, NOW())";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, categoryId);
            ps.setString(3, type);
            ps.setDouble(4, amount);
            ps.setString(5, desc);

            int rows = ps.executeUpdate();
            if (rows > 0)
                System.out.println("✅ Transaction added successfully!");
            else
                System.out.println("⚠️ Failed to add transaction!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 3️⃣ View Summary
    private static void viewSummary(Connection conn, Scanner sc) {
        try {
            System.out.print("Enter User ID: ");
            int userId = sc.nextInt();
            sc.nextLine();

            // Show goal info
            String goalSql = "SELECT saving_goal, spending_limit FROM goals WHERE user_id = ?";
            PreparedStatement goalPs = conn.prepareStatement(goalSql);
            goalPs.setInt(1, userId);
            ResultSet goalRs = goalPs.executeQuery();

            if (goalRs.next()) {
                System.out.println("\n💰 Saving Goal: " + goalRs.getDouble("saving_goal"));
                System.out.println("💸 Spending Limit: " + goalRs.getDouble("spending_limit"));
            } else {
                System.out.println("\n⚠️ No goals found for this user.");
            }

            // Show total income and expense
            String transSql = "SELECT type, SUM(amount) AS total FROM transactions WHERE user_id = ? GROUP BY type";
            PreparedStatement transPs = conn.prepareStatement(transSql);
            transPs.setInt(1, userId);
            ResultSet transRs = transPs.executeQuery();

            double totalIncome = 0, totalExpense = 0;
            while (transRs.next()) {
                if (transRs.getString("type").equalsIgnoreCase("income"))
                    totalIncome = transRs.getDouble("total");
                else if (transRs.getString("type").equalsIgnoreCase("expense"))
                    totalExpense = transRs.getDouble("total");
            }

            System.out.println("\n📊 Summary:");
            System.out.println("Total Income: " + totalIncome);
            System.out.println("Total Expense: " + totalExpense);
            System.out.println("Balance: " + (totalIncome - totalExpense));

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
