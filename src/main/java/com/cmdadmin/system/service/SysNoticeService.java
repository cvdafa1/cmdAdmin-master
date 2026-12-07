package com.cmdadmin.system.service;

import com.cmdadmin.system.entity.SysNotice;
import com.cmdadmin.system.repository.SysNoticeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 通知公告服务类
 * 实现通知公告相关的业务逻辑
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Service
public class SysNoticeService {

    @Autowired
    private SysNoticeRepository sysNoticeRepository;

    /**
     * 保存通知公告
     * 对于修改操作，只更新非null的字段
     *
     * @param notice 通知公告对象
     * @return 保存后的通知公告对象
     */
    public SysNotice saveNotice(SysNotice notice) {
        // 检查通知公告对象是否有ID
        if (notice.getId() == null || notice.getId().isEmpty()) {
            // 新增操作，直接保存
            return sysNoticeRepository.save(notice);
        } else {
            // 更新操作，只更新非null的字段
            return sysNoticeRepository.findById(notice.getId())
                .map(existingNotice -> {
                    // 使用Optional和方法引用来简化字段更新
                    Optional.ofNullable(notice.getNoticeTitle())
                        .ifPresent(existingNotice::setNoticeTitle);
                    
                    Optional.ofNullable(notice.getNoticeType())
                        .ifPresent(existingNotice::setNoticeType);
                    
                    Optional.ofNullable(notice.getNoticeContent())
                        .ifPresent(existingNotice::setNoticeContent);
                    
                    Optional.ofNullable(notice.getStatus())
                        .ifPresent(existingNotice::setStatus);
                    
                    Optional.ofNullable(notice.getPublisher())
                        .ifPresent(existingNotice::setPublisher);
                    
                    Optional.ofNullable(notice.getPublishTime())
                        .ifPresent(existingNotice::setPublishTime);
                    
                    return sysNoticeRepository.save(existingNotice);
                })
                .orElseThrow(() -> new IllegalArgumentException("通知公告不存在"));
        }
    }

    /**
     * 根据通知公告ID获取通知公告信息
     *
     * @param noticeId 通知公告ID
     * @return 通知公告对象
     */
    public SysNotice getNoticeById(String noticeId) {
        return sysNoticeRepository.findById(noticeId).orElse(null);
    }

    /**
     * 获取所有通知公告列表
     *
     * @return 通知公告列表
     */
    public List<SysNotice> getAllNotices() {
        return sysNoticeRepository.findAll();
    }

    /**
     * 根据公告类型获取通知公告列表
     *
     * @param noticeType 公告类型
     * @return 通知公告列表
     */
    public List<SysNotice> getNoticesByType(String noticeType) {
        return sysNoticeRepository.findByNoticeType(noticeType);
    }

    /**
     * 获取正常状态的通知公告列表
     *
     * @return 通知公告列表
     */
    public List<SysNotice> getEnabledNotices() {
        return sysNoticeRepository.findByStatus("0");
    }

    /**
     * 获取当前有效的通知公告（状态正常且在有效期内）
     *
     * @return 有效的通知公告列表
     */
    public List<SysNotice> getValidNotices() {
        LocalDateTime now = LocalDateTime.now();
        return sysNoticeRepository.findByStatusAndStartTimeBeforeAndEndTimeAfter("0", now, now);
    }

    /**
     * 删除通知公告
     *
     * @param noticeId 通知公告ID
     */
    public void deleteNotice(String noticeId) {
        sysNoticeRepository.deleteById(noticeId);
    }

    /**
     * 更新通知公告状态
     *
     * @param noticeId 通知公告ID
     * @param status 状态
     */
    public void updateNoticeStatus(String noticeId, String status) {
        SysNotice notice = sysNoticeRepository.findById(noticeId).orElse(null);
        if (notice != null) {
            notice.setStatus(status);
            sysNoticeRepository.save(notice);
        }
    }

    /**
     * 发布通知公告
     *
     * @param noticeId 通知公告ID
     * @param publisher 发布人
     */
    public void publishNotice(String noticeId, String publisher) {
        SysNotice notice = sysNoticeRepository.findById(noticeId).orElse(null);
        if (notice != null) {
            notice.setStatus("0");
            notice.setPublisher(publisher);
            notice.setPublishTime(LocalDateTime.now());
            sysNoticeRepository.save(notice);
        }
    }

    /**
     * 增加通知公告阅读量
     *
     * @param noticeId 通知公告ID
     */
    public void increaseReadCount(String noticeId) {
        SysNotice notice = sysNoticeRepository.findById(noticeId).orElse(null);
        if (notice != null) {
            Integer readCount = notice.getReadCount() != null ? notice.getReadCount() : 0;
            notice.setReadCount(readCount + 1);
            sysNoticeRepository.save(notice);
        }
    }

    /**
     * 分页获取通知公告列表
     *
     * @param title 通知标题
     * @param noticeType 公告类型
     * @param status 状态
     * @param pageable 分页参数
     * @return 分页通知公告列表
     */
    public Page<SysNotice> getNoticesPage(String title, String noticeType, String status, Pageable pageable) {
        Specification<SysNotice> specification = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (title != null && !title.isEmpty()) {
                predicates.add(criteriaBuilder.like(root.get("noticeTitle"), "%" + title + "%"));
            }

            if (noticeType != null && !noticeType.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("noticeType"), noticeType));
            }

            if (status != null && !status.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        return sysNoticeRepository.findAll(specification, pageable);
    }

}
