package com.sqnu.server.reference.repository;

import com.sqnu.server.reference.entity.ReferenceCropPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReferenceCropPriceRepository extends JpaRepository<ReferenceCropPrice, Long> {
    List<ReferenceCropPrice> findByCropType(String cropType);
    List<ReferenceCropPrice> findByPriceTypeAndPriceYear(String priceType, String priceYear);
}
