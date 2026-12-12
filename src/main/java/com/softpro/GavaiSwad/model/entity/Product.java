package com.softpro.GavaiSwad.model.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Integer productId;

    @Column(name = "product_name")
    private String productName;

    @Column(name = "product_desc")
    private String productDesc;

    @ManyToOne
    @JoinColumn(name = "fk_cat_id")
    private Category category;

    @ManyToOne
    @JoinColumn(name = "fk_brand_id")
    private Brand brand;

    @Column(name = "product_qty")
    private Integer productQty;

    @Column(name = "product_cost_price")
    private Double productCostPrice;

    @Column(name = "product_rating")
    private Integer productRating;

    @Column(name = "product_image_sm")
    private String productImageSm;

    @Column(name = "product_image_lg")
    private String productImageLg;

    @Column(name = "product_selling_price")
    private Double productSellingPrice;

    @Column(name = "product_weight")
    private Double productWeight;

    @Column(name = "product_weight_type")
    private String productWeightType;

    @Column(name = "product_status")
    private String productStatus;

    public Product() {
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductDesc() {
        return productDesc;
    }

    public void setProductDesc(String productDesc) {
        this.productDesc = productDesc;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Brand getBrand() {
        return brand;
    }

    public void setBrand(Brand brand) {
        this.brand = brand;
    }

    public Integer getProductQty() {
        return productQty;
    }

    public void setProductQty(Integer productQty) {
        this.productQty = productQty;
    }

    public Double getProductCostPrice() {
        return productCostPrice;
    }

    public void setProductCostPrice(Double productCostPrice) {
        this.productCostPrice = productCostPrice;
    }

    public Integer getProductRating() {
        return productRating;
    }

    public void setProductRating(Integer productRating) {
        this.productRating = productRating;
    }

    public String getProductImageSm() {
        return productImageSm;
    }

    public void setProductImageSm(String productImageSm) {
        this.productImageSm = productImageSm;
    }

    public String getProductImageLg() {
        return productImageLg;
    }

    public void setProductImageLg(String productImageLg) {
        this.productImageLg = productImageLg;
    }

    public Double getProductSellingPrice() {
        return productSellingPrice;
    }

    public void setProductSellingPrice(Double productSellingPrice) {
        this.productSellingPrice = productSellingPrice;
    }

    public Double getProductWeight() {
        return productWeight;
    }

    public void setProductWeight(Double productWeight) {
        this.productWeight = productWeight;
    }

    public String getProductWeightType() {
        return productWeightType;
    }

    public void setProductWeightType(String productWeightType) {
        this.productWeightType = productWeightType;
    }

    public String getProductStatus() {
        return productStatus;
    }

    public void setProductStatus(String productStatus) {
        this.productStatus = productStatus;
    }
}