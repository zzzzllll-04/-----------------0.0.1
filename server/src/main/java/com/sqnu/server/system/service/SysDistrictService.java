package com.sqnu.server.system.service;

import com.sqnu.server.system.dto.DistrictTreeNode;
import com.sqnu.server.system.entity.SysDistrict;
import java.util.List;

/**
 * 行政区划服务接口
 *
 * @author 商丘市智能农田管理系统
 */
public interface SysDistrictService {

    List<DistrictTreeNode> getTree();

    List<SysDistrict> listByLevel(Integer level);

    List<SysDistrict> listByParent(String parentCode);

    SysDistrict create(SysDistrict district);

    SysDistrict update(Long id, SysDistrict district);

    void delete(Long id);
}
