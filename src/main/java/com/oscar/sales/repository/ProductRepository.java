package com.oscar.sales.repository;

import com.oscar.sales.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, String> {
    Product findByName(String name);

    List<Product> findAllByActive(boolean active);

    Product findByNameLikeIgnoreCase(String name);
}
