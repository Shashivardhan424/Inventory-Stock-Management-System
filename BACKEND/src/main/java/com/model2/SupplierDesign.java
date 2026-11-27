package com.model2;



import java.util.List;
import com.model1.Supplier;

public interface SupplierDesign {


boolean addSupplier(Supplier s);

List<Supplier> getAllSuppliers();

Supplier getSupplierById(int supplier_id);

boolean updateSupplier(Supplier s);

boolean deleteSupplier(int supplier_id);


}

