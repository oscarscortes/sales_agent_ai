package com.oscar.sales.service;

import com.oscar.sales.entity.Product;
import com.oscar.sales.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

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
        sb.append("{\"productos\":[");
        for (int i = 0; i < products.size(); i++) {
            Product product = products.get(i);
            sb.append("{\"nombre\":\"").append(product.getName())
                    .append("\",\"precio\":").append(product.getBasePrice()).append("}");
            if (i < products.size() - 1) {
                sb.append(",");
            }
        }
        sb.append("]}");
        return sb.toString();

    }

    @Transactional(readOnly = true)
    public Optional<Product> findById(String id) {
        return this.productRepository.findById(id);
    }

}
