package com.aicr.product.service;

import com.aicr.product.dto.ProductCreateRequest;
import com.aicr.product.dto.ProductPageResponse;
import com.aicr.product.dto.ProductUpdateRequest;
import com.aicr.product.entity.Product;
import com.aicr.product.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "商品不存在: " + id));
    }

    @Transactional(readOnly = true)
    public ProductPageResponse search(String keyword, String status, String categoryCode, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        Page<Product> result = productRepository.search(
                blankToNull(keyword),
                blankToNull(status),
                blankToNull(categoryCode),
                PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "updatedAt"))
        );
        return new ProductPageResponse(result.getContent(), result.getTotalElements(), safePage, safeSize);
    }

    @Transactional
    public Product create(ProductCreateRequest request) {
        String sku = request.getSkuCode().trim();
        if (productRepository.existsBySkuCode(sku)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "SKU 已存在: " + sku);
        }

        Product product = new Product();
        product.setSkuCode(sku);
        product.setCategoryCode(request.getCategoryCode().trim());
        product.setName(request.getName().trim());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setStatus(request.getStatus() == null || request.getStatus().isBlank()
                ? "ON_SALE"
                : request.getStatus().trim());
        return productRepository.save(product);
    }

    @Transactional
    public Product update(Long id, ProductUpdateRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "商品不存在: " + id));
        product.setName(request.getName().trim());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setStatus(request.getStatus().trim());
        return productRepository.save(product);
    }

    @Transactional
    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "商品不存在: " + id);
        }
        productRepository.deleteById(id);
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
