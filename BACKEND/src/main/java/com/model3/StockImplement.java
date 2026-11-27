package com.model3;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;
import javax.sql.rowset.JdbcRowSet;

import com.model1.StockTransaction;
import com.model2.StockDesign;
import com.myconnection.my_stock_Con;
import com.jdbcCon.stock_jdbc_Rowset;

public class StockImplement implements StockDesign {

    // 1. ADD STOCK
    @Override
    public boolean addStock(int product_id, int quantity,
            String remarks, int performed_by) {

        if (quantity <= 0) {
            System.out.println("Quantity must be greater than zero!");
            return false;
        }

        int previous_quantity = -1;

        try (JdbcRowSet jr =
                stock_jdbc_Rowset.myrowset("inventory_db")) {

            if (jr == null) {
                return false;
            }

            jr.setCommand(
                    "SELECT quantity FROM products WHERE product_id = ?");

            jr.setInt(1, product_id);
            jr.execute();

            if (jr.next()) {
                previous_quantity = jr.getInt("quantity");
            } else {
                System.out.println("Product not found!");
                return false;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        int new_quantity = previous_quantity + quantity;

        String updateSql =
                "UPDATE products SET quantity = ? WHERE product_id = ?";

        String insertSql =
                "INSERT INTO stock_transactions "
                + "(product_id, transaction_type, quantity, "
                + "previous_quantity, new_quantity, remarks, performed_by) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con =
                my_stock_Con.myowncon("inventory_db")) {

            con.setAutoCommit(false);

            try (PreparedStatement ps1 = con.prepareStatement(updateSql);
                 PreparedStatement ps2 = con.prepareStatement(insertSql)) {

                ps1.setInt(1, new_quantity);
                ps1.setInt(2, product_id);

                if (ps1.executeUpdate() == 0) {
                    con.rollback();
                    return false;
                }

                ps2.setInt(1, product_id);
                ps2.setString(2, "IN");
                ps2.setInt(3, quantity);
                ps2.setInt(4, previous_quantity);
                ps2.setInt(5, new_quantity);
                ps2.setString(6, remarks);
                ps2.setInt(7, performed_by);

                ps2.executeUpdate();

                con.commit();
                return true;

            } catch (Exception e) {
                con.rollback();
                throw e;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 2. REMOVE STOCK
    @Override
    public boolean removeStock(int product_id, int quantity,
            String remarks, int performed_by) {

        if (quantity <= 0) {
            System.out.println("Quantity must be greater than zero!");
            return false;
        }

        int previous_quantity = -1;

        try (JdbcRowSet jr =
                stock_jdbc_Rowset.myrowset("inventory_db")) {

            if (jr == null) {
                return false;
            }

            jr.setCommand(
                    "SELECT quantity FROM products WHERE product_id = ?");

            jr.setInt(1, product_id);
            jr.execute();

            if (jr.next()) {
                previous_quantity = jr.getInt("quantity");
            } else {
                System.out.println("Product not found!");
                return false;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        if (quantity > previous_quantity) {
            System.out.println("Insufficient stock!");
            return false;
        }

        int new_quantity = previous_quantity - quantity;

        String updateSql =
                "UPDATE products SET quantity = ? WHERE product_id = ?";

        String insertSql =
                "INSERT INTO stock_transactions "
                + "(product_id, transaction_type, quantity, "
                + "previous_quantity, new_quantity, remarks, performed_by) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con =
                my_stock_Con.myowncon("inventory_db")) {

            con.setAutoCommit(false);

            try (PreparedStatement ps1 = con.prepareStatement(updateSql);
                 PreparedStatement ps2 = con.prepareStatement(insertSql)) {

                ps1.setInt(1, new_quantity);
                ps1.setInt(2, product_id);

                if (ps1.executeUpdate() == 0) {
                    con.rollback();
                    return false;
                }

                ps2.setInt(1, product_id);
                ps2.setString(2, "OUT");
                ps2.setInt(3, quantity);
                ps2.setInt(4, previous_quantity);
                ps2.setInt(5, new_quantity);
                ps2.setString(6, remarks);
                ps2.setInt(7, performed_by);

                ps2.executeUpdate();

                con.commit();
                return true;

            } catch (Exception e) {
                con.rollback();
                throw e;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 3. DISPLAY ALL STOCK TRANSACTIONS
    @Override
    public List<StockTransaction> getAllTransactions() {

        List<StockTransaction> transactions = new ArrayList<>();

        try (JdbcRowSet jr =
                stock_jdbc_Rowset.myrowset("inventory_db")) {

            if (jr == null) {
                return transactions;
            }

            jr.setCommand(
                    "SELECT * FROM stock_transactions "
                    + "ORDER BY transaction_id DESC");

            jr.execute();

            while (jr.next()) {

                StockTransaction st = new StockTransaction();

                st.setTransaction_id(jr.getInt("transaction_id"));
                st.setProduct_id(jr.getInt("product_id"));
                st.setTransaction_type(jr.getString("transaction_type"));
                st.setQuantity(jr.getInt("quantity"));
                st.setPrevious_quantity(jr.getInt("previous_quantity"));
                st.setNew_quantity(jr.getInt("new_quantity"));
                st.setRemarks(jr.getString("remarks"));
                st.setPerformed_by(jr.getInt("performed_by"));
                st.setTransaction_date(jr.getTimestamp("transaction_date"));

                transactions.add(st);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return transactions;
    }

    // 4. DISPLAY TRANSACTIONS BY PRODUCT ID
    @Override
    public List<StockTransaction> getTransactionsByProductId(int product_id) {

        List<StockTransaction> transactions = new ArrayList<>();

        try (JdbcRowSet jr =
                stock_jdbc_Rowset.myrowset("inventory_db")) {

            if (jr == null) {
                return transactions;
            }

            jr.setCommand(
                    "SELECT * FROM stock_transactions "
                    + "WHERE product_id = ? "
                    + "ORDER BY transaction_id DESC");

            jr.setInt(1, product_id);
            jr.execute();

            while (jr.next()) {

                StockTransaction st = new StockTransaction();

                st.setTransaction_id(jr.getInt("transaction_id"));
                st.setProduct_id(jr.getInt("product_id"));
                st.setTransaction_type(jr.getString("transaction_type"));
                st.setQuantity(jr.getInt("quantity"));
                st.setPrevious_quantity(jr.getInt("previous_quantity"));
                st.setNew_quantity(jr.getInt("new_quantity"));
                st.setRemarks(jr.getString("remarks"));
                st.setPerformed_by(jr.getInt("performed_by"));
                st.setTransaction_date(jr.getTimestamp("transaction_date"));

                transactions.add(st);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return transactions;
    }
}


