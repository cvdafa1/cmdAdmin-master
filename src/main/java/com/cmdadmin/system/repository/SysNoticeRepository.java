package com.cmdadmin.system.repository;

import com.cmdadmin.system.entity.SysNotice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 通知公告数据访问层
 * 提供通知公告相关的数据库操作
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
public interface SysNoticeRepository extends JpaRepository<SysNotice, String>, JpaSpecificationExecutor<SysNotice> {

    /**
     * 根据公告类型查询通知公告列表
     *
     * @param noticeType 公告类型
     * @return 通知公告列表
     */
    List<SysNotice> findByNoticeType(String noticeType);

    /**
     * 根据状态查询通知公告列表
     *
     * @param status 状态
     * @return 通知公告列表
     */
    List<SysNotice> findByStatus(String status);

    /**
     * 根据公告类型和状态查询通知公告列表
     *
     * @param noticeType 公告类型
     * @param status 状态
     * @return 通知公告列表
     */
    List<SysNotice> findByNoticeTypeAndStatus(String noticeType, String status);

    /**
     * 查询当前有效的通知公告（状态正常且在有效期内）
     *
     * @param status 状态
     * @param now 当前时间
     * @return 有效的通知公告列表
     */
    List<SysNotice> findByStatusAndStartTimeBeforeAndEndTimeAfter(String status, LocalDateTime now, LocalDateTime now2);

}
