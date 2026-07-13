package com.sqnu.server.system.service.impl;

import com.sqnu.server.exception.BusinessException;
import com.sqnu.server.system.entity.SysDepartment;
import com.sqnu.server.system.repository.SysDepartmentRepository;
import com.sqnu.server.system.service.SysDepartmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 部门管理服务实现
 *
 * @author 商丘市智能农田管理系统
 */
@Service
public class SysDepartmentServiceImpl implements SysDepartmentService {

    private static final Logger log = LoggerFactory.getLogger(SysDepartmentServiceImpl.class);

    private final SysDepartmentRepository departmentRepository;

    public SysDepartmentServiceImpl(SysDepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    @Override
    public List<SysDepartment> listAll() {
        return departmentRepository.findByStatusOrderBySortOrderAsc(1);
    }

    @Override
    public SysDepartment getById(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException.ResourceNotFoundException("部门不存在"));
    }

    @Override
    @Transactional
    public SysDepartment create(SysDepartment dept) {
        departmentRepository.save(dept);
        log.info("创建部门成功: {}", dept.getDeptName());
        return dept;
    }

    @Override
    @Transactional
    public SysDepartment update(Long id, SysDepartment dept) {
        SysDepartment exist = getById(id);
        exist.setDeptName(dept.getDeptName());
        exist.setParentId(dept.getParentId());
        exist.setDeptCode(dept.getDeptCode());
        exist.setLeader(dept.getLeader());
        exist.setPhone(dept.getPhone());
        exist.setEmail(dept.getEmail());
        exist.setSortOrder(dept.getSortOrder());
        exist.setStatus(dept.getStatus());
        departmentRepository.save(exist);
        return exist;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        SysDepartment dept = getById(id);
        departmentRepository.delete(dept);
        log.info("删除部门: {}", dept.getDeptName());
    }
}
