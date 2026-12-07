package com.cmdadmin.system.controller;

import com.cmdadmin.common.annotation.OperLog;
import com.cmdadmin.common.constants.BusinessType;
import com.cmdadmin.common.response.Result;
import com.cmdadmin.system.dto.MenuTreeDTO;
import com.cmdadmin.system.entity.SysMenu;
import com.cmdadmin.system.service.SysMenuService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜单控制器
 * 实现菜单相关的RESTful API接口
 * 用于前端动态路由生成
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@RestController
@RequestMapping("/system/menus")
public class SysMenuController {

    @Autowired
    private SysMenuService sysMenuService;

    /**
     * 获取所有菜单列表（树形结构）
     * 用于菜单管理页面
     *
     * @return 菜单树
     */
    @GetMapping
    @PreAuthorize("hasAuthority('system:menu:list')")
    @OperLog(title = "菜单管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<List<SysMenu>> getAllMenus() {
        List<SysMenu> menus = sysMenuService.getAllMenus();
        return Result.success(menus);
    }

    /**
     * 根据用户ID获取菜单列表
     * 用于前端动态路由生成
     *
     * @param userId 用户ID
     * @return 菜单树
     */
    @GetMapping(params = "userId")
    @PreAuthorize("hasAuthority('system:menu:list')")
    @OperLog(title = "菜单管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<List<SysMenu>> getMenusByUserId(@RequestParam String userId) {
        List<SysMenu> menus = sysMenuService.getMenusByUserId(userId);
        return Result.success(menus);
    }

    /**
     * 根据菜单ID获取菜单信息
     *
     * @param menuId 菜单ID
     * @return 菜单信息
     */
    @GetMapping("/{menuId}")
    @PreAuthorize("hasAuthority('system:menu:info')")
    @OperLog(title = "菜单管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<SysMenu> getMenuById(@PathVariable String menuId) {
        SysMenu menu = sysMenuService.getMenuById(menuId);
        if (menu == null) {
            return Result.error("菜单不存在");
        }
        return Result.success(menu);
    }

    /**
     * 创建菜单
     *
     * @param menu 菜单对象
     * @return 创建结果
     */
    @PostMapping
    @PreAuthorize("hasAuthority('system:menu:save')")
    @OperLog(title = "菜单管理", businessType = BusinessType.INSERT, businessTypeName = "新增", operatorType = "0")
    public Result<SysMenu> createMenu(@RequestBody SysMenu menu) {
        SysMenu savedMenu = sysMenuService.saveMenu(menu);
        return Result.success(savedMenu, "创建成功");
    }

    /**
     * 更新菜单信息
     *
     * @param menuId 菜单ID
     * @param menu 菜单对象
     * @return 更新结果
     */
    @PutMapping("/{menuId}")
    @PreAuthorize("hasAuthority('system:menu:save')")
    @OperLog(title = "菜单管理", businessType = BusinessType.UPDATE, businessTypeName = "修改", operatorType = "0")
    public Result<SysMenu> updateMenu(@PathVariable String menuId, @RequestBody SysMenu menu) {
        menu.setId(menuId);
        SysMenu savedMenu = sysMenuService.saveMenu(menu);
        return Result.success(savedMenu, "更新成功");
    }

    /**
     * 删除菜单信息
     *
     * @param menuId 菜单ID
     * @return 删除结果
     */
    @DeleteMapping("/{menuId}")
    @PreAuthorize("hasAuthority('system:menu:delete')")
    @OperLog(title = "菜单管理", businessType = BusinessType.DELETE, businessTypeName = "删除", operatorType = "0")
    public Result<Void> deleteMenu(@PathVariable String menuId) {
        sysMenuService.deleteMenu(menuId);
        return Result.success(null, "删除成功");
    }

    /**
     * 批量删除菜单
     *
     * @param menuIds 菜单ID列表
     * @return 删除结果
     */
    @DeleteMapping
    @PreAuthorize("hasAuthority('system:menu:delete')")
    @OperLog(title = "菜单管理", businessType = BusinessType.DELETE, businessTypeName = "批量删除", operatorType = "0")
    public Result<Void> deleteMenus(@RequestBody List<String> menuIds) {
        for (String menuId : menuIds) {
            sysMenuService.deleteMenu(menuId);
        }
        return Result.success(null, "批量删除成功");
    }

    /**
     * 获取菜单树（用于角色权限分配）
     * 将按钮作为菜单的属性返回，不显示为子节点
     *
     * @return 处理后的菜单树
     */
    @GetMapping("/tree/forRole")
    @PreAuthorize("hasAuthority('system:menu:tree')")
    @OperLog(title = "菜单管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<List<MenuTreeDTO>> getMenuTreeForRole() {
        List<MenuTreeDTO> menus = sysMenuService.getMenuTreeForRole();
        return Result.success(menus);
    }

}
