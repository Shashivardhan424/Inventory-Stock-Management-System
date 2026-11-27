package com.model2;



import java.util.List;
import com.model1.Category;

public interface CategoryDesign {


boolean addCategory(Category c);

List<Category> getAllCategories();

Category getCategoryById(int category_id);

boolean updateCategory(Category c);

boolean deleteCategory(int category_id);


}

