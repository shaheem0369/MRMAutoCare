package com.mrmautocare.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Entity
@Table(name = "SPARE_PART")
public class SparePart extends BaseOracleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "part_seq")
    @SequenceGenerator(name = "part_seq", sequenceName = "SEQ_SPARE_PART", allocationSize = 1)
    @Column(name = "spare_part_id")
    private Long id;

    @NotBlank @Size(max = 40)
    @Column(name = "part_code", nullable = false, unique = true, length = 40)
    private String partCode;

    @NotBlank @Size(max = 120)
    @Column(name = "part_name", nullable = false, length = 120)
    private String partName;

    @Size(max = 300)
    @Column(name = "description", length = 300)
    private String description;

    @NotNull @DecimalMin("0.00")
    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice = BigDecimal.ZERO;

    @NotNull @PositiveOrZero
    @Column(name = "quantity_in_stock", nullable = false)
    private Integer quantityInStock = 0;

    @NotNull @PositiveOrZero
    @Column(name = "reorder_level", nullable = false)
    private Integer reorderLevel = 5;

    @Size(max = 120)
    @Column(name = "supplier_name", length = 120)
    private String supplierName;

    public boolean isLowStock() { return quantityInStock != null && reorderLevel != null && quantityInStock <= reorderLevel; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPartCode() { return partCode; }
    public void setPartCode(String partCode) { this.partCode = partCode == null ? null : partCode.toUpperCase(); }
    public String getPartName() { return partName; }
    public void setPartName(String partName) { this.partName = partName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public Integer getQuantityInStock() { return quantityInStock; }
    public void setQuantityInStock(Integer quantityInStock) { this.quantityInStock = quantityInStock; }
    public Integer getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(Integer reorderLevel) { this.reorderLevel = reorderLevel; }
    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
}
