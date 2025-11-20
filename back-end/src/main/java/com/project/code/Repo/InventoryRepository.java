package com.project.code.Repo;

import com.project.code.Model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    // Find inventory by product ID and store ID
    Inventory findByProductIdAndStoreId(Long productId, Long storeId);

    // Find all inventory records for a specific store
    List<Inventory> findByStoreId(Long storeId);

    // Delete all inventory records for a specific product
    @Modifying
    @Transactional
    void deleteByProductId(Long productId);
}