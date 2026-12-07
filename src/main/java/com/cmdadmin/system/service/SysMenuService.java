package com.cmdadmin.system.service;

import com.cmdadmin.common.constants.SystemConstants;
import com.cmdadmin.system.dto.MenuTreeDTO;
import com.cmdadmin.system.entity.SysMenu;
import com.cmdadmin.system.repository.SysMenuRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 菜单业务逻辑层
 * 实现菜单相关的业务功能
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Service
public class SysMenuService {

    @Autowired
    private SysMenuRepository sysMenuRepository;

    /**
     * 根据用户ID获取菜单列表
     * 用于动态路由生成
     *
     * @param userId 用户ID
     * @return 菜单列表
     */
    public List<SysMenu> getMenusByUserId(String userId) {
        // 查询用户拥有的菜单
        List<SysMenu> menus = sysMenuRepository.findMenusByUserId(userId);
        // 构建菜单树
        return buildMenuTree(menus);
    }

    /**
     * 构建菜单树
     *
     * @param menus 菜单列表
     * @return 菜单树
     */
    public List<SysMenu> buildMenuTree(List<SysMenu> menus) {
        // 按显示顺序排序
        menus.sort(Comparator.comparingInt(SysMenu::getOrderNum));
        
        // 构建菜单树
        List<SysMenu> menuTree = new ArrayList<>();
        for (SysMenu menu : menus) {
            // 查找父菜单
            if (menu.getParentId() == null || menu.getParentId().isEmpty()) {
                // 根菜单
                menuTree.add(menu);
            } else {
                // 查找父菜单并添加到子菜单列表
                findParentMenu(menu, menus);
            }
        }
        return menuTree;
    }

    /**
     * 查找父菜单并添加到子菜单列表
     *
     * @param menu 当前菜单
     * @param menus 菜单列表
     */
    private void findParentMenu(SysMenu menu, List<SysMenu> menus) {
        for (SysMenu parentMenu : menus) {
            if (menu.getParentId().equals(parentMenu.getId())) {
                if (parentMenu.getChildren() == null) {
                    parentMenu.setChildren(new ArrayList<>());
                }
                parentMenu.getChildren().add(menu);
                // 子菜单按显示顺序排序
                parentMenu.getChildren().sort(Comparator.comparingInt(SysMenu::getOrderNum));
                break;
            }
        }
    }

    /**
     * 获取所有菜单列表
     *
     * @return 菜单列表
     */
    public List<SysMenu> getAllMenus() {
        List<SysMenu> menus = sysMenuRepository.findByStatusAndVisibleOrderByOrderNumAsc(
                SystemConstants.Status.NORMAL, 
                SystemConstants.Visible.SHOW);
        return buildMenuTree(menus);
    }

    /**
     * 根据菜单ID获取菜单信息
     *
     * @param menuId 菜单ID
     * @return 菜单对象
     */
    public SysMenu getMenuById(String menuId) {
        return sysMenuRepository.findById(menuId).orElse(null);
    }

    /**
     * 保存菜单信息
     * 直接保存全部数据，不判断非null字段
     *
     * @param menu 菜单对象
     * @return 保存后的菜单对象
     */
    public SysMenu saveMenu(SysMenu menu) {
        // 直接保存传入的菜单对象，不区分新增和更新
        return sysMenuRepository.save(menu);
    }

    /**
     * 删除菜单信息
     *
     * @param menuId 菜单ID
     */
    public void deleteMenu(String menuId) {
        sysMenuRepository.deleteById(menuId);
    }

    /**
     * 根据角色ID获取菜单ID列表
     * 返回菜单类型（M）和按钮类型（F），不返回目录类型（C）
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    public List<String> getMenuIdsByRoleId(String roleId) {
        List<SysMenu> menus = sysMenuRepository.findMenusByRoleId(roleId);
        // 返回菜单类型（M）和按钮类型（F），不返回目录类型（C）
        return menus.stream()
                .filter(menu -> SystemConstants.MenuType.MENU.equals(menu.getMenuType()) ||
                               SystemConstants.MenuType.BUTTON.equals(menu.getMenuType()))
                .map(SysMenu::getId)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 根据角色ID获取菜单列表
     * 用于角色权限分配页面
     *
     * @param roleId 角色ID
     * @return 菜单树
     */
    public List<SysMenu> getMenusByRoleId(String roleId) {
        // 查询角色拥有的菜单
        List<SysMenu> menus = sysMenuRepository.findMenusByRoleId(roleId);
        // 构建菜单树
        return buildMenuTree(menus);
    }

    /**
     * 获取所有菜单树（用于角色权限分配）
     * 将按钮作为菜单的属性返回，不显示为子节点
     *
     * @return 处理后的菜单树DTO列表
     */
    public List<MenuTreeDTO> getMenuTreeForRole() {
        // 查询所有菜单（包括按钮）
        List<SysMenu> allMenus = sysMenuRepository.findAll();
        // 构建处理后的菜单树
        return buildMenuTreeForRole(allMenus, null);
    }

