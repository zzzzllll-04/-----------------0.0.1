package com.sqnu.server.system.service;

import com.sqnu.server.system.entity.SysDepartment;
import java.util.List;

/**
 * 部门管理服务接口
 *
 * @author 商丘市智能农田管理系统
 */
public interface SysDepartmentService {

    List<SysDepartment> listAll();

    SysDepartment getById(Long id);

    SysDepartment create(SysDepartment dept);

    SysDepartment update(Long id, SysDepartment dept);

    void delete(Long id);
}
