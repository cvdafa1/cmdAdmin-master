package com.cmdadmin.example.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/**
 * 在线 Excel 表格数据实体
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Data
@Entity
@Table(name = "example_luckysheet")
public class Luckysheet {

    @Id
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "sheet_name", nullable = false, length = 200)
    private String sheetName;

    @Lob
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "sheet_data", nullable = false, columnDefinition = "text")
    private String sheetData;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "create_by", length = 50)
    private String createBy;

    @CreationTimestamp
    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "update_by", length = 50)
    private String updateBy;

    @UpdateTimestamp
    @Column(name = "update_time")
    private LocalDateTime updateTime;

    @Column(name = "remark", length = 500)
    private String remark;
}
