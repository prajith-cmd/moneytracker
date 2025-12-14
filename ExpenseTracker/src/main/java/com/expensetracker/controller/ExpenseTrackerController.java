package com.expensetracker.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import com.expensetracker.service.DatabaseService;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ExpenseTrackerController {

    @Autowired
    private DatabaseService databaseService;

    // 1. Add User - Connects to your AddUser.java logic
    @PostMapping("/addUser")
    public Map<String, Object> addUser(@RequestBody Map<String, String> userData) {
        return databaseService.addUser(userData);
    }

    // 2. Add Transaction - Connects to your AddTransaction.java logic
    @PostMapping("/addTransaction")
    public Map<String, Object> addTransaction(@RequestBody Map<String, Object> transactionData) {
        return databaseService.addTransaction(transactionData);
    }

    // 3. Set Goals - Connects to your goals logic
    @PostMapping("/setGoals")
    public Map<String, Object> setGoals(@RequestBody Map<String, Object> goalsData) {
        return databaseService.setGoals(goalsData);
    }

    // 4. Get Summary - Connects to your ViewSummary.java logic
    @GetMapping("/getSummary")
    public Map<String, Object> getSummary(@RequestParam int userId) {
        return databaseService.getUserSummary(userId);
    }

    // 5. Get Transactions - Connects to your transaction logic
    @GetMapping("/getTransactions")
    public Map<String, Object> getTransactions(@RequestParam int userId) {
        return databaseService.getRecentTransactions(userId);
    }

    // Test endpoint to check if backend is running
    @GetMapping("/test")
    public Map<String, String> test() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Expense Tracker Backend is running!");
        response.put("timestamp", new Date().toString());
        return response;
    }
}
