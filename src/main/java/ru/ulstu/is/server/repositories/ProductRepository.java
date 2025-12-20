package ru.ulstu.is.server.repositories;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ru.ulstu.is.server.entities.ProductEntity;

@Repository
public interface ProductRepository extends JpaRepository<ProductEntity, String> {
    Page<ProductEntity> findByNameContainingIgnoreCase(String query, Pageable pageable);

    @Query("SELECT p FROM ProductEntity p WHERE " +
            "(COALESCE(:search, '') = '' OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
            "(:inStock IS NULL OR p.inStock = :inStock) AND " +
            "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
            "(:maxPrice IS NULL OR p.price <= :maxPrice) AND " +
            "(COALESCE(:brandIds, NULL) IS NULL OR p.brand.id IN :brandIds) AND " +
            "(COALESCE(:categoryIds, NULL) IS NULL OR p.category.id IN :categoryIds)")
    Page<ProductEntity> searchWithFilters(
            @Param("search") String search,
            @Param("inStock") Boolean inStock,
            @Param("minPrice") Integer minPrice,
            @Param("maxPrice") Integer maxPrice,
            @Param("brandIds") List<String> brandIds,
            @Param("categoryIds") List<String> categoryIds,
            Pageable pageable);
}
