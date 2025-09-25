package ru.ulstu.is.server.api.Dtos;

public class CartItemDto {
    private String id;
    private String name;
    private int price; // ЗА ШТУКУ!
    private String description;
    private String imageUrl;
    private int count;

    public CartItemDto(String id, String name, int price, String description, String imageUrl, int count) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.description = description;
        this.imageUrl = imageUrl;
        this.count = count;
    }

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

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    @Override
    public String toString() {
        return "ProductDto [name=" + name + ", price=" + price + ", description=" +
                description + ", count=" + count + ", image=" + imageUrl + "]";
    }
}
