package com.model3;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;

import javax.sql.rowset.JdbcRowSet;

import com.jdbcCon.stock_jdbc_Rowset;
import com.model1.Product;
import com.model2.ProductDesign;
import com.myconnection.my_stock_Con;

public class ProductImplement implements ProductDesign {


@Override
public boolean addProduct(Product p) {

    String sql = "INSERT INTO products "
            + "(product_name, category_id, supplier_id, description, price, quantity, status) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";

    try (Connection con = my_stock_Con.myowncon("inventory_db");
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, p.getProduct_name());
        ps.setInt(2, p.getCategory_id());
        ps.setInt(3, p.getSupplier_id());
        ps.setString(4, p.getDescription());
        ps.setDouble(5, p.getPrice());
        ps.setInt(6, p.getQuantity());
        ps.setString(7, p.getStatus());

        return ps.executeUpdate() > 0;

    } catch (Exception e) {
        e.printStackTrace();
        return false;
    }
}

@Override
public List<Product> getAllProducts() {

    List<Product> products = new ArrayList<>();

    try  {

        JdbcRowSet jr =stock_jdbc_Rowset.myrowset("inventory_db");

        jr.setCommand("SELECT * FROM products");
        jr.execute();

        while (jr.next()) {

            Product p = new Product();

            p.setProduct_id(jr.getInt("product_id"));
            p.setProduct_name(jr.getString("product_name"));
            p.setCategory_id(jr.getInt("category_id"));
            p.setSupplier_id(jr.getInt("supplier_id"));
            p.setDescription(jr.getString("description"));
            p.setPrice(jr.getDouble("price"));
            p.setQuantity(jr.getInt("quantity"));
            p.setStatus(jr.getString("status"));

            products.add(p);
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return products;
}

@Override
public Product getProductById(int product_id) {

    Product p = null;

    try {
    	JdbcRowSet jr =stock_jdbc_Rowset.myrowset("inventory_db");
        

        jr.setCommand("SELECT * FROM products WHERE product_id = ?");
        jr.setInt(1, product_id);
        jr.execute();

        if (jr.next()) {

            p = new Product();

            p.setProduct_id(jr.getInt("product_id"));
            p.setProduct_name(jr.getString("product_name"));
            p.setCategory_id(jr.getInt("category_id"));
            p.setSupplier_id(jr.getInt("supplier_id"));
            p.setDescription(jr.getString("description"));
            p.setPrice(jr.getDouble("price"));
            p.setQuantity(jr.getInt("quantity"));
            p.setStatus(jr.getString("status"));
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return p;
}

@Override
public boolean updateProduct(Product p) {

    String sql = "UPDATE products SET product_name=?, category_id=?, "
            + "supplier_id=?, description=?, price=?, quantity=?, status=? "
            + "WHERE product_id=?";

    try (Connection con = my_stock_Con.myowncon("inventory_db");
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, p.getProduct_name());
        ps.setInt(2, p.getCategory_id());
        ps.setInt(3, p.getSupplier_id());
        ps.setString(4, p.getDescription());
        ps.setDouble(5, p.getPrice());
        ps.setInt(6, p.getQuantity());
        ps.setString(7, p.getStatus());
        ps.setInt(8, p.getProduct_id());

        return ps.executeUpdate() > 0;

    } catch (Exception e) {
        e.printStackTrace();
        return false;
    }
}

@Override
public boolean deleteProduct(int product_id) {

    String sql = "DELETE FROM products WHERE product_id=?";

    try (Connection con = my_stock_Con.myowncon("inventory_db");
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, product_id);

        return ps.executeUpdate() > 0;

    } catch (Exception e) {
        e.printStackTrace();
        return false;
    }
}


}

