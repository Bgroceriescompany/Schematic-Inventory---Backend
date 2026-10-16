package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.LocationCode;
import java.util.List;

public interface LocationCodeWriter {
    <S extends LocationCode> S save(S location);
    <S extends LocationCode> List<S> saveAll(Iterable<S> locations);
}
