package com.model3;



import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;

import javax.sql.rowset.JdbcRowSet;

import com.jdbcCon.stock_jdbc_Rowset;
import com.model1.ActivityLog;
import com.model2.ActivityLogDesign;
import com.myconnection.my_stock_Con;


public class ActivityLogImplement implements ActivityLogDesign {

    // 1. ADD ACTIVITY LOG
    @Override
    public boolean addActivity(int user_id, String username,
            String module, String action, String description) {

        String sql = "INSERT INTO activity_logs "
                + "(user_id, username, module, action, description) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = my_stock_Con.myowncon("users_db");
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (user_id <= 0) {
                ps.setNull(1, java.sql.Types.INTEGER);
            } else {
                ps.setInt(1, user_id);
            }

            ps.setString(2, username);
            ps.setString(3, module);
            ps.setString(4, action);
            ps.setString(5, description);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 2. DISPLAY ALL ACTIVITY LOGS
    @Override
    public List<ActivityLog> getAllActivities() {

        List<ActivityLog> activities = new ArrayList<>();

        try (JdbcRowSet jr =
                stock_jdbc_Rowset.myrowset("users_db")) {

            if (jr == null) {
                return activities;
            }

            jr.setCommand(
                    "SELECT * FROM activity_logs "
                    + "ORDER BY activity_id DESC");

            jr.execute();

            while (jr.next()) {

                ActivityLog a = new ActivityLog();

                a.setActivity_id(jr.getInt("activity_id"));
                a.setUser_id(jr.getInt("user_id"));
                a.setUsername(jr.getString("username"));
                a.setModule(jr.getString("module"));
                a.setAction(jr.getString("action"));
                a.setDescription(jr.getString("description"));
                a.setActivity_date(
                        jr.getTimestamp("activity_date"));

                activities.add(a);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return activities;
    }

    // 3. DISPLAY ACTIVITIES BY USER ID
    @Override
    public List<ActivityLog> getActivitiesByUserId(int user_id) {

        List<ActivityLog> activities = new ArrayList<>();

        try (JdbcRowSet jr =
                stock_jdbc_Rowset.myrowset("users_db")) {

            if (jr == null) {
                return activities;
            }

            jr.setCommand(
                    "SELECT * FROM activity_logs "
                    + "WHERE user_id = ? "
                    + "ORDER BY activity_id DESC");

            jr.setInt(1, user_id);
            jr.execute();

            while (jr.next()) {

                ActivityLog a = new ActivityLog();

                a.setActivity_id(jr.getInt("activity_id"));
                a.setUser_id(jr.getInt("user_id"));
                a.setUsername(jr.getString("username"));
                a.setModule(jr.getString("module"));
                a.setAction(jr.getString("action"));
                a.setDescription(jr.getString("description"));
                a.setActivity_date(
                        jr.getTimestamp("activity_date"));

                activities.add(a);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return activities;
    }
}

