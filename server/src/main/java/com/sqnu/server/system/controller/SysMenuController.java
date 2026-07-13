package com.sqnu.server.system.controller;

import com.sqnu.server.common.R;
import com.sqnu.server.security.CustomUserDetails;
import com.sqnu.server.system.dto.MenuTreeNode;
import com.sqnu.server.system.entity.SysMenu;
import com.sqnu.server.system.entity.SysRoleMenu;
import com.sqnu.server.system.entity.SysUserRole;
import com.sqnu.server.system.repository.SysMenuRepository;
import com.sqnu.server.system.repository.SysRoleMenuRepository;
import com.sqnu.server.system.repository.SysUserRoleRepository;
import com.sqnu.server.system.service.SysMenuService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 菜单管理控制器
 *
 * @author 商丘市智能农田管理系统
 */
@RestController
@RequestMapping("/api/v1/system/menu")
public class SysMenuController {

    private final SysMenuService sysMenuService;
    private final SysMenuRepository sysMenuRepository;
    private final SysUserRoleRepository sysUserRoleRepository;
    private final SysRoleMenuRepository sysRoleMenuRepository;

    public SysMenuController(SysMenuService sysMenuService,
                             SysMenuRepository sysMenuRepository,
                             SysUserRoleRepository sysUserRoleRepository,
                             SysRoleMenuRepository sysRoleMenuRepository) {
        this.sysMenuService = sysMenuService;
        this.sysMenuRepository = sysMenuRepository;
        this.sysUserRoleRepository = sysUserRoleRepository;
        this.sysRoleMenuRepository = sysRoleMenuRepository;
    }

    /** 获取当前用户菜单树 */
    @GetMapping("/user-tree")
    public R<List<MenuTreeNode>> userMenuTree() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return R.ok(Collections.emptyList());

        CustomUserDetails user = (CustomUserDetails) auth.getPrincipal();

        // 查询用户角色关联的菜单ID
        List<SysUserRole> userRoles = sysUserRoleRepository.findByUserId(user.getId());
        Set<Long> menuIds = new HashSet<>();
        for (SysUserRole ur : userRoles) {
            List<SysRoleMenu> roleMenus = sysRoleMenuRepository.findByRoleId(ur.getRoleId());
            roleMenus.forEach(rm -> menuIds.add(rm.getMenuId()));
        }

        // 管理员看全部
        List<SysMenu> allMenus;
        if (user.isAdmin()) {
            allMenus = sysMenuRepository.findByStatusOrderBySortOrderAsc(1);
        } else {
            if (menuIds.isEmpty()) return R.ok(Collections.emptyList());
            allMenus = sysMenuRepository.findAllById(menuIds).stream()
                    .filter(m -> m.getStatus() == 1 && m.getVisible() == 1)
                    .sorted(Comparator.comparingInt(SysMenu::getSortOrder))
                    .collect(Collectors.toList());
        }

        // 只返回目录和菜单类型（不含按钮）
        List<MenuTreeNode> tree = buildTree(allMenus.stream()
                .filter(m -> !"BUTTON".equals(m.getMenuType()))
                .collect(Collectors.toList()), 0L);
        return R.ok(tree);
    }

    /** 获取菜单树 */
    @GetMapping("/tree")
    @PreAuthorize("hasAnyRole('SYS_ADMIN', 'CITY_ADMIN')")
    public R<List<MenuTreeNode>> tree() {
        List<SysMenu> all = sysMenuRepository.findByStatusOrderBySortOrderAsc(1);
        return R.ok(buildTree(all, 0L));
    }

    /** 获取所有菜单（扁平列表） */
    @GetMapping("/list")
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public R<List<SysMenu>> list() {
        return R.ok(sysMenuService.listAll());
    }

    /** 创建菜单 */
    @PostMapping
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public R<Void> create(@RequestBody SysMenu menu) {
        sysMenuService.create(menu);
        return R.ok();
    }

    /** 更新菜单 */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public R<Void> update(@PathVariable Long id, @RequestBody SysMenu menu) {
        sysMenuService.update(id, menu);
        return R.ok();
    }

    /** 删除菜单 */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public R<Void> delete(@PathVariable Long id) {
        sysMenuService.delete(id);
        return R.ok();
    }

    private List<MenuTreeNode> buildTree(List<SysMenu> menus, Long parentId) {
        List<MenuTreeNode> tree = new ArrayList<>();
        for (SysMenu menu : menus) {
            if (menu.getParentId().equals(parentId)) {
                MenuTreeNode node = new MenuTreeNode();
                node.setId(menu.getId());
                node.setMenuName(menu.getMenuName());
                node.setMenuType(menu.getMenuType());
                node.setPath(menu.getPath());
                node.setComponent(menu.getComponent());
                node.setPerms(menu.getPerms());
                node.setIcon(menu.getIcon());
                node.setParentId(menu.getParentId());
                node.setSortOrder(menu.getSortOrder());
                node.setChildren(buildTree(menus, menu.getId()));
                tree.add(node);
            }
        }
        return tree;
    }
}
