package com.oscar.sales.service;

import com.oscar.sales.entity.Product;
import com.oscar.sales.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public Product findByName(String productName) {
        return this.productRepository.findByName(productName);
    }

    @Transactional(readOnly = true)
    public Product findByNameLike(String productName) {
        return this.productRepository.findByNameLikeIgnoreCase(productName);
    }

    @Transactional(readOnly = true)
    public List<Product> findAllActive() {
        return this.productRepository.findAllByActive(true);
    }

    @Transactional(readOnly = true)
    public String findAllActiveResponse() {
        List<Product> products = this.findAllActive();
        StringBuilder sb = new StringBuilder();
        sb.append("Estos son los productos disponibles:\n");
        for (Product product : products) {
            sb.append("- ").append(product.getName()).append(": $").append(product.getBasePrice()).append("\n");
        }
        return sb.toString();
    }

}
