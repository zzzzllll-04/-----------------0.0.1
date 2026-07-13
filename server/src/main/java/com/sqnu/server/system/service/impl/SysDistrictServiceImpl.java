package com.sqnu.server.system.service.impl;

import com.sqnu.server.exception.BusinessException;
import com.sqnu.server.system.dto.DistrictTreeNode;
import com.sqnu.server.system.entity.SysDistrict;
import com.sqnu.server.system.repository.SysDistrictRepository;
import com.sqnu.server.system.service.SysDistrictService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 行政区划服务实现
 *
 * @author 商丘市智能农田管理系统
 */
@Service
public class SysDistrictServiceImpl implements SysDistrictService {

    private static final Logger log = LoggerFactory.getLogger(SysDistrictServiceImpl.class);

    private final SysDistrictRepository districtRepository;

    public SysDistrictServiceImpl(SysDistrictRepository districtRepository) {
        this.districtRepository = districtRepository;
    }

    @Override
    public List<DistrictTreeNode> getTree() {
        List<SysDistrict> all = districtRepository.findAll();
        return buildTree(all, "0");
    }

    @Override
    public List<SysDistrict> listByLevel(Integer level) {
        return districtRepository.findByLevelOrderBySortOrderAsc(level);
    }

    @Override
    public List<SysDistrict> listByParent(String parentCode) {
        return districtRepository.findByParentCodeOrderBySortOrderAsc(parentCode);
    }

    @Override
    @Transactional
    public SysDistrict create(SysDistrict district) {
        districtRepository.save(district);
        log.info("创建区划成功: {} ({})", district.getName(), district.getCode());
        return district;
    }

    @Override
    @Transactional
    public SysDistrict update(Long id, SysDistrict district) {
        SysDistrict exist = districtRepository.findById(id)
                .orElseThrow(() -> new BusinessException.ResourceNotFoundException("区划不存在"));
        exist.setName(district.getName());
        exist.setParentCode(district.getParentCode());
        exist.setLevel(district.getLevel());
        exist.setSortOrder(district.getSortOrder());
        districtRepository.save(exist);
        return exist;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        SysDistrict exist = districtRepository.findById(id)
                .orElseThrow(() -> new BusinessException.ResourceNotFoundException("区划不存在"));
        districtRepository.delete(exist);
        log.info("删除区划: {}", exist.getName());
    }

    private List<DistrictTreeNode> buildTree(List<SysDistrict> list, String parentCode) {
        List<DistrictTreeNode> tree = new ArrayList<>();
        for (SysDistrict d : list) {
            if (parentCode.equals(d.getParentCode())) {
                DistrictTreeNode node = new DistrictTreeNode();
                node.setId(d.getId());
                node.setCode(d.getCode());
                node.setName(d.getName());
                node.setParentCode(d.getParentCode());
                node.setLevel(d.getLevel());
                node.setSortOrder(d.getSortOrder());
                node.setChildren(buildTree(list, d.getCode()));
                tree.add(node);
            }
        }
        return tree;
    }
}
