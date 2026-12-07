package com.cmdadmin.example.repository;

import com.cmdadmin.example.entity.Luckysheet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 在线 Excel 表格数据 Repository
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Repository
public interface LuckysheetRepository extends JpaRepository<Luckysheet, String>, JpaSpecificationExecutor<Luckysheet> {

    /**
     * 根据表格名称模糊查询
     */
    List<Luckysheet> findBySheetNameContainingOrderByCreateTimeDesc(String sheetName);

    /**
     * 根据创建者查询
     */
    List<Luckysheet> findByCreateByOrderByCreateTimeDesc(String createBy);
}
