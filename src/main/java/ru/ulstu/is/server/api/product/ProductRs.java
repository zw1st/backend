package ru.ulstu.is.server.api.product;

import com.fasterxml.jackson.annotation.JsonProperty;

import ru.ulstu.is.server.api.brand.BrandRs;
import ru.ulstu.is.server.api.category.CategoryRs;

public class ProductRs {
    private String id;
    private String name;
    private int price;
    private String description;
    @JsonProperty("image_url")
    private String imageUrl;
    private int quantity;
    private CategoryRs category;
    private BrandRs brand;
    private boolean inStock;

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

    public CategoryRs getCategory() {
        return category;
    }

    public void setCategory(CategoryRs category) {
        this.category = category;
    }

    public BrandRs getBrand() {
        return brand;
    }

    public void setBrand(BrandRs brand) {
        this.brand = brand;
    }

    public boolean isInStock() {
        return inStock;
    }

    public void setInStock(boolean inStock) {
        this.inStock = inStock;
    }

}
