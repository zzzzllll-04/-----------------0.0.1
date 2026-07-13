package com.sqnu.server.farmland.service;

import com.sqnu.server.common.PageResult;
import com.sqnu.server.farmland.entity.TFarmland;
import org.springframework.data.domain.PageRequest;

import java.util.List;

/**
 * 农田管理服务接口
 *
 * @author 商丘市智能农田管理系统
 */
public interface FarmlandService {

    PageResult<TFarmland> page(Integer page, Integer size, String districtCode, String landType, String status);

    TFarmland getById(Long id);

    TFarmland create(TFarmland farmland);

    TFarmland update(Long id, TFarmland farmland);

    void delete(Long id);

    List<TFarmland> listByDistrict(String districtCode);

    /** 获取所有活跃地块（地图标注用） */
    List<TFarmland> listAll();
}
