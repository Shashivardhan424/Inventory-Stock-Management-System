package com.model3;



import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;

import javax.sql.rowset.JdbcRowSet;

import com.jdbcCon.stock_jdbc_Rowset;
import com.model1.Category;
import com.model2.CategoryDesign;
import com.myconnection.my_stock_Con;
import com.myconnection.my_stock_Con;

public class CategoryImplement implements CategoryDesign {


@Override
public boolean addCategory(Category c) {

    String sql = "INSERT INTO categories "
            + "(category_name, description, status) VALUES (?, ?, ?)";

    try (Connection con = my_stock_Con.myowncon("inventory_db");
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, c.getCategory_name());
        ps.setString(2, c.getDescription());
        ps.setString(3, c.getStatus());

        return ps.executeUpdate() > 0;

    } catch (Exception e) {
        e.printStackTrace();
        return false;
    }
}

@Override
public List<Category> getAllCategories() {

    List<Category> categories = new ArrayList<>();

    try (JdbcRowSet jr = stock_jdbc_Rowset.myrowset("inventory_db")) {

        if (jr == null) {
            return categories;
        }

        jr.setCommand("SELECT * FROM categories");
        jr.execute();

        while (jr.next()) {

            Category c = new Category();

            c.setCategory_id(jr.getInt("category_id"));
            c.setCategory_name(jr.getString("category_name"));
            c.setDescription(jr.getString("description"));
            c.setStatus(jr.getString("status"));

            categories.add(c);
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return categories;
}

@Override
public Category getCategoryById(int category_id) {

    Category c = null;

    try (JdbcRowSet jr = stock_jdbc_Rowset.myrowset("inventory_db")) {

        if (jr == null) {
            return null;
        }

        jr.setCommand("SELECT * FROM categories WHERE category_id = ?");
        jr.setInt(1, category_id);
        jr.execute();

        if (jr.next()) {

            c = new Category();

            c.setCategory_id(jr.getInt("category_id"));
            c.setCategory_name(jr.getString("category_name"));
            c.setDescription(jr.getString("description"));
            c.setStatus(jr.getString("status"));
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return c;
}

@Override
public boolean updateCategory(Category c) {

    String sql = "UPDATE categories SET category_name = ?, "
            + "description = ?, status = ? WHERE category_id = ?";

    try (Connection con = my_stock_Con.myowncon("inventory_db");
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, c.getCategory_name());
        ps.setString(2, c.getDescription());
        ps.setString(3, c.getStatus());
        ps.setInt(4, c.getCategory_id());

        return ps.executeUpdate() > 0;

    } catch (Exception e) {
        e.printStackTrace();
        return false;
    }
}

@Override
public boolean deleteCategory(int category_id) {

    String sql = "DELETE FROM categories WHERE category_id = ?";

    try (Connection con = my_stock_Con.myowncon("inventory_db");
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, category_id);

        return ps.executeUpdate() > 0;

    } catch (Exception e) {
        e.printStackTrace();
        return false;
    }
}


}

