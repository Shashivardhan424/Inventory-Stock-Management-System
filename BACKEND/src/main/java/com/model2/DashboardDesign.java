package com.model2;



import java.util.Map;

public interface DashboardDesign {


int getTotalProducts();

int getTotalCategories();

int getTotalSuppliers();

int getTotalStock();

int getLowStockCount();

Map<String, Integer> getDashboardSummary();


}
