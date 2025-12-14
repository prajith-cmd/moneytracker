import java.sql.*;
import java.util.Scanner;

public class AddTransaction {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/savings_tracker";
        String user = "root";
        String password = "Prajith@123"; // change if needed

        Scanner sc = new Scanner(System.in);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(url, user, password);

            System.out.println("✅ Connected to MySQL!");

            // ---- Step 1: Get transaction details ----
            System.out.print("Enter User ID: ");
            int userId = sc.nextInt();

            System.out.print("Enter Category ID: ");
            int categoryId = sc.nextInt();

            System.out.print("Type (income/expense): ");
            String type = sc.next();

            System.out.print("Amount: ");
            double amount = sc.nextDouble();

            // ---- Step 2: Insert into transactions ----
            String insertSQL = "INSERT INTO transactions (user_id, category_id, type, amount, date) VALUES (?, ?, ?, ?, NOW())";
            PreparedStatement ps = conn.prepareStatement(insertSQL);
            ps.setInt(1, userId);
            ps.setInt(2, categoryId);
            ps.setString(3, type);
            ps.setDouble(4, amount);
            ps.executeUpdate();

            System.out.println("💾 Transaction added successfully!");

            // ---- Step 3: Auto savings update ----
            if (type.equalsIgnoreCase("income")) {
                // add to savings
                String updateSQL = "UPDATE goals SET saving_limit = saving_limit + ? WHERE user_id = ?";
                PreparedStatement ps2 = conn.prepareStatement(updateSQL);
                ps2.setDouble(1, amount);
                ps2.setInt(2, userId);
                ps2.executeUpdate();
                System.out.println("💰 Savings updated!");
            } else if (type.equalsIgnoreCase("expense")) {
                // check if spending > limit
                String checkSQL = "SELECT SUM(amount) as total_expense FROM transactions WHERE user_id = ? AND type = 'expense'";
                PreparedStatement ps3 = conn.prepareStatement(checkSQL);
                ps3.setInt(1, userId);
                ResultSet rs = ps3.executeQuery();

                double totalExpense = 0;
                if (rs.next()) totalExpense = rs.getDouble("total_expense");

                String limitSQL = "SELECT spending_limit FROM goals WHERE user_id = ?";
                PreparedStatement ps4 = conn.prepareStatement(limitSQL);
                ps4.setInt(1, userId);
                ResultSet rs2 = ps4.executeQuery();

                double limit = 0;
                if (rs2.next()) limit = rs2.getDouble("spending_limit");

                if (totalExpense > limit) {
                    String alertSQL = "INSERT INTO alerts (user_id, message, date) VALUES (?, ?, NOW())";
                    PreparedStatement ps5 = conn.prepareStatement(alertSQL);
                    ps5.setInt(1, userId);
                    ps5.setString(2, "⚠️ Spending limit exceeded!");
                    ps5.executeUpdate();
                    System.out.println("🚨 Alert triggered: Spending limit exceeded!");
                } else {
                    System.out.println("✅ Expense within limit.");
                }
            }

            conn.close();
            sc.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

