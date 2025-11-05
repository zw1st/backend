package ru.ulstu.is.server.entities.projections;

import ru.ulstu.is.server.entities.BrandEntity;

public interface BrandStatsProjection {
    String getBrandName();

    Long getProductCount();

    Double getAvgPrice();
}
