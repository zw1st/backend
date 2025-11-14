package ru.ulstu.is.server.entities.projections;

public interface BrandStatsProjection {
    String getBrandName();

    Long getProductCount();

    Double getAvgPrice();
}
