package com.project.code.Controller;

import com.project.code.Model.Inventory;
import com.project.code.Model.Product;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.ProductRepository;
import com.project.code.Service.ServiceClass;
import com.project.code.Model.CombinedRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ServiceClass serviceClass;

    // 3. Update inventory
    @PutMapping("/update")
    public Map<String, String> updateInventory(@RequestBody CombinedRequest request) {
        Map<String, String> response = new HashMap<>();
        Product product = request.getProduct();
        Inventory inventory = request.getInventory();

        if (!serviceClass.validateProductId(product.getId())) {
            response.put("message", "Invalid product ID.");
            return response;
        }

        Inventory existingInventory = serviceClass.getInventoryId(inventory);
        if (existingInventory != null) {
            existingInventory.setStockLevel(inventory.getStockLevel());
            inventoryRepository.save(existingInventory);
            response.put("message", "Inventory updated successfully.");
        } else {
            response.put("message", "No inventory data available for update.");
        }

        return response;
    }

    // 4. Save new inventory
    @PostMapping("/save")
    public Map<String, String> saveInventory(@RequestBody Inventory inventory) {
        Map<String, String> response = new HashMap<>();
        boolean isValid = serviceClass.validateInventory(inventory);

        if (!isValid) {
            response.put("message", "Inventory already exists.");
        } else {
            inventoryRepository.save(inventory);
            response.put("message", "Inventory saved successfully.");
        }

        return response;
    }

    // 5. Get all products for a store
    @GetMapping("/products/{storeId}")
    public Map<String, List<Product>> getAllProducts(@PathVariable Long storeId) {
        List<Inventory> inventories = inventoryRepository.findByStoreId(storeId);
        List<Product> products = new ArrayList<>();
        for (Inventory inv : inventories) {
            products.add(inv.getProduct());
        }
        Map<String, List<Product>> response = new HashMap<>();
        response.put("products", products);
        return response;
    }

    // 6. Filter products by category and name
    @GetMapping("/filter")
    public Map<String, List<Product>> getProductName(@RequestParam String category, @RequestParam String name) {
        List<Product> products;

        if ("null".equals(category) && "null".equals(name)) {
            products = productRepository.findAll();
        } else if ("null".equals(category)) {
            products = Collections.singletonList(productRepository.findByName(name));
        } else if ("null".equals(name)) {
            products = productRepository.findByCategory(category);
        } else {
            products = productRepository.findByCategory(category);
            products.removeIf(p -> !p.getName().equalsIgnoreCase(name));
        }

        Map<String, List<Product>> response = new HashMap<>();
        response.put("product", products);
        return response;
    }

    // 7. Search products by name within a store
    @GetMapping("/search")
    public Map<String, List<Product>> searchProduct(@RequestParam String name, @RequestParam Long storeId) {
        List<Product> products = productRepository.findByNameLike(storeId, name);
        Map<String, List<Product>> response = new HashMap<>();
        response.put("product", products);
        return response;
    }

    // 8. Remove product and related inventory
    @DeleteMapping("/remove/{productId}")
    public Map<String, String> removeProduct(@PathVariable Long productId) {
        Map<String, String> response = new HashMap<>();

        if (!serviceClass.validateProductId(productId)) {
            response.put("message", "Product not found.");
            return response;
        }

        productRepository.deleteById(productId);
        inventoryRepository.deleteByProductId(productId);
        response.put("message", "Product and related inventory deleted successfully.");
        return response;
    }

    // 9. Validate quantity availability
    @GetMapping("/validate")
    public boolean validateQuantity(@RequestParam Long productId, @RequestParam Long storeId, @RequestParam Integer quantity) {
        Inventory inventory = inventoryRepository.findByProductIdAndStoreId(productId, storeId);
        return inventory != null && inventory.getStockLevel() >= quantity;
    }
}