    /**
     * 递归构建菜单树（用于角色权限分配）
     * 过滤掉按钮类型的子节点，将按钮作为菜单的buttons属性
     *
     * @param allMenus 所有菜单列表
     * @param parentId 父菜单ID
     * @return 菜单树DTO列表
     */
    private List<MenuTreeDTO> buildMenuTreeForRole(List<SysMenu> allMenus, String parentId) {
        List<MenuTreeDTO> result = new ArrayList<>();

        for (SysMenu menu : allMenus) {
            // 只处理当前父菜单下的子菜单
            if (parentId == null) {
                if (menu.getParentId() != null && !menu.getParentId().isEmpty()) {
                    continue;
                }
            } else {
                if (!parentId.equals(menu.getParentId())) {
                    continue;
                }
            }

            // 跳过按钮类型（按钮会作为属性添加到父菜单）
            if (SystemConstants.MenuType.BUTTON.equals(menu.getMenuType())) {
                continue;
            }

            MenuTreeDTO dto = new MenuTreeDTO();
            dto.setId(menu.getId());
            dto.setName(menu.getMenuName());
            dto.setType(menu.getMenuType());
            dto.setPermission(menu.getPerms());

            // 查找该菜单下的按钮
            List<MenuTreeDTO.ButtonDTO> buttons = new ArrayList<>();
            for (SysMenu child : allMenus) {
                if (menu.getId().equals(child.getParentId()) &&
                    SystemConstants.MenuType.BUTTON.equals(child.getMenuType())) {
                    MenuTreeDTO.ButtonDTO btn = new MenuTreeDTO.ButtonDTO();
                    btn.setId(child.getId());
                    btn.setName(child.getMenuName());
                    btn.setPermission(child.getPerms());
                    buttons.add(btn);
                }
            }
            if (!buttons.isEmpty()) {
                dto.setButtons(buttons);
            }

            // 递归处理子菜单（排除按钮）
            List<MenuTreeDTO> children = buildMenuTreeForRole(allMenus, menu.getId());
            if (!children.isEmpty()) {
                dto.setChildren(children);
            }

            result.add(dto);
        }

        return result;
    }

    /**
     * 根据用户ID获取权限列表
     * 用于用户认证和权限控制
     *
     * @param userId 用户ID
     * @return 权限列表
     */
    public List<String> getPermissionsByUserId(String userId) {
        // 查询用户拥有的菜单
        List<SysMenu> menus = sysMenuRepository.findMenusByUserId(userId);
        // 提取菜单中的权限标识
        List<String> permissions = new ArrayList<>();
        for (SysMenu menu : menus) {
            if (menu.getPerms() != null && !menu.getPerms().isEmpty()) {
                permissions.add(menu.getPerms());
            }
        }
        return permissions;
    }

    /**
     * 根据用户ID获取前端路由格式的菜单数据
     * 用于动态路由生成
     *
     * @param userId 用户ID
     * @return 前端路由格式的菜单列表
     */
    public List<Map<String, Object>> getRoutersByUserId(String userId) {
        List<SysMenu> menus = getMenusByUserId(userId);
        return convertMenusToRouters(menus);
    }

    /**
     * 将菜单列表转换为前端路由格式
     *
     * @param menus 菜单列表
     * @return 前端路由格式列表
     */
    private List<Map<String, Object>> convertMenusToRouters(List<SysMenu> menus) {
        List<Map<String, Object>> routers = new ArrayList<>();
        for (SysMenu menu : menus) {
            if (SystemConstants.MenuType.BUTTON.equals(menu.getMenuType())) {
                // 跳过按钮类型菜单
                continue;
            }
            
            Map<String, Object> router = new HashMap<>();
            router.put("path", menu.getPath());
            // 生成路由名称：将路径中的斜线替换为空字符串
            router.put("name", menu.getPath() != null ? menu.getPath().replace("/", "") : "");
            
            Map<String, Object> meta = new HashMap<>();
            meta.put("title", menu.getMenuName());
            meta.put("icon", menu.getIcon());
            meta.put("hidden", SystemConstants.Visible.HIDE.equals(menu.getVisible()));
            router.put("meta", meta);
            
            // 组件路径：只有菜单类型为M（菜单）且component不为空时才设置
            if (SystemConstants.MenuType.MENU.equals(menu.getMenuType()) && 
                menu.getComponent() != null && !menu.getComponent().isEmpty()) {
                router.put("component", menu.getComponent());
            }
            
            // 递归处理子菜单
            if (menu.getChildren() != null && !menu.getChildren().isEmpty()) {
                router.put("children", convertMenusToRouters(menu.getChildren()));
            }
            
            routers.add(router);
        }
        return routers;
    }

}
