
package com.controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.myconnection.my_stock_Con;


public class CategoryController extends HttpServlet {

    // GET: Display all categories
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        StringBuilder json = new StringBuilder();
        json.append("[");

        try (Connection con =
                 my_stock_Con.myowncon("inventory_db")) {

            String sql = "SELECT category_id, category_name, "
                       + "description, status, created_at "
                       + "FROM categories ORDER BY category_id";

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                boolean first = true;

                while (rs.next()) {

                    if (!first) {
                        json.append(",");
                    }

                    json.append("{");

                    json.append("\"category_id\":")
                        .append(rs.getInt("category_id")).append(",");

                    json.append("\"category_name\":\"")
                        .append(escapeJson(rs.getString("category_name")))
                        .append("\",");

                    json.append("\"description\":\"")
                        .append(escapeJson(rs.getString("description")))
                        .append("\",");

                    json.append("\"status\":\"")
                        .append(escapeJson(rs.getString("status")))
                        .append("\",");

                    Timestamp createdAt = rs.getTimestamp("created_at");

                    json.append("\"created_at\":\"")
                        .append(createdAt == null ? "" : createdAt.toString())
                        .append("\"");

                    json.append("}");

                    first = false;
                }
            }

            json.append("]");
            response.getWriter().write(json.toString());

        } catch (Exception e) {

            response.setStatus(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR);

            response.getWriter().write(
                "{\"success\":false,\"message\":\"Failed to load categories\"}");

            e.printStackTrace();
        }
    }


    // POST: Add, Edit, Change Status, Delete
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        try (Connection con =
                 my_stock_Con.myowncon("inventory_db")) {

            if ("add".equals(action)) {

                String name = request.getParameter("category_name");
                String description = request.getParameter("description");

                if (name == null || name.trim().isEmpty()) {
                    sendMessage(response, 400,
                        false, "Category name is required");
                    return;
                }

                String sql = "INSERT INTO categories "
                           + "(category_name, description, status) "
                           + "VALUES (?, ?, 'ACTIVE')";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, name.trim());
                    ps.setString(2, description);

                    ps.executeUpdate();
                }

                sendMessage(response, 200,
                    true, "Category added successfully");


            } else if ("edit".equals(action)) {

                String idText = request.getParameter("category_id");
                String name = request.getParameter("category_name");
                String description = request.getParameter("description");

                if (idText == null || name == null ||
                    name.trim().isEmpty()) {

                    sendMessage(response, 400,
                        false, "Category ID and name are required");
                    return;
                }

                int id = Integer.parseInt(idText);

                String sql = "UPDATE categories SET category_name=?, "
                           + "description=? WHERE category_id=?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, name.trim());
                    ps.setString(2, description);
                    ps.setInt(3, id);

                    int rows = ps.executeUpdate();

                    if (rows > 0) {
                        sendMessage(response, 200,
                            true, "Category updated successfully");
                    } else {
                        sendMessage(response, 404,
                            false, "Category not found");
                    }
                }


            } else if ("status".equals(action)) {

                String idText = request.getParameter("category_id");
                String status = request.getParameter("status");

                if (idText == null ||
                    (!"ACTIVE".equals(status) &&
                     !"INACTIVE".equals(status))) {

                    sendMessage(response, 400,
                        false, "Invalid category ID or status");
                    return;
                }

                int id = Integer.parseInt(idText);

                String sql = "UPDATE categories SET status=? "
                           + "WHERE category_id=?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, status);
                    ps.setInt(2, id);

                    int rows = ps.executeUpdate();

                    sendMessage(response, 200,
                        rows > 0, rows > 0
                        ? "Status updated successfully"
                        : "Category not found");
                }


            } else if ("delete".equals(action)) {

                String idText = request.getParameter("category_id");

                if (idText == null) {
                    sendMessage(response, 400,
                        false, "Category ID is required");
                    return;
                }

                int id = Integer.parseInt(idText);

                String sql = "DELETE FROM categories WHERE category_id=?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, id);

                    int rows = ps.executeUpdate();

                    sendMessage(response, 200,
                        rows > 0, rows > 0
                        ? "Category deleted successfully"
                        : "Category not found");
                }


            } else {

                sendMessage(response, 400,
                    false, "Invalid action");
            }

        } catch (java.sql.SQLIntegrityConstraintViolationException e) {

            sendMessage(response, 409, false,
                "Category name already exists or is being used by products");

        } catch (NumberFormatException e) {

            sendMessage(response, 400, false,
                "Invalid category ID");

        } catch (Exception e) {

            sendMessage(response, 500, false,
                "Operation failed");

            e.printStackTrace();
        }
    }


    // Create a JSON response without Gson
    private void sendMessage(HttpServletResponse response,
                             int status,
                             boolean success,
                             String message) throws IOException {

        response.setStatus(status);

        response.getWriter().write(
            "{\"success\":" + success +
            ",\"message\":\"" + escapeJson(message) + "\"}");
    }


    
    private String escapeJson(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
    }
}

