package ru.ulstu.is.server.api.Dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;

public class ProductDto {
    @JsonProperty(access = Access.READ_ONLY)
    private String id;
    private String name;
    private int price;
    private String description;
    private String imageUrl;
    private int quantity;
    private String categoryId;
    private String brandId;
    @JsonProperty(access = Access.READ_ONLY)
    private CategoryDto category;
    @JsonProperty(access = Access.READ_ONLY)
    private BrandDto brand;
    private boolean inStock;

    public ProductDto(String id, String name, int price, String description, String imageUrl, int quantity,
            String categoryId, String brandId, boolean inStock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.description = description;
        this.imageUrl = imageUrl;
        this.quantity = quantity;
        this.categoryId = categoryId;
        this.brandId = brandId;
        this.inStock = inStock;
    }
    // далее геттеры и сеттеры

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getBrandId() {
        return brandId;
    }

    public void setBrandId(String brandId) {

        this.brandId = brandId;
    }

    public CategoryDto getCategory() {
        return category;
    }

    public void setCategory(CategoryDto category) {
        this.categoryId = category.getId();
        this.category = category;
    }

    public BrandDto getBrand() {
        return brand;
    }

    public void setBrand(BrandDto brand) {
        this.brandId = brand.getId();
        this.brand = brand;
    }

    public boolean isInStock() {
        return inStock;
    }

    public void setInStock(boolean inStock) {
        this.inStock = inStock;
    }

    public boolean getInStock() {
        return inStock;
    }

    @Override
    public String toString() {
        return "ProductDto [name=" + name + ", price=" + price + ", description=" +
                description + ", quantity=" + quantity + ", categoryId=" + categoryId + ", brandId=" + brandId
                + ", image=" + imageUrl
                + "]";
    }
}
