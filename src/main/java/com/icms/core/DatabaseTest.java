
package com.icms.core;

public class DatabaseTest {

    public static void main(String[] args) {
        if (DBConnection.testConnection()) {
            System.out.println("Database connected successfully!");
        } else {
            System.out.println("Database connection failed!");
        }
    }
}
