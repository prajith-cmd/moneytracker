package com.expensetracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ExpenseTrackerApplication {
    public static void main(String[] args) {
        SpringApplication.run(ExpenseTrackerApplication.class, args);
        System.out.println("✅ Expense Tracker Backend Started!");
        System.out.println("✅ Server running on: http://localhost:8080");
        System.out.println("✅ API available at: http://localhost:8080/api");
    }
}