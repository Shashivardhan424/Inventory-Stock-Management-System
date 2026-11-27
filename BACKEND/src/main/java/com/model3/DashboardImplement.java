package com.model3;


import java.util.HashMap;
import java.util.Map;

import javax.sql.rowset.JdbcRowSet;

import com.jdbcCon.stock_jdbc_Rowset;

import com.model2.DashboardDesign;


public class DashboardImplement implements DashboardDesign {

    // 1. TOTAL PRODUCTS
    @Override
    public int getTotalProducts() {

        int total = 0;

        try (JdbcRowSet jr =
                stock_jdbc_Rowset.myrowset("inventory_db")) {

            if (jr == null) {
                return 0;
            }

            jr.setCommand("SELECT COUNT(*) AS total FROM products");
            jr.execute();

            if (jr.next()) {
                total = jr.getInt("total");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return total;
    }

    // 2. TOTAL CATEGORIES
    @Override
    public int getTotalCategories() {

        int total = 0;

        try (JdbcRowSet jr =
                stock_jdbc_Rowset.myrowset("inventory_db")) {

            if (jr == null) {
                return 0;
            }

            jr.setCommand("SELECT COUNT(*) AS total FROM categories");
            jr.execute();

            if (jr.next()) {
                total = jr.getInt("total");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return total;
    }

    // 3. TOTAL SUPPLIERS
    @Override
    public int getTotalSuppliers() {

        int total = 0;

        try (JdbcRowSet jr =
                stock_jdbc_Rowset.myrowset("suppliers_db")) {

            if (jr == null) {
                return 0;
            }

            jr.setCommand("SELECT COUNT(*) AS total FROM suppliers");
            jr.execute();

            if (jr.next()) {
                total = jr.getInt("total");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return total;
    }

    // 4. TOTAL STOCK QUANTITY
    @Override
    public int getTotalStock() {

        int total = 0;

        try (JdbcRowSet jr =
                stock_jdbc_Rowset.myrowset("inventory_db")) {

            if (jr == null) {
                return 0;
            }

            jr.setCommand(
                    "SELECT COALESCE(SUM(quantity), 0) AS total "
                    + "FROM products");

            jr.execute();

            if (jr.next()) {
                total = jr.getInt("total");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return total;
    }

    // 5. LOW-STOCK PRODUCT COUNT
    @Override
    public int getLowStockCount() {

        int total = 0;

        try (JdbcRowSet jr =
                stock_jdbc_Rowset.myrowset("inventory_db")) {

            if (jr == null) {
                return 0;
            }

            jr.setCommand(
                    "SELECT COUNT(*) AS total FROM products "
                    + "WHERE quantity <= 10 AND status = 'ACTIVE'");

            jr.execute();

            if (jr.next()) {
                total = jr.getInt("total");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return total;
    }

    // 6. COMPLETE DASHBOARD SUMMARY
    @Override
    public Map<String, Integer> getDashboardSummary() {

        Map<String, Integer> summary = new HashMap<>();

        summary.put("totalProducts", getTotalProducts());
        summary.put("totalCategories", getTotalCategories());
        summary.put("totalSuppliers", getTotalSuppliers());
        summary.put("totalStock", getTotalStock());
        summary.put("lowStockCount", getLowStockCount());

        return summary;
    }
}


