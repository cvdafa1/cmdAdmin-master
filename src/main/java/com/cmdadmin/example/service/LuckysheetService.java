package com.cmdadmin.example.service;

import com.cmdadmin.example.entity.Luckysheet;
import com.cmdadmin.example.repository.LuckysheetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * 在线 Excel 表格数据 Service
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class LuckysheetService {

    private final LuckysheetRepository luckysheetRepository;

    /**
     * 分页查询
     */
    public Page<Luckysheet> findAll(Specification<Luckysheet> spec, Pageable pageable) {
        return luckysheetRepository.findAll(spec, pageable);
    }

    /**
     * 查询所有
     */
    public List<Luckysheet> findAll() {
        return luckysheetRepository.findAll();
    }

    /**
     * 根据ID查询
     */
    public Luckysheet findById(String id) {
        return luckysheetRepository.findById(id).orElse(null);
    }

    /**
     * 保存
     */
    @Transactional
    public Luckysheet save(Luckysheet luckysheet) {
        if (luckysheet.getId() == null || luckysheet.getId().isEmpty()) {
            luckysheet.setId(UUID.randomUUID().toString());
        }
        return luckysheetRepository.save(luckysheet);
    }

    /**
     * 根据ID删除
     */
    @Transactional
    public void deleteById(String id) {
        luckysheetRepository.deleteById(id);
    }

    /**
     * 批量删除
     */
    @Transactional
    public void deleteByIds(List<String> ids) {
        luckysheetRepository.deleteAllById(ids);
    }
}
