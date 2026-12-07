package com.cmdadmin.example.controller;

import com.cmdadmin.common.annotation.OperLog;
import com.cmdadmin.common.constants.BusinessType;
import com.cmdadmin.common.response.Result;
import com.cmdadmin.example.entity.Luckysheet;
import com.cmdadmin.example.service.LuckysheetService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.web.bind.annotation.*;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

/**
 * 在线 Excel 表格数据 Controller
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@RestController
@RequestMapping("/example/luckysheet")
@RequiredArgsConstructor
public class LuckysheetController {

    private final LuckysheetService luckysheetService;

    /**
     * 获取表格列表（分页）
     */
    @GetMapping("/list")
    @OperLog(title = "在线Excel编辑器", businessType = BusinessType.SELECT, businessTypeName = "查询表格列表")
    public Result<Page<Luckysheet>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {

        Pageable pageable = PageRequest.of(pageNum - 1, pageSize);

        Specification<Luckysheet> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (keyword != null && !keyword.isEmpty()) {
                predicates.add(cb.like(root.get("sheetName"), "%" + keyword + "%"));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Luckysheet> page = luckysheetService.findAll(spec, pageable);
        return Result.success(page);
    }

    /**
     * 获取所有表格列表（不分页）
     */
    @GetMapping("/all")
    @OperLog(title = "在线Excel编辑器", businessType = BusinessType.SELECT, businessTypeName = "获取所有表格")
    public Result<List<Luckysheet>> all() {
        List<Luckysheet> list = luckysheetService.findAll();
        return Result.success(list);
    }

    /**
     * 根据ID获取表格
     */
    @GetMapping("/{id}")
    @OperLog(title = "在线Excel编辑器", businessType = BusinessType.SELECT, businessTypeName = "获取表格详情")
    public Result<Luckysheet> getById(@PathVariable String id) {
        Luckysheet luckysheet = luckysheetService.findById(id);
        if (luckysheet == null) {
            return Result.error("表格不存在");
        }
        return Result.success(luckysheet);
    }

    /**
     * 保存表格
     */
    @PostMapping("/save")
    @OperLog(title = "在线Excel编辑器", businessType = BusinessType.INSERT, businessTypeName = "保存表格")
    public Result<Luckysheet> save(@RequestBody Luckysheet luckysheet) {
        Luckysheet saved = luckysheetService.save(luckysheet);
        return Result.success(saved);
    }

    /**
     * 更新表格
     */
    @PutMapping("/update/{id}")
    @OperLog(title = "在线Excel编辑器", businessType = BusinessType.UPDATE, businessTypeName = "更新表格")
    public Result<Luckysheet> update(@PathVariable String id, @RequestBody Luckysheet luckysheet) {
        Luckysheet existing = luckysheetService.findById(id);
        if (existing == null) {
            return Result.error("表格不存在");
        }
        luckysheet.setId(id);
        Luckysheet updated = luckysheetService.save(luckysheet);
        return Result.success(updated);
    }

    /**
     * 删除表格
     */
    @DeleteMapping("/delete/{id}")
    @OperLog(title = "在线Excel编辑器", businessType = BusinessType.DELETE, businessTypeName = "删除表格")
    public Result<String> delete(@PathVariable String id) {
        Luckysheet existing = luckysheetService.findById(id);
        if (existing == null) {
            return Result.error("表格不存在");
        }
        luckysheetService.deleteById(id);
        return Result.success("删除成功");
    }

    /**
     * 批量删除表格
     */
    @DeleteMapping("/delete")
    @OperLog(title = "在线Excel编辑器", businessType = BusinessType.DELETE, businessTypeName = "批量删除表格")
    public Result<String> deleteBatch(@RequestBody List<String> ids) {
        luckysheetService.deleteByIds(ids);
        return Result.success("批量删除成功");
    }
}
