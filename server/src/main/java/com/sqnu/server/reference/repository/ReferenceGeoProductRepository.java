package com.sqnu.server.reference.repository;

import com.sqnu.server.reference.entity.ReferenceGeoProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReferenceGeoProductRepository extends JpaRepository<ReferenceGeoProduct, Long> {
    List<ReferenceGeoProduct> findByCounty(String county);
    List<ReferenceGeoProduct> findByCategory(String category);
    List<ReferenceGeoProduct> findByCertificationLevel(String certificationLevel);
}
