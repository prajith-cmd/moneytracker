import java.sql.*;
import java.util.Scanner;

public class ViewSummary {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/savings_tracker";
        String user = "root";
        String password = "Prajith@123"; // 🔹 Replace with your MySQL root password

        Scanner scanner = new Scanner(System.in);

        try {
            // Load JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Connect to database
            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("\n✅ Connected to MySQL!");

            System.out.print("Enter User ID: ");
            int userId = scanner.nextInt();

            // --- Get Goals ---
            String queryGoals = "SELECT saving_goal, spending_limit FROM goals WHERE user_id = ?";
            PreparedStatement psGoals = conn.prepareStatement(queryGoals);
            psGoals.setInt(1, userId);
            ResultSet rsGoals = psGoals.executeQuery();

            double savingGoal = 0;
            double spendingLimit = 0;

            if (rsGoals.next()) {
                savingGoal = rsGoals.getDouble("saving_goal");
                spendingLimit = rsGoals.getDouble("spending_limit");
            }

            // --- Get Total Income ---
            String queryIncome = "SELECT SUM(amount) AS total_income FROM transactions WHERE user_id = ? AND type = 'income'";
            PreparedStatement psIncome = conn.prepareStatement(queryIncome);
            psIncome.setInt(1, userId);
            ResultSet rsIncome = psIncome.executeQuery();

            double totalIncome = 0;
            if (rsIncome.next()) {
                totalIncome = rsIncome.getDouble("total_income");
            }

            // --- Get Total Expenses ---
            String queryExpense = "SELECT SUM(amount) AS total_expense FROM transactions WHERE user_id = ? AND type = 'expense'";
            PreparedStatement psExpense = conn.prepareStatement(queryExpense);
            psExpense.setInt(1, userId);
            ResultSet rsExpense = psExpense.executeQuery();

            double totalExpense = 0;
            if (rsExpense.next()) {
                totalExpense = rsExpense.getDouble("total_expense");
            }

            // --- Calculate Savings ---
            double actualSavings = totalIncome - totalExpense;

            // --- Display Summary ---
            System.out.println("\n📊 ===== User Financial Summary =====");
            System.out.printf("💰 Total Income     : ₹%.2f%n", totalIncome);
            System.out.printf("💸 Total Expenses   : ₹%.2f%n", totalExpense);
            System.out.printf("🏦 Current Savings  : ₹%.2f%n", actualSavings);
            System.out.printf("🎯 Saving Goal      : ₹%.2f%n", savingGoal);
            System.out.printf("⚠️ Spending Limit   : ₹%.2f%n", spendingLimit);

            // --- Check Conditions ---
            if (totalExpense > spendingLimit) {
                System.out.println("\n🚨 Alert: You have exceeded your spending limit!");
            } else {
                System.out.println("\n✅ You are within your spending limit!");
            }

            if (actualSavings >= savingGoal) {
                System.out.println("🎉 Congratulations! You've achieved your saving goal!");
            } else {
                System.out.printf("💡 You need ₹%.2f more to reach your saving goal.%n", (savingGoal - actualSavings));
            }

            System.out.println("=====================================\n");

            conn.close();
            scanner.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
