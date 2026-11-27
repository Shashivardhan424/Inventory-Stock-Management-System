
package com.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.myconnection.my_stock_Con;

public class SupplierController extends HttpServlet {

    private String escape(String value) {
        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }

    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try (Connection con =
                 my_stock_Con.myowncon("suppliers_db");
             PrintWriter out = response.getWriter()) {

            String sql =
                "SELECT supplier_id, supplier_name, company_name, " +
                "email, phone, address, status " +
                "FROM suppliers ORDER BY supplier_id DESC";

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            out.print("[");

            boolean first = true;

            while (rs.next()) {

                if (!first) {
                    out.print(",");
                }

                first = false;

                out.print("{");
                out.print("\"supplier_id\":" + rs.getInt("supplier_id") + ",");
                out.print("\"supplier_name\":\"" +
                    escape(rs.getString("supplier_name")) + "\",");
                out.print("\"company_name\":\"" +
                    escape(rs.getString("company_name")) + "\",");
                out.print("\"email\":\"" +
                    escape(rs.getString("email")) + "\",");
                out.print("\"phone\":\"" +
                    escape(rs.getString("phone")) + "\",");
                out.print("\"address\":\"" +
                    escape(rs.getString("address")) + "\",");
                out.print("\"status\":\"" +
                    escape(rs.getString("status")) + "\"");
                out.print("}");
            }

            out.print("]");

            rs.close();
            ps.close();

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().print(
                "{\"error\":\"Unable to fetch suppliers\"}");
            e.printStackTrace();
        }
    }

    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
                          throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        try (Connection con =
                 my_stock_Con.myowncon("suppliers_db")) {

            String sql;

            if ("add".equals(action)) {

                sql = "INSERT INTO suppliers " +
                      "(supplier_name, company_name, email, phone, address, status) " +
                      "VALUES (?, ?, ?, ?, ?, ?)";

                PreparedStatement ps = con.prepareStatement(sql);

                ps.setString(1, request.getParameter("supplier_name"));
                ps.setString(2, request.getParameter("company_name"));
                ps.setString(3, request.getParameter("email"));
                ps.setString(4, request.getParameter("phone"));
                ps.setString(5, request.getParameter("address"));

                String status = request.getParameter("status");

                if (status == null || status.trim().isEmpty()) {
                    status = "ACTIVE";
                }

                ps.setString(6, status);

                ps.executeUpdate();
                ps.close();

                response.getWriter().print(
                    "{\"message\":\"Supplier added successfully\"}");

            } else if ("edit".equals(action)) {

                sql = "UPDATE suppliers SET supplier_name=?, " +
                      "company_name=?, email=?, phone=?, address=?, status=? " +
                      "WHERE supplier_id=?";

                PreparedStatement ps = con.prepareStatement(sql);

                ps.setString(1, request.getParameter("supplier_name"));
                ps.setString(2, request.getParameter("company_name"));
                ps.setString(3, request.getParameter("email"));
                ps.setString(4, request.getParameter("phone"));
                ps.setString(5, request.getParameter("address"));
                ps.setString(6, request.getParameter("status"));
                ps.setInt(7, Integer.parseInt(
                    request.getParameter("supplier_id")));

                int count = ps.executeUpdate();
                ps.close();

                if (count > 0) {
                    response.getWriter().print(
                        "{\"message\":\"Supplier updated successfully\"}");
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    response.getWriter().print(
                        "{\"error\":\"Supplier not found\"}");
                }

            } else if ("status".equals(action)) {

                sql = "UPDATE suppliers SET status=? WHERE supplier_id=?";

                PreparedStatement ps = con.prepareStatement(sql);

                ps.setString(1, request.getParameter("status"));
                ps.setInt(2, Integer.parseInt(
                    request.getParameter("supplier_id")));

                int count = ps.executeUpdate();
                ps.close();

                if (count > 0) {
                    response.getWriter().print(
                        "{\"message\":\"Supplier status updated successfully\"}");
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    response.getWriter().print(
                        "{\"error\":\"Supplier not found\"}");
                }

            } else if ("delete".equals(action)) {

                sql = "DELETE FROM suppliers WHERE supplier_id=?";

                PreparedStatement ps = con.prepareStatement(sql);

                ps.setInt(1, Integer.parseInt(
                    request.getParameter("supplier_id")));

                int count = ps.executeUpdate();
                ps.close();

                if (count > 0) {
                    response.getWriter().print(
                        "{\"message\":\"Supplier deleted successfully\"}");
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    response.getWriter().print(
                        "{\"error\":\"Supplier not found\"}");
                }

            } else {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().print(
                    "{\"error\":\"Invalid action\"}");
            }

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().print(
                "{\"error\":\"Database operation failed. Check the server console.\"}");
            e.printStackTrace();
        }
    }
}

