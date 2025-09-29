package ru.ulstu.is.server.entities;

public class ProductEntity extends BaseEntity {
    private String name;
    private int price;
    private String description;
    private String imageUrl;
    private int quantity;
    // private String categoryId;
    // private String brandId;
    private CategoryEntity category;
    private BrandEntity brand;
    private boolean inStock;

    public ProductEntity(String name, int price, String description, String imageUrl, int quantity,
            CategoryEntity category, BrandEntity brand, boolean inStock) {
        this.name = name;
        this.price = price;
        this.description = description;
        this.imageUrl = imageUrl;
        this.quantity = quantity;
        this.category = category;
        this.brand = brand;
        this.inStock = inStock;
    }
    // далее геттеры и сеттеры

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
        if (quantity <= 0) {
            quantity = 0;
            inStock = false;
        } else if (quantity > 0)
            inStock = true;
        this.quantity = quantity;
    }

    public CategoryEntity getCategory() {
        return category;
    }

    public void setCategory(CategoryEntity category) {
        this.category = category;
    }

    public BrandEntity getBrand() {
        return brand;
    }

    public void setBrand(BrandEntity brand) {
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
}
