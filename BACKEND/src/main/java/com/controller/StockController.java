package com.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;



import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.myconnection.my_stock_Con;


public class StockController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json;charset=UTF-8");

        String action = request.getParameter("action");

        try (Connection con =
                my_stock_Con.myowncon("inventory_db");
             PrintWriter out = response.getWriter()) {

            if ("inventory".equals(action)) {

                String sql = "SELECT product_id, product_name, quantity "
                           + "FROM products ORDER BY product_id";

                try (PreparedStatement ps = con.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {

                    StringBuilder json = new StringBuilder("[");
                    boolean first = true;

                    while (rs.next()) {
                        if (!first) {
                            json.append(",");
                        }

                        json.append("{")
                            .append("\"id\":").append(rs.getInt("product_id"))
                            .append(",\"name\":\"")
                            .append(escapeJson(rs.getString("product_name")))
                            .append("\",\"quantity\":")
                            .append(rs.getInt("quantity"))
                            .append("}");

                        first = false;
                    }

                    json.append("]");
                    out.print(json);
                }

            } else if ("transactions".equals(action)) {

                String sql =
                    "SELECT st.transaction_id, st.product_id, p.product_name, "
                  + "st.transaction_type, st.quantity, st.transaction_date, "
                  + "st.remarks FROM stock_transactions st "
                  + "JOIN products p ON st.product_id = p.product_id "
                  + "ORDER BY st.transaction_date DESC, st.transaction_id DESC";

                try (PreparedStatement ps = con.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {

                    StringBuilder json = new StringBuilder("[");
                    boolean first = true;

                    while (rs.next()) {
                        if (!first) {
                            json.append(",");
                        }

                        json.append("{")
                            .append("\"id\":").append(rs.getInt("transaction_id"))
                            .append(",\"productId\":").append(rs.getInt("product_id"))
                            .append(",\"productName\":\"")
                            .append(escapeJson(rs.getString("product_name")))
                            .append("\",\"type\":\"")
                            .append(escapeJson(rs.getString("transaction_type")))
                            .append("\",\"quantity\":")
                            .append(rs.getInt("quantity"))
                            .append(",\"date\":\"")
                            .append(rs.getTimestamp("transaction_date").toString())
                            .append("\",\"remarks\":\"")
                            .append(escapeJson(rs.getString("remarks")))
                            .append("\"}");

                        first = false;
                    }

                    json.append("]");
                    out.print(json);
                }

            } else if ("statistics".equals(action)) {

                String sql =
                    "SELECT "
                  + "(SELECT COALESCE(SUM(quantity),0) FROM products) AS total_stock, "
                  + "(SELECT COALESCE(SUM(quantity),0) FROM stock_transactions "
                  + "WHERE transaction_type='STOCK_IN') AS total_in, "
                  + "(SELECT COALESCE(SUM(quantity),0) FROM stock_transactions "
                  + "WHERE transaction_type='STOCK_OUT') AS total_out, "
                  + "(SELECT COUNT(*) FROM stock_transactions) AS total_transactions";

                try (PreparedStatement ps = con.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        out.print("{"
                            + "\"totalStock\":" + rs.getLong("total_stock") + ","
                            + "\"totalStockIn\":" + rs.getLong("total_in") + ","
                            + "\"totalStockOut\":" + rs.getLong("total_out") + ","
                            + "\"totalTransactions\":" + rs.getLong("total_transactions")
                            + "}");
                    }
                }

            } else {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"message\":\"Invalid action\"}");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().print(
                "{\"message\":\"Unable to retrieve stock data\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json;charset=UTF-8");

        String productValue = request.getParameter("productId");
        String type = request.getParameter("type");
        String quantityValue = request.getParameter("quantity");
        String remarks = request.getParameter("remarks");
        String performedByValue = request.getParameter("performedBy");

        try (PrintWriter out = response.getWriter()) {

            int productId;
            int quantity;
            int performedBy = 1;

            try {
                productId = Integer.parseInt(productValue);
                quantity = Integer.parseInt(quantityValue);

                if (performedByValue != null
                        && !performedByValue.trim().isEmpty()) {
                    performedBy = Integer.parseInt(performedByValue);
                }

            } catch (Exception e) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"message\":\"Invalid product or quantity\"}");
                return;
            }

            if (productId <= 0 || quantity <= 0
                    || (!"IN".equals(type) && !"OUT".equals(type))) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"message\":\"Invalid stock details\"}");
                return;
            }

            try (Connection con =
                    my_stock_Con.myowncon("inventory_db")) {

                con.setAutoCommit(false);

                try {
                    int previousQuantity;

                    String selectSql =
                        "SELECT quantity FROM products "
                      + "WHERE product_id=? FOR UPDATE";

                    try (PreparedStatement ps =
                            con.prepareStatement(selectSql)) {

                        ps.setInt(1, productId);

                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                con.rollback();
                                response.setStatus(
                                    HttpServletResponse.SC_NOT_FOUND);
                                out.print(
                                    "{\"message\":\"Product not found\"}");
                                return;
                            }

                            previousQuantity = rs.getInt("quantity");
                        }
                    }

                    int newQuantity;

                    if ("IN".equals(type)) {
                        newQuantity = Math.addExact(previousQuantity, quantity);
                    } else {
                        if (quantity > previousQuantity) {
                            con.rollback();
                            response.setStatus(
                                HttpServletResponse.SC_BAD_REQUEST);
                            out.print(
                                "{\"message\":\"Insufficient stock\"}");
                            return;
                        }

                        newQuantity = previousQuantity - quantity;
                    }

                    String updateSql =
                        "UPDATE products SET quantity=? WHERE product_id=?";

                    try (PreparedStatement ps =
                            con.prepareStatement(updateSql)) {

                        ps.setInt(1, newQuantity);
                        ps.setInt(2, productId);
                        ps.executeUpdate();
                    }

                    String transactionSql =
                        "INSERT INTO stock_transactions "
                      + "(product_id, transaction_type, quantity, "
                      + "previous_quantity, new_quantity, remarks, performed_by) "
                      + "VALUES (?, ?, ?, ?, ?, ?, ?)";

                    try (PreparedStatement ps =
                            con.prepareStatement(transactionSql)) {

                        ps.setInt(1, productId);
                        ps.setString(2,
                            "IN".equals(type) ? "STOCK_IN" : "STOCK_OUT");
                        ps.setInt(3, quantity);
                        ps.setInt(4, previousQuantity);
                        ps.setInt(5, newQuantity);
                        ps.setString(6, remarks);
                        ps.setInt(7, performedBy);

                        ps.executeUpdate();
                    }

                    con.commit();

                    out.print("{"
                        + "\"success\":true,"
                        + "\"previousQuantity\":" + previousQuantity + ","
                        + "\"newQuantity\":" + newQuantity + ","
                        + "\"message\":\"Stock transaction saved successfully\""
                        + "}");

                } catch (Exception e) {
                    con.rollback();
                    throw e;
                } finally {
                    con.setAutoCommit(true);
                }

            } catch (Exception e) {
                e.printStackTrace();
                response.setStatus(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print(
                    "{\"message\":\"Unable to save stock transaction\"}");
            }
        }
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

