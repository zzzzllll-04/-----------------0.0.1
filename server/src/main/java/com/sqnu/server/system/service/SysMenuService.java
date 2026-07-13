package com.sqnu.server.system.service;

import com.sqnu.server.system.entity.SysMenu;
import java.util.List;

/**
 * 菜单管理服务接口
 *
 * @author 商丘市智能农田管理系统
 */
public interface SysMenuService {

    List<SysMenu> listAll();

    List<SysMenu> getMenuTree();

    SysMenu create(SysMenu menu);

    SysMenu update(Long id, SysMenu menu);

    void delete(Long id);
}
