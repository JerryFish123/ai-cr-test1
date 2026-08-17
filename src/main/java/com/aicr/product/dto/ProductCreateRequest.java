package com.aicr.product.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * 商品新增请求（二次改造：强制 SKU / 类目，状态枚举校验）。
 */
public class ProductCreateRequest {

    @NotBlank(message = "SKU 编码不能为空")
    @Size(max = 64, message = "SKU 编码最长 64 字符")
    @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "SKU 仅允许字母、数字、下划线与中划线")
    private String skuCode;

    @NotBlank(message = "类目编码不能为空")
    @Size(max = 32, message = "类目编码最长 32 字符")
    private String categoryCode;

    @NotBlank(message = "商品名称不能为空")
    @Size(max = 128, message = "商品名称最长 128 字符")
    private String name;

    @Size(max = 512, message = "商品描述最长 512 字符")
    private String description;

    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于 0")
    private BigDecimal price;

    @NotNull(message = "库存不能为空")
    @Min(value = 0, message = "库存不能为负数")
    private Integer stock;

    /**
     * 允许：ON_SALE / OFF_SALE / DRAFT；缺省时服务端置为 ON_SALE。
     */
    @Size(max = 32, message = "状态最长 32 字符")
    @Pattern(
            regexp = "^(ON_SALE|OFF_SALE|DRAFT)?$",
            message = "状态仅允许 ON_SALE / OFF_SALE / DRAFT"
    )
    private String status;

    public String getSkuCode() {
        return skuCode;
    }

    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }

    public String getCategoryCode() {
        return categoryCode;
    }

    public void setCategoryCode(String categoryCode) {
        this.categoryCode = categoryCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
