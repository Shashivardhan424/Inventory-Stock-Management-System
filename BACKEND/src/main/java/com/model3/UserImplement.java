package com.model3;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;
import javax.sql.rowset.JdbcRowSet;

import com.jdbcCon.stock_jdbc_Rowset;
import com.model1.User;
import com.model2.UserDesign;
import com.myconnection.my_stock_Con;


public class UserImplement implements UserDesign {

    // 1. ADD USER
    @Override
    public boolean addUser(User u) {

        String sql = "INSERT INTO users "
                + "(username, email, password, role, status) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = my_stock_Con.myowncon("users_db");
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, u.getUsername());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPassword());
            ps.setString(4, u.getRole());
            ps.setString(5, u.getStatus());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 2. USER LOGIN
    @Override
    public User login(String username, String password) {

        User u = null;

        try (JdbcRowSet jr =
                stock_jdbc_Rowset.myrowset("users_db")) {

            if (jr == null) {
                return null;
            }

            jr.setCommand(
                    "SELECT * FROM users "
                    + "WHERE username = ? AND password = ? "
                    );

            jr.setString(1, username);
            jr.setString(2, password);

            jr.execute();

            if (jr.next()) {

                u = new User();

                u.setUser_id(jr.getInt("user_id"));
                u.setUsername(jr.getString("username"));
                u.setEmail(jr.getString("email"));
                u.setPassword(jr.getString("password"));
                u.setRole(jr.getString("role"));
                u.setStatus(jr.getString("status"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return u;
    }

    // 3. DISPLAY ALL USERS
    @Override
    public List<User> getAllUsers() {

        List<User> users = new ArrayList<>();

        try (JdbcRowSet jr =
                stock_jdbc_Rowset.myrowset("users_db")) {

            if (jr == null) {
                return users;
            }

            jr.setCommand("SELECT * FROM users");
            jr.execute();

            while (jr.next()) {

                User u = new User();

                u.setUser_id(jr.getInt("user_id"));
                u.setUsername(jr.getString("username"));
                u.setEmail(jr.getString("email"));
                u.setPassword(jr.getString("password"));
                u.setRole(jr.getString("role"));
                u.setStatus(jr.getString("status"));

                users.add(u);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return users;
    }

    // 4. SEARCH USER BY ID
    @Override
    public User getUserById(int user_id) {

        User u = null;

        try (JdbcRowSet jr =
                stock_jdbc_Rowset.myrowset("users_db")) {

            if (jr == null) {
                return null;
            }

            jr.setCommand(
                    "SELECT * FROM users WHERE user_id = ?");

            jr.setInt(1, user_id);
            jr.execute();

            if (jr.next()) {

                u = new User();

                u.setUser_id(jr.getInt("user_id"));
                u.setUsername(jr.getString("username"));
                u.setEmail(jr.getString("email"));
                u.setPassword(jr.getString("password"));
                u.setRole(jr.getString("role"));
                u.setStatus(jr.getString("status"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return u;
    }

    // 5. UPDATE USER
    @Override
    public boolean updateUser(User u) {

        String sql = "UPDATE users SET username = ?, "
                + "email = ?, password = ?, role = ?, "
                + "status = ? WHERE user_id = ?";

        try (Connection con = my_stock_Con.myowncon("users_db");
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, u.getUsername());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPassword());
            ps.setString(4, u.getRole());
            ps.setString(5, u.getStatus());
            ps.setInt(6, u.getUser_id());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 6. DELETE USER
    @Override
    public boolean deleteUser(int user_id) {

        String sql = "DELETE FROM users WHERE user_id = ?";

        try (Connection con = my_stock_Con.myowncon("users_db");
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, user_id);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}


