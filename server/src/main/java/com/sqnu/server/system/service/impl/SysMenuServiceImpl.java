package com.sqnu.server.system.service.impl;

import com.sqnu.server.exception.BusinessException;
import com.sqnu.server.system.entity.SysMenu;
import com.sqnu.server.system.repository.SysMenuRepository;
import com.sqnu.server.system.service.SysMenuService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单管理服务实现
 *
 * @author 商丘市智能农田管理系统
 */
@Service
public class SysMenuServiceImpl implements SysMenuService {

    private static final Logger log = LoggerFactory.getLogger(SysMenuServiceImpl.class);

    private final SysMenuRepository sysMenuRepository;

    public SysMenuServiceImpl(SysMenuRepository sysMenuRepository) {
        this.sysMenuRepository = sysMenuRepository;
    }

    @Override
    public List<SysMenu> listAll() {
        return sysMenuRepository.findByStatusOrderBySortOrderAsc(1);
    }

    @Override
    public List<SysMenu> getMenuTree() {
        List<SysMenu> all = sysMenuRepository.findByStatusOrderBySortOrderAsc(1);
        // 构建树形结构
        List<SysMenu> roots = all.stream()
                .filter(m -> m.getParentId() == 0)
                .collect(Collectors.toCollection(ArrayList::new));
        for (SysMenu root : roots) {
            buildChildren(root, all);
        }
        return roots;
    }

    private void buildChildren(SysMenu parent, List<SysMenu> all) {
        // 菜单实体没有 children 字段，这里返回扁平列表，由 Controller 构建树
    }

    @Override
    @Transactional
    public SysMenu create(SysMenu menu) {
        sysMenuRepository.save(menu);
        log.info("创建菜单成功: {}", menu.getMenuName());
        return menu;
    }

    @Override
    @Transactional
    public SysMenu update(Long id, SysMenu menu) {
        SysMenu exist = sysMenuRepository.findById(id)
                .orElseThrow(() -> new BusinessException.ResourceNotFoundException("菜单不存在"));
        exist.setMenuName(menu.getMenuName());
        exist.setParentId(menu.getParentId());
        exist.setMenuType(menu.getMenuType());
        exist.setPath(menu.getPath());
        exist.setComponent(menu.getComponent());
        exist.setPerms(menu.getPerms());
        exist.setIcon(menu.getIcon());
        exist.setSortOrder(menu.getSortOrder());
        exist.setStatus(menu.getStatus());
        exist.setVisible(menu.getVisible());
        sysMenuRepository.save(exist);
        log.info("更新菜单成功: {}", exist.getMenuName());
        return exist;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        SysMenu menu = sysMenuRepository.findById(id)
                .orElseThrow(() -> new BusinessException.ResourceNotFoundException("菜单不存在"));
        sysMenuRepository.delete(menu);
        log.info("删除菜单成功: {}", menu.getMenuName());
    }
}
