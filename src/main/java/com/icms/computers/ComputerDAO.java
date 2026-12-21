package com.icms.computers;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.icms.core.DBConnection;

public class ComputerDAO {

    // ADD COMPUTER
    public boolean addComputer(Computer computer) {
        String sql = "INSERT INTO computers "
                   + "(computer_name, specifications, status) "
                   + "VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, computer.getComputerName());
            stmt.setString(2, computer.getSpecifications());
            stmt.setString(3, computer.getStatus());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error adding computer: " + e.getMessage());
            return false;
        }
    }

    // GET ALL COMPUTERS
    public List<Computer> getAllComputers() {
        List<Computer> computers = new ArrayList<>();

        String sql = "SELECT * FROM computers ORDER BY computer_id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Computer computer = new Computer(
                    rs.getInt("computer_id"),
                    rs.getString("computer_name"),
                    rs.getString("specifications"),
                    rs.getString("status")
                );

                computers.add(computer);
            }

        } catch (SQLException e) {
            System.err.println("Error retrieving computers: " + e.getMessage());
        }

        return computers;
    }

    // UPDATE COMPUTER
    public boolean updateComputer(Computer computer) {
        String sql = "UPDATE computers SET computer_name = ?, "
                   + "specifications = ?, status = ? "
                   + "WHERE computer_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, computer.getComputerName());
            stmt.setString(2, computer.getSpecifications());
            stmt.setString(3, computer.getStatus());
            stmt.setInt(4, computer.getComputerId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error updating computer: " + e.getMessage());
            return false;
        }
    }

    // DELETE COMPUTER
    public boolean deleteComputer(int computerId) {
        String sql = "DELETE FROM computers WHERE computer_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, computerId);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting computer: " + e.getMessage());
            return false;
        }
    }

    // SEARCH COMPUTER
    public List<Computer> searchComputers(String keyword) {
        List<Computer> computers = new ArrayList<>();

        String sql = "SELECT * FROM computers "
                   + "WHERE computer_name LIKE ? "
                   + "OR specifications LIKE ? "
                   + "OR status LIKE ? "
                   + "ORDER BY computer_id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            stmt.setString(1, search);
            stmt.setString(2, search);
            stmt.setString(3, search);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    computers.add(new Computer(
                        rs.getInt("computer_id"),
                        rs.getString("computer_name"),
                        rs.getString("specifications"),
                        rs.getString("status")
                    ));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error searching computers: " + e.getMessage());
        }

        return computers;
    }
}

