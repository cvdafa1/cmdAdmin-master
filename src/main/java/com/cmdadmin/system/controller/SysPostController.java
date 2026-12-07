package com.cmdadmin.system.controller;

import com.cmdadmin.common.annotation.OperLog;
import com.cmdadmin.common.constants.BusinessType;
import com.cmdadmin.common.response.Result;
import com.cmdadmin.system.entity.SysPost;
import com.cmdadmin.system.service.SysPostService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 岗位控制器
 * 实现岗位相关的RESTful API接口
 * 用于岗位管理
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@RestController
@RequestMapping("/system/posts")
public class SysPostController {

    @Autowired
    private SysPostService sysPostService;

    /**
     * 获取岗位列表（分页）
     * 用于岗位管理页面
     *
     * @param pageable 分页参数
     * @param postName 岗位名称搜索条件
     * @param postCode 岗位编码搜索条件
     * @param status 状态搜索条件
     * @return 分页岗位列表
     */
    @GetMapping
    @PreAuthorize("hasAuthority('system:post:list')")
    @OperLog(title = "岗位管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<Page<SysPost>> getPostsPage(
            @PageableDefault(size = 10, sort = "id") Pageable pageable,
            @RequestParam(value = "postName", required = false) String postName,
            @RequestParam(value = "postCode", required = false) String postCode,
            @RequestParam(value = "status", required = false) String status) {
        Page<SysPost> posts = sysPostService.getPostsPage(pageable, postName, postCode, status);
        return Result.success(posts);
    }

    /**
     * 根据岗位ID获取岗位信息
     *
     * @param postId 岗位ID
     * @return 岗位信息
     */
    @GetMapping("/{postId}")
    @PreAuthorize("hasAuthority('system:post:info')")
    @OperLog(title = "岗位管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<SysPost> getPostById(@PathVariable String postId) {
        SysPost post = sysPostService.getPostById(postId);
        if (post == null) {
            return Result.error("岗位不存在");
        }
        return Result.success(post);
    }

    /**
     * 创建岗位
     *
     * @param post 岗位对象
     * @return 创建结果
     */
    @PostMapping
    @PreAuthorize("hasAuthority('system:post:save')")
    @OperLog(title = "岗位管理", businessType = BusinessType.INSERT, businessTypeName = "新增", operatorType = "0")
    public Result<SysPost> createPost(@RequestBody SysPost post) {
        SysPost savedPost = sysPostService.savePost(post);
        return Result.success(savedPost, "创建成功");
    }

    /**
     * 更新岗位信息
     *
     * @param postId 岗位ID
     * @param post 岗位对象
     * @return 更新结果
     */
    @PutMapping("/{postId}")
    @PreAuthorize("hasAuthority('system:post:save')")
    @OperLog(title = "岗位管理", businessType = BusinessType.UPDATE, businessTypeName = "修改", operatorType = "0")
    public Result<SysPost> updatePost(@PathVariable String postId, @RequestBody SysPost post) {
        post.setId(postId);
        SysPost savedPost = sysPostService.savePost(post);
        return Result.success(savedPost, "更新成功");
    }

    /**
     * 删除岗位信息
     *
     * @param postId 岗位ID
     * @return 删除结果
     */
    @DeleteMapping("/{postId}")
    @PreAuthorize("hasAuthority('system:post:delete')")
    @OperLog(title = "岗位管理", businessType = BusinessType.DELETE, businessTypeName = "删除", operatorType = "0")
    public Result<Void> deletePost(@PathVariable String postId) {
        sysPostService.deletePost(postId);
        return Result.success(null, "删除成功");
    }

    /**
     * 批量删除岗位
     *
     * @param postIds 岗位ID列表
     * @return 删除结果
     */
    @DeleteMapping
    @PreAuthorize("hasAuthority('system:post:delete')")
    @OperLog(title = "岗位管理", businessType = BusinessType.DELETE, businessTypeName = "批量删除", operatorType = "0")
    public Result<Void> deletePosts(@RequestBody List<String> postIds) {
        for (String postId : postIds) {
            sysPostService.deletePost(postId);
        }
        return Result.success(null, "批量删除成功");
    }

    /**
     * 更新岗位状态
     *
     * @param postId 岗位ID
     * @param status 岗位状态
     * @return 更新结果
     */
    @PatchMapping("/{postId}/status")
    @PreAuthorize("hasAuthority('system:post:status')")
    @OperLog(title = "岗位管理", businessType = BusinessType.UPDATE, businessTypeName = "修改状态", operatorType = "0")
    public Result<Void> updatePostStatus(@PathVariable String postId, @RequestBody String status) {
        sysPostService.updatePostStatus(postId, status);
        return Result.success(null, "状态更新成功");
    }
}
