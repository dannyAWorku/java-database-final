package com.project.code.Controller;

import com.project.code.Model.Product;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.ProductRepository;
import com.project.code.Service.ServiceClass;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ServiceClass serviceClass;

    @Autowired
    private InventoryRepository inventoryRepository;

    // 3. Add a new product
    @PostMapping
    public Map<String, String> addProduct(@RequestBody Product product) {
        Map<String, String> response = new HashMap<>();
        try {
            if (!serviceClass.validateProduct(product)) {
                response.put("message", "Product with the same name already exists.");
            } else {
                productRepository.save(product);
                response.put("message", "Product added successfully.");
            }
        } catch (DataIntegrityViolationException e) {
            response.put("message", "SKU must be unique. Product not saved.");
        }
        return response;
    }

    // 4. Get product by ID
    @GetMapping("/product/{id}")
    public Map<String, Object> getProductbyId(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        Optional<Product> optionalProduct = productRepository.findById(id);

        if (optionalProduct.isPresent()) {
            response.put("products", optionalProduct.get());
        } else {
            response.put("products", "Product not found with ID: " + id);
        }

        return response;
    }

    // 5. Update product
    @PutMapping
    public Map<String, String> updateProduct(@RequestBody Product product) {
        productRepository.save(product);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Product updated successfully.");
        return response;
    }

    // 6. Filter products by category and name
    @GetMapping("/category/{name}/{category}")
    public Map<String, Object> filterbyCategoryProduct(@PathVariable String name, @PathVariable String category) {
        List<Product> products;
        if ("null".equals(name) && "null".equals(category)) {
            products = productRepository.findAll();
        } else if ("null".equals(name)) {
            products = productRepository.findByCategory(category);
        } else if ("null".equals(category)) {
            products = Collections.singletonList(productRepository.findByName(name));
        } else {
            products = productRepository.findByCategory(category);
            products.removeIf(p -> !p.getName().equalsIgnoreCase(name));
        }
        Map<String, Object> response = new HashMap<>();
        response.put("products", products);
        return response;
    }

    // 7. List all products
    @GetMapping
    public Map<String, Object> listProduct() {
        Map<String, Object> response = new HashMap<>();
        response.put("products", productRepository.findAll());
        return response;
    }

    // 8. Filter products by category and store ID
    @GetMapping("/filter/{category}/{storeid}")
    public Map<String, Object> getProductbyCategoryAndStoreId(@PathVariable String category, @PathVariable Long storeid) {
        List<Product> products = productRepository.findByCategory(category);
        products.removeIf(p -> inventoryRepository.findByProductIdAndStoreId(p.getId(), storeid) == null);
        Map<String, Object> response = new HashMap<>();
        response.put("product", products);
        return response;
    }

    // 9. Delete product by ID
    @DeleteMapping("/{id}")
    public Map<String, String> deleteProduct(@PathVariable Long id) {
        Map<String, String> response = new HashMap<>();
        if (!serviceClass.validateProductId(id)) {
            response.put("message", "Product not found.");
        } else {
            inventoryRepository.deleteByProductId(id);
            productRepository.deleteById(id);
            response.put("message", "Product and related inventory deleted successfully.");
        }
        return response;
    }

    // 10. Search products by name
    @GetMapping("/searchProduct/{name}")
    public Map<String, Object> searchProduct(@PathVariable String name) {
        List<Product> products = productRepository.findBySubName(name);
        Map<String, Object> response = new HashMap<>();
        response.put("products", products);
        return response;
    }
}