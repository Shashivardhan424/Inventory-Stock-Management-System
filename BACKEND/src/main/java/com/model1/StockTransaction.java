package com.model1;

import java.sql.Timestamp;

public class StockTransaction {

    private int transaction_id;
    private int product_id;
    private String transaction_type;
    private int quantity;
    private int previous_quantity;
    private int new_quantity;
    private String remarks;
    private int performed_by;
    private Timestamp transaction_date;

    public StockTransaction() {

    }

    public StockTransaction(int transaction_id, int product_id,
                            String transaction_type, int quantity,
                            int previous_quantity, int new_quantity,
                            String remarks, int performed_by,
                            Timestamp transaction_date) {

        this.transaction_id = transaction_id;
        this.product_id = product_id;
        this.transaction_type = transaction_type;
        this.quantity = quantity;
        this.previous_quantity = previous_quantity;
        this.new_quantity = new_quantity;
        this.remarks = remarks;
        this.performed_by = performed_by;
        this.transaction_date = transaction_date;
    }

    public int getTransaction_id() {
        return transaction_id;
    }

    public void setTransaction_id(int transaction_id) {
        this.transaction_id = transaction_id;
    }

    public int getProduct_id() {
        return product_id;
    }

    public void setProduct_id(int product_id) {
        this.product_id = product_id;
    }

    public String getTransaction_type() {
        return transaction_type;
    }

    public void setTransaction_type(String transaction_type) {
        this.transaction_type = transaction_type;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getPrevious_quantity() {
        return previous_quantity;
    }

    public void setPrevious_quantity(int previous_quantity) {
        this.previous_quantity = previous_quantity;
    }

    public int getNew_quantity() {
        return new_quantity;
    }

    public void setNew_quantity(int new_quantity) {
        this.new_quantity = new_quantity;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public int getPerformed_by() {
        return performed_by;
    }

    public void setPerformed_by(int performed_by) {
        this.performed_by = performed_by;
    }

    public Timestamp getTransaction_date() {
        return transaction_date;
    }

    public void setTransaction_date(Timestamp transaction_date) {
        this.transaction_date = transaction_date;
    }
}
