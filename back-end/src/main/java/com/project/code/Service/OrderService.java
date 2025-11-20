package com.project.code.Service;

import com.project.code.Model.*;
import com.project.code.Repo.*;
import com.project.code.Model.PlaceOrderRequestDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class OrderService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private OrderDetailsRepository orderDetailsRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    // 1. Save order method
    public void saveOrder(PlaceOrderRequestDTO placeOrderRequest) {
        // 2. Retrieve or create customer
        Customer customer = customerRepository.findByEmail(placeOrderRequest.getCustomerEmail());
        if (customer == null) {
            customer = new Customer(
                placeOrderRequest.getCustomerName(),
                placeOrderRequest.getCustomerEmail(),
                placeOrderRequest.getCustomerPhone()
            );
            customer = customerRepository.save(customer);
        }

        // 3. Retrieve store
        Store store = storeRepository.findById(placeOrderRequest.getStoreId())
        .orElseThrow(() -> new RuntimeException("Store not found with ID: " + placeOrderRequest.getStoreId()));
        if (store == null) {
            throw new RuntimeException("Store not found with ID: " + placeOrderRequest.getStoreId());
        }

        // 4. Create and save OrderDetails
        OrderDetails orderDetails = new OrderDetails(
            customer,
            store,
            placeOrderRequest.getTotalPrice(),
            LocalDateTime.now()
        );
        orderDetails = orderDetailsRepository.save(orderDetails);

        // 5. Process each item
        // Process each OrderItem from purchaseProduct
        for (PurchaseProductDTO item : placeOrderRequest.getPurchaseProduct()) {
            Product product = productRepository.findById(item.getId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPrice(item.getPrice());
            orderItem.setOrderDetails(orderDetails); // see next fix
            orderItemRepository.save(orderItem);
        }

    }
}