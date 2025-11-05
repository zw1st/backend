package ru.ulstu.is.server.entities.projections;

public interface CategoryStatsProjection {
    String getCategoryName();

    Long getProductCount();

    Double getAvgPrice();
}
