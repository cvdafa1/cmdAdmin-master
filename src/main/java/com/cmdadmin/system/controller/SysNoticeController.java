package com.cmdadmin.system.controller;

import com.cmdadmin.common.annotation.OperLog;
import com.cmdadmin.common.constants.BusinessType;
import com.cmdadmin.common.response.Result;
import com.cmdadmin.system.entity.SysNotice;
import com.cmdadmin.system.service.SysNoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 通知公告控制器
 * 提供通知公告的CRUD操作
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@RestController
@RequestMapping("/system/notice")
public class SysNoticeController {

    @Autowired
    private SysNoticeService sysNoticeService;

    /**
     * 获取通知公告列表
     *
     * @param title 通知标题
     * @param noticeType 公告类型
     * @param status 状态
     * @param page 页码
     * @param size 每页大小
     * @return 通知公告列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:notice:list')")
    @OperLog(title = "通知公告管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<Page<SysNotice>> getNoticeList(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String noticeType,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<SysNotice> noticesPage = sysNoticeService.getNoticesPage(title, noticeType, status, pageable);
        return Result.success(noticesPage);
    }

    /**
     * 根据公告类型获取通知公告列表
     *
     * @param noticeType 公告类型
     * @return 通知公告列表
     */
    @GetMapping("/listByType")
    @PreAuthorize("hasAuthority('system:notice:list')")
    @OperLog(title = "通知公告管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<List<SysNotice>> getNoticeListByType(@RequestParam String noticeType) {
        List<SysNotice> notices = sysNoticeService.getNoticesByType(noticeType);
        return Result.success(notices);
    }

    /**
     * 获取当前有效的通知公告列表
     *
     * @return 有效的通知公告列表
     */
    @GetMapping("/validList")
    @OperLog(title = "通知公告管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<List<SysNotice>> getValidNoticeList() {
        List<SysNotice> notices = sysNoticeService.getValidNotices();
        return Result.success(notices);
    }

    /**
     * 获取通知公告详情
     *
     * @param noticeId 通知公告ID
     * @return 通知公告详情
     */
    @GetMapping("/info")
    @PreAuthorize("hasAuthority('system:notice:info')")
    @OperLog(title = "通知公告管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<SysNotice> getNoticeInfo(@RequestParam String noticeId) {
        SysNotice notice = sysNoticeService.getNoticeById(noticeId);
        // 增加阅读量
        sysNoticeService.increaseReadCount(noticeId);
        return Result.success(notice);
    }

    /**
     * 保存通知公告
     *
     * @param notice 通知公告对象
     * @return 保存结果
     */
    @PostMapping("/save")
    @PreAuthorize("hasAuthority('system:notice:save')")
    @OperLog(title = "通知公告管理", businessType = BusinessType.INSERT, businessTypeName = "新增", operatorType = "0")
    public Result<SysNotice> saveNotice(@RequestBody SysNotice notice) {
        SysNotice savedNotice = sysNoticeService.saveNotice(notice);
        return Result.success(savedNotice, "保存成功");
    }

    /**
     * 更新通知公告
     *
     * @param notice 通知公告对象
     * @return 更新结果
     */
    @PutMapping("/update")
    @PreAuthorize("hasAuthority('system:notice:update')")
    @OperLog(title = "通知公告管理", businessType = BusinessType.UPDATE, businessTypeName = "更新", operatorType = "0")
    public Result<SysNotice> updateNotice(@RequestBody SysNotice notice) {
        SysNotice updatedNotice = sysNoticeService.saveNotice(notice);
        return Result.success(updatedNotice, "更新成功");
    }

    /**
     * 删除通知公告
     *
     * @param noticeId 通知公告ID
     * @return 删除结果
     */
    @DeleteMapping("/delete")
    @PreAuthorize("hasAuthority('system:notice:delete')")
    @OperLog(title = "通知公告管理", businessType = BusinessType.DELETE, businessTypeName = "删除", operatorType = "0")
    public Result<Void> deleteNotice(@RequestParam String noticeId) {
        sysNoticeService.deleteNotice(noticeId);
        return Result.success(null, "删除成功");
    }

    /**
     * 批量删除通知公告
     *
     * @param noticeIds 通知公告ID列表
     * @return 删除结果
     */
    @DeleteMapping("/batchDelete")
    @PreAuthorize("hasAuthority('system:notice:batchDelete')")
    @OperLog(title = "通知公告管理", businessType = BusinessType.DELETE, businessTypeName = "批量删除", operatorType = "0")
    public Result<Void> batchDeleteNotices(@RequestBody List<String> noticeIds) {
        if (noticeIds == null || noticeIds.isEmpty()) {
            return Result.error("请选择要删除的通知公告");
        }

        for (String noticeId : noticeIds) {
            sysNoticeService.deleteNotice(noticeId);
        }

        return Result.success(null, "批量删除成功");
    }

    /**
     * 更新通知公告状态
     *
     * @param noticeId 通知公告ID
     * @param status 状态
     * @return 更新结果
     */
    @PutMapping("/updateStatus")
    @PreAuthorize("hasAuthority('system:notice:updateStatus')")
    @OperLog(title = "通知公告管理", businessType = BusinessType.UPDATE, businessTypeName = "更新状态", operatorType = "0")
    public Result<Void> updateNoticeStatus(@RequestParam String noticeId, @RequestParam String status) {
        sysNoticeService.updateNoticeStatus(noticeId, status);
        return Result.success(null, "状态更新成功");
    }

    /**
     * 发布通知公告
     *
     * @param noticeId 通知公告ID
     * @param publisher 发布人
     * @return 发布结果
     */
    @PutMapping("/publish")
    @PreAuthorize("hasAuthority('system:notice:publish')")
    @OperLog(title = "通知公告管理", businessType = BusinessType.UPDATE, businessTypeName = "发布", operatorType = "0")
    public Result<Void> publishNotice(@RequestParam String noticeId, @RequestParam String publisher) {
        sysNoticeService.publishNotice(noticeId, publisher);
        return Result.success(null, "发布成功");
    }

}
