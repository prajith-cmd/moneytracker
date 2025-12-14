package com.expensetracker.service;

import org.springframework.stereotype.Service;
import java.sql.*;
import java.util.*;

@Service
public class DatabaseService {
    
    private final String URL = "jdbc:mysql://localhost:3306/savings_tracker";
    private final String USER = "root";
    private final String PASS = "Prajith@123";

    public Map<String, Object> addUser(Map<String, String> userData) {
        Map<String, Object> response = new HashMap<>();
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            String sql = "INSERT INTO users (username, password, email) VALUES (?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, userData.get("username"));
            pstmt.setString(2, userData.get("password"));
            pstmt.setString(3, userData.get("email"));
            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                response.put("success", true);
                response.put("userId", rs.getInt(1));
                response.put("message", "User added successfully");
            } else {
                response.put("success", false);
                response.put("message", "Failed to get user ID");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
        }
        return response;
    }

    public Map<String, Object> addTransaction(Map<String, Object> transactionData) {
        Map<String, Object> response = new HashMap<>();
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            int userId = Integer.parseInt(transactionData.get("userId").toString());
            int categoryId = Integer.parseInt(transactionData.get("categoryId").toString());
            String type = (String) transactionData.get("type");
            double amount = Double.parseDouble(transactionData.get("amount").toString());
            String description = (String) transactionData.get("description");

            String sql = "INSERT INTO transactions (user_id, category_id, type, amount, description, date) VALUES (?, ?, ?, ?, ?, NOW())";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, categoryId);
            pstmt.setString(3, type);
            pstmt.setDouble(4, amount);
            pstmt.setString(5, description);
            pstmt.executeUpdate();

            response.put("success", true);
            response.put("message", "Transaction added successfully");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
        }
        return response;
    }

    public Map<String, Object> setGoals(Map<String, Object> goalsData) {
        Map<String, Object> response = new HashMap<>();
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            int userId = Integer.parseInt(goalsData.get("userId").toString());
            double savingGoal = Double.parseDouble(goalsData.get("savingGoal").toString());
            double spendingLimit = Double.parseDouble(goalsData.get("spendingLimit").toString());

            // Check if goals exist
            String checkSql = "SELECT COUNT(*) FROM goals WHERE user_id = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, userId);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            boolean exists = rs.getInt(1) > 0;

            String sql;
            if (exists) {
                sql = "UPDATE goals SET saving_goal = ?, spending_limit = ? WHERE user_id = ?";
            } else {
                sql = "INSERT INTO goals (user_id, saving_goal, spending_limit) VALUES (?, ?, ?)";
            }

            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setDouble(1, savingGoal);
            pstmt.setDouble(2, spendingLimit);
            pstmt.setInt(3, userId);
            pstmt.executeUpdate();

            response.put("success", true);
            response.put("message", "Goals updated successfully");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
        }
        return response;
    }

    public Map<String, Object> getUserSummary(int userId) {
        Map<String, Object> response = new HashMap<>();
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            
            // Get goals
            double savingGoal = 0, spendingLimit = 0;
            String goalsSql = "SELECT saving_goal, spending_limit FROM goals WHERE user_id = ?";
            PreparedStatement goalsStmt = conn.prepareStatement(goalsSql);
            goalsStmt.setInt(1, userId);
            ResultSet goalsRs = goalsStmt.executeQuery();
            if (goalsRs.next()) {
                savingGoal = goalsRs.getDouble("saving_goal");
                spendingLimit = goalsRs.getDouble("spending_limit");
            }

            // Get total income
            double totalIncome = 0;
            String incomeSql = "SELECT SUM(amount) AS total FROM transactions WHERE user_id = ? AND type = 'income'";
            PreparedStatement incomeStmt = conn.prepareStatement(incomeSql);
            incomeStmt.setInt(1, userId);
            ResultSet incomeRs = incomeStmt.executeQuery();
            if (incomeRs.next()) {
                totalIncome = incomeRs.getDouble("total");
            }

            // Get total expenses
            double totalExpense = 0;
            String expenseSql = "SELECT SUM(amount) AS total FROM transactions WHERE user_id = ? AND type = 'expense'";
            PreparedStatement expenseStmt = conn.prepareStatement(expenseSql);
            expenseStmt.setInt(1, userId);
            ResultSet expenseRs = expenseStmt.executeQuery();
            if (expenseRs.next()) {
                totalExpense = expenseRs.getDouble("total");
            }

            double actualSavings = totalIncome - totalExpense;

            response.put("success", true);
            response.put("totalIncome", totalIncome);
            response.put("totalExpense", totalExpense);
            response.put("actualSavings", actualSavings);
            response.put("savingGoal", savingGoal);
            response.put("spendingLimit", spendingLimit);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
        }
        return response;
    }

    public Map<String, Object> getRecentTransactions(int userId) {
        Map<String, Object> response = new HashMap<>();
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            String sql = "SELECT type, amount, description, date FROM transactions WHERE user_id = ? ORDER BY date DESC LIMIT 10";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            List<Map<String, Object>> transactions = new ArrayList<>();
            while (rs.next()) {
                Map<String, Object> transaction = new HashMap<>();
                transaction.put("type", rs.getString("type"));
                transaction.put("amount", rs.getDouble("amount"));
                transaction.put("description", rs.getString("description"));
                transaction.put("date", rs.getTimestamp("date").toString());
                transactions.add(transaction);
            }

            response.put("success", true);
            response.put("data", transactions);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
        }
        return response;
    }
}
