package com.controller;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.model1.Product;
import com.model3.ProductImplement;

public class InventoryController extends HttpServlet {


private static final long serialVersionUID = 1L;

ProductImplement pi = new ProductImplement();

@Override
protected void doGet(HttpServletRequest request,
                     HttpServletResponse response)
        throws ServletException, IOException {

    String action = request.getParameter("action");

    response.setContentType("application/json");
    response.setCharacterEncoding("UTF-8");

    if ("list".equals(action)) {

        List<Product> products = pi.getAllProducts();

        response.getWriter().print("[");

        for (int i = 0; i < products.size(); i++) {

            Product p = products.get(i);

            if (i > 0) {
                response.getWriter().print(",");
            }

            response.getWriter().print(
                "{"
                + "\"id\":" + p.getProduct_id() + ","
                + "\"name\":\"" + escapeJSON(p.getProduct_name()) + "\","
                + "\"categoryId\":" + p.getCategory_id() + ","
                + "\"supplierId\":" + p.getSupplier_id() + ","
                + "\"description\":\"" + escapeJSON(p.getDescription()) + "\","
                + "\"price\":" + p.getPrice() + ","
                + "\"quantity\":" + p.getQuantity() + ","
                + "\"status\":\"" + escapeJSON(p.getStatus()) + "\""
                + "}"
            );
        }

        response.getWriter().print("]");

    } else {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        response.getWriter().print(
            "{\"message\":\"Invalid action\"}"
        );
    }
}

@Override
protected void doPost(HttpServletRequest request,
                      HttpServletResponse response)
        throws ServletException, IOException {

    String action = request.getParameter("action");

    response.setContentType("application/json");
    response.setCharacterEncoding("UTF-8");

    try {

        if ("add".equals(action)) {

            Product p = new Product();

            p.setProduct_name(request.getParameter("product_name"));
            p.setCategory_id(Integer.parseInt(
                request.getParameter("category_id")));
            p.setSupplier_id(Integer.parseInt(
                request.getParameter("supplier_id")));
            p.setDescription(request.getParameter("description"));
            p.setPrice(Double.parseDouble(
                request.getParameter("price")));
            p.setQuantity(Integer.parseInt(
                request.getParameter("quantity")));
            p.setStatus(request.getParameter("status"));

            boolean result = pi.addProduct(p);

            if (result) {
                response.getWriter().print(
                    "{\"success\":true,\"message\":\"Product added successfully\"}"
                );
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().print(
                    "{\"success\":false,\"message\":\"Failed to add product\"}"
                );
            }

        } 
        
        else if ("edit".equals(action)) {

            int productId = Integer.parseInt(
                request.getParameter("product_id")
            );

            String name = request.getParameter("product_name");
            int categoryId = Integer.parseInt(
                request.getParameter("category_id")
            );
            int supplierId = Integer.parseInt(
                request.getParameter("supplier_id")
            );

            String description = request.getParameter("description");
            double price = Double.parseDouble(
                request.getParameter("price")
            );
            int quantity = Integer.parseInt(
                request.getParameter("quantity")
            );

            String status = request.getParameter("status");

            Product p = new Product();

            p.setProduct_id(productId);
            p.setProduct_name(name);
            p.setCategory_id(categoryId);
            p.setSupplier_id(supplierId);
            p.setDescription(description);
            p.setPrice(price);
            p.setQuantity(quantity);
            p.setStatus(status);

            ProductImplement pi = new ProductImplement();

            boolean updated = pi.updateProduct(p);

            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            if (updated) {
                response.getWriter().write(
                    "{\"success\":true,\"message\":\"Product updated successfully\"}"
                );
            } else {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(
                    "{\"success\":false,\"message\":\"Product update failed\"}"
                );
            }
        }
        
        else if ("delete".equals(action)) {

            int productId = Integer.parseInt(
                request.getParameter("product_id")
            );

            ProductImplement pi = new ProductImplement();

            boolean deleted = pi.deleteProduct(productId);

            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            if (deleted) {
                response.getWriter().write(
                    "{\"success\":true,\"message\":\"Product deleted successfully\"}"
                );
            } else {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(
                    "{\"success\":false,\"message\":\"Product deletion failed\"}"
                );
            }
        }
        
        
        else {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().print(
                "{\"success\":false,\"message\":\"Invalid action\"}"
            );
        }

    } catch (NumberFormatException e) {

        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        response.getWriter().print(
            "{\"success\":false,\"message\":\"Invalid numeric input\"}"
        );
    }
}

private String escapeJSON(String value) {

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
