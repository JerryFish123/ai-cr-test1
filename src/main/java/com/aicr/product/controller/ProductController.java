package com.aicr.product.controller;

import com.aicr.product.dto.ProductCreateRequest;
import com.aicr.product.dto.ProductPageResponse;
import com.aicr.product.dto.ProductUpdateRequest;
import com.aicr.product.entity.Product;
import com.aicr.product.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * 查询商品列表（支持关键字 / 状态 / 类目分页筛选）。
     * GET /api/products?keyword=&status=&categoryCode=&page=0&size=20
     */
    @GetMapping
    public ProductPageResponse search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String categoryCode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return productService.search(keyword, status, categoryCode, page, size);
    }

    /**
     * 按 ID 查询单个商品。
     * GET /api/products/{id}
     */
    @GetMapping("/{id}")
    public Product getById(@PathVariable Long id) {
        return productService.getById(id);
    }

    /**
     * 新增商品（二次改造：必填 skuCode / categoryCode，SKU 唯一）。
     * POST /api/products
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(@Valid @RequestBody ProductCreateRequest request) {
        return productService.create(request);
    }

    /** 修改商品 */
    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @Valid @RequestBody ProductUpdateRequest request) {
        return productService.update(id, request);
    }

    /** 删除商品 */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        productService.delete(id);
    }
}
