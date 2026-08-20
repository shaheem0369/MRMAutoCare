package com.mrmautocare.repository;

import com.mrmautocare.entity.SparePart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SparePartRepository extends JpaRepository<SparePart, Long> {
    List<SparePart> findByPartCodeContainingIgnoreCaseOrPartNameContainingIgnoreCase(String code, String name);
    @Query("select count(p) from SparePart p where p.quantityInStock <= p.reorderLevel")
    long countLowStock();
}
