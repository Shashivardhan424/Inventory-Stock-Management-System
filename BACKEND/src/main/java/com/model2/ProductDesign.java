package com.model2;


import java.util.List;
import com.model1.Product;

public interface ProductDesign {


boolean addProduct(Product p);

List<Product> getAllProducts();

Product getProductById(int product_id);

boolean updateProduct(Product p);

boolean deleteProduct(int product_id);


}

