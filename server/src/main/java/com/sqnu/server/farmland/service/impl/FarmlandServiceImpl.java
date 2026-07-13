package com.sqnu.server.farmland.service.impl;

import com.sqnu.server.common.PageResult;
import com.sqnu.server.exception.BusinessException;
import com.sqnu.server.farmland.entity.TFarmland;
import com.sqnu.server.farmland.repository.TFarmlandRepository;
import com.sqnu.server.farmland.service.FarmlandService;
import jakarta.persistence.criteria.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 农田管理服务实现
 *
 * @author 商丘市智能农田管理系统
 */
@Service
public class FarmlandServiceImpl implements FarmlandService {

    private static final Logger log = LoggerFactory.getLogger(FarmlandServiceImpl.class);

    private final TFarmlandRepository farmlandRepository;

    public FarmlandServiceImpl(TFarmlandRepository farmlandRepository) {
        this.farmlandRepository = farmlandRepository;
    }

    @Override
    public PageResult<TFarmland> page(Integer page, Integer size, String districtCode, String landType, String status) {
        Specification<TFarmland> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(districtCode)) {
                predicates.add(cb.equal(root.get("districtCode"), districtCode));
            }
            if (StringUtils.hasText(landType)) {
                predicates.add(cb.equal(root.get("landType"), landType));
            }
            if (StringUtils.hasText(status)) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        PageRequest pageRequest = PageRequest.of(page - 1, size, Sort.by("createTime").descending());
        Page<TFarmland> result = farmlandRepository.findAll(spec, pageRequest);
        return PageResult.of(result);
    }

    @Override
    public TFarmland getById(Long id) {
        return farmlandRepository.findById(id)
                .orElseThrow(() -> new BusinessException.ResourceNotFoundException("地块不存在"));
    }

    @Override
    @Transactional
    public TFarmland create(TFarmland farmland) {
        farmlandRepository.save(farmland);
        log.info("创建地块成功: {} ({})", farmland.getFarmlandName(), farmland.getFarmlandCode());
        return farmland;
    }

    @Override
    @Transactional
    public TFarmland update(Long id, TFarmland farmland) {
        TFarmland exist = getById(id);
        exist.setFarmlandName(farmland.getFarmlandName());
        exist.setDistrictCode(farmland.getDistrictCode());
        exist.setTownId(farmland.getTownId());
        exist.setVillageName(farmland.getVillageName());
        exist.setAreaMu(farmland.getAreaMu());
        exist.setLandType(farmland.getLandType());
        exist.setSoilType(farmland.getSoilType());
        exist.setOwnerType(farmland.getOwnerType());
        exist.setOwnerName(farmland.getOwnerName());
        exist.setIrrigationType(farmland.getIrrigationType());
        exist.setIsHighStd(farmland.getIsHighStd());
        exist.setLng(farmland.getLng());
        exist.setLat(farmland.getLat());
        exist.setAddress(farmland.getAddress());
        exist.setRemark(farmland.getRemark());
        exist.setStatus(farmland.getStatus());
        farmlandRepository.save(exist);
        log.info("更新地块成功: {}", exist.getFarmlandName());
        return exist;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        TFarmland exist = getById(id);
        farmlandRepository.delete(exist);
        log.info("删除地块成功: {}", exist.getFarmlandName());
    }

    @Override
    public List<TFarmland> listByDistrict(String districtCode) {
        return farmlandRepository.findByDistrictCodeAndStatus(districtCode, "ACTIVE");
    }

    @Override
    public List<TFarmland> listAll() {
        return farmlandRepository.findByStatus("ACTIVE");
    }
}
