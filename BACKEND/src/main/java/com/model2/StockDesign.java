package com.model2;



import java.util.List;
import com.model1.StockTransaction;

public interface StockDesign {


boolean addStock(int product_id, int quantity, String remarks, int performed_by);

boolean removeStock(int product_id, int quantity, String remarks, int performed_by);

List<StockTransaction> getAllTransactions();

List<StockTransaction> getTransactionsByProductId(int product_id);


}
