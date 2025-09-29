package ru.ulstu.is.server.mapper;

import java.util.List;
import java.util.stream.StreamSupport;

import org.springframework.stereotype.Component;

import ru.ulstu.is.server.api.brand.BrandRq;
import ru.ulstu.is.server.api.brand.BrandRs;
import ru.ulstu.is.server.entities.BrandEntity;

@Component
public class BrandMapper {
    public BrandRq toRqDto(String name) {
        BrandRq rq = new BrandRq();
        rq.setName(name);
        return rq;
    }

    public BrandRs toRsDto(BrandEntity brandEntity) {
        BrandRs rs = new BrandRs();
        rs.setId(brandEntity.getId());
        rs.setName(brandEntity.getName());
        return rs;
    }

    public List<BrandRs> toRsDtoList(Iterable<BrandEntity> entities) {
        return StreamSupport.stream(entities.spliterator(), false)
                .map(this::toRsDto)
                .toList();
    }
}
