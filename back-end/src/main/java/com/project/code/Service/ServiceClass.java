package com.project.code.Service;

import com.project.code.Model.Inventory;
import com.project.code.Model.Product;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ServiceClass {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ProductRepository productRepository;

    // 1. Validate if inventory record exists for product-store combo
    public boolean validateInventory(Inventory inventory) {
        Inventory existing = inventoryRepository.findByProductIdAndStoreId(
            inventory.getProduct().getId(),
            inventory.getStore().getId()
        );
        return existing == null;
    }

    // 2. Validate if product with same name exists
    public boolean validateProduct(Product product) {
        Product existing = productRepository.findByName(product.getName());
        return existing == null;
    }

    // 3. Validate if product exists by ID
    public boolean validateProductId(long id) {
        return productRepository.existsById(id);
    }

    // 4. Get inventory record for product-store combo
    public Inventory getInventoryId(Inventory inventory) {
        return inventoryRepository.findByProductIdAndStoreId(
            inventory.getProduct().getId(),
            inventory.getStore().getId()
        );
    }
}