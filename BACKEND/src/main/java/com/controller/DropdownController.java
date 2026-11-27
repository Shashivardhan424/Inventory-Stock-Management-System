package com.controller;


import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.myconnection.my_stock_Con;


public class DropdownController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String type = request.getParameter("type");

        try {
            Connection con;
            String sql;

            if ("categories".equals(type)) {

                con = my_stock_Con.myowncon("inventory_db");

                sql = "SELECT category_id, category_name "
                    + "FROM categories WHERE status = 'ACTIVE'";

            } else if ("suppliers".equals(type)) {

                con = my_stock_Con.myowncon("suppliers_db");

                sql = "SELECT supplier_id, supplier_name, company_name "
                    + "FROM suppliers WHERE status = 'ACTIVE'";

            } else {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(
                    "{\"success\":false,\"message\":\"Invalid type\"}"
                );
                return;
            }

            List<String> results = new ArrayList<>();

            try (Connection connection = con;
                 PreparedStatement ps = connection.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    if ("categories".equals(type)) {

                        results.add(
                            "{\"id\":" + rs.getInt("category_id")
                            + ",\"name\":\""
                            + escapeJSON(rs.getString("category_name"))
                            + "\"}"
                        );

                    } else {

                        results.add(
                            "{\"id\":" + rs.getInt("supplier_id")
                            + ",\"name\":\""
                            + escapeJSON(rs.getString("supplier_name"))
                            + "\",\"company\":\""
                            + escapeJSON(rs.getString("company_name"))
                            + "\"}"
                        );
                    }
                }
            }

            response.getWriter().write(
                "[" + String.join(",", results) + "]"
            );

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );

            response.getWriter().write(
                "{\"success\":false,\"message\":\"Unable to load dropdown data\"}"
            );
        }
    }

    private String escapeJSON(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"");
    }
}
