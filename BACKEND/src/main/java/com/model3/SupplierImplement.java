package com.model3;



import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;
import javax.sql.rowset.JdbcRowSet;

import com.jdbcCon.stock_jdbc_Rowset;
import com.model1.Supplier;
import com.model2.SupplierDesign;
import com.myconnection.my_stock_Con;


public class SupplierImplement implements SupplierDesign {

    @Override
    public boolean addSupplier(Supplier s) {

        String sql = "INSERT INTO suppliers "
                + "(supplier_name, company_name, email, phone, address, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = my_stock_Con.myowncon("suppliers_db");
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, s.getSupplier_name());
            ps.setString(2, s.getCompany_name());
            ps.setString(3, s.getEmail());
            ps.setString(4, s.getPhone());
            ps.setString(5, s.getAddress());
            ps.setString(6, s.getStatus());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Supplier> getAllSuppliers() {

        List<Supplier> suppliers = new ArrayList<>();

        try (JdbcRowSet jr = stock_jdbc_Rowset.myrowset("suppliers_db")) {

            if (jr == null) {
                return suppliers;
            }

            jr.setCommand("SELECT * FROM suppliers");
            jr.execute();

            while (jr.next()) {

                Supplier s = new Supplier();

                s.setSupplier_id(jr.getInt("supplier_id"));
                s.setSupplier_name(jr.getString("supplier_name"));
                s.setCompany_name(jr.getString("company_name"));
                s.setEmail(jr.getString("email"));
                s.setPhone(jr.getString("phone"));
                s.setAddress(jr.getString("address"));
                s.setStatus(jr.getString("status"));

                suppliers.add(s);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return suppliers;
    }

    @Override
    public Supplier getSupplierById(int supplier_id) {

        Supplier s = null;

        try (JdbcRowSet jr = stock_jdbc_Rowset.myrowset("suppliers_db")) {

            if (jr == null) {
                return null;
            }

            jr.setCommand(
                    "SELECT * FROM suppliers WHERE supplier_id = ?");

            jr.setInt(1, supplier_id);
            jr.execute();

            if (jr.next()) {

                s = new Supplier();

                s.setSupplier_id(jr.getInt("supplier_id"));
                s.setSupplier_name(jr.getString("supplier_name"));
                s.setCompany_name(jr.getString("company_name"));
                s.setEmail(jr.getString("email"));
                s.setPhone(jr.getString("phone"));
                s.setAddress(jr.getString("address"));
                s.setStatus(jr.getString("status"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return s;
    }

    @Override
    public boolean updateSupplier(Supplier s) {

        String sql = "UPDATE suppliers SET supplier_name = ?, "
                + "company_name = ?, email = ?, phone = ?, "
                + "address = ?, status = ? WHERE supplier_id = ?";

        try (Connection con = my_stock_Con.myowncon("suppliers_db");
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, s.getSupplier_name());
            ps.setString(2, s.getCompany_name());
            ps.setString(3, s.getEmail());
            ps.setString(4, s.getPhone());
            ps.setString(5, s.getAddress());
            ps.setString(6, s.getStatus());
            ps.setInt(7, s.getSupplier_id());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteSupplier(int supplier_id) {

        String sql = "DELETE FROM suppliers WHERE supplier_id = ?";

        try (Connection con = my_stock_Con.myowncon("suppliers_db");
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, supplier_id);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}


