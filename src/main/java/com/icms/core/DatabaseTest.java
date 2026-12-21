
package com.icms.core;

public class DatabaseTest {

    public static void main(String[] args) {

        if (DBConnection.testConnection()) {
            System.out.println("DATABASE CONNECTION SUCCESSFUL!");
        } else {
            System.out.println("DATABASE CONNECTION FAILED!");
        }
    }
}
