package service;
import database.DBConnection;
import model.User;
import util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AuthService {

    public boolean register(User user) {

        try {

            Connection conn =
                    DBConnection.getConnection();

            String checkQuery =
                    "SELECT id FROM users " +
                            "WHERE username=? OR email=? OR phone=?";

            PreparedStatement checkStmt =
                    conn.prepareStatement(checkQuery);

            checkStmt.setString(1, user.getUsername());
            checkStmt.setString(2, user.getEmail());
            checkStmt.setString(3, user.getPhone());

            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                System.out.println(
                        "Username, email or phone already exists."
                );
                return false;
            }

            String hashedPassword =
                    PasswordUtil.hashPassword(
                            user.getPassword()
                    );

            String insertQuery =
                    "INSERT INTO users " +
                            "(full_name, username, email, phone, password_hash) " +
                            "VALUES (?, ?, ?, ?, ?)";

            PreparedStatement stmt =
                    conn.prepareStatement(insertQuery);

            stmt.setString(1, user.getFullName());
            stmt.setString(2, user.getUsername());
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getPhone());
            stmt.setString(5, hashedPassword);

            int rows = stmt.executeUpdate();

            return rows > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean login(
            String username,
            String password
    ) {

        try {

            Connection conn =
                    DBConnection.getConnection();

            String query =
                    "SELECT password_hash " +
                            "FROM users " +
                            "WHERE username=?";

            PreparedStatement stmt =
                    conn.prepareStatement(query);

            stmt.setString(1, username);

            ResultSet rs =
                    stmt.executeQuery();

            if (!rs.next()) {
                return false;
            }

            String storedHash =
                    rs.getString("password_hash");

            return PasswordUtil.verifyPassword(
                    password,
                    storedHash
            );

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}