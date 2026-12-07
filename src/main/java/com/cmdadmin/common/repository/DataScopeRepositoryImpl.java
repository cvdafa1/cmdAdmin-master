package com.cmdadmin.common.repository;

import com.cmdadmin.common.aspect.DataScopeContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据权限 Repository 实现类
 * 自动处理数据权限过滤
 *
 * @param <T> 实体类型
 * @param <ID> 主键类型
 * @author cmdAdmin
 * @since 1.0.0
 */
public class DataScopeRepositoryImpl<T, ID> extends SimpleJpaRepository<T, ID> {

    private final EntityManager entityManager;
    private final JpaEntityInformation<T, ?> entityInformation;

    public DataScopeRepositoryImpl(JpaEntityInformation<T, ?> entityInformation, EntityManager entityManager) {
        super(entityInformation, entityManager);
        this.entityManager = entityManager;
        this.entityInformation = entityInformation;
    }

    @Override
    public Page<T> findAll(Specification<T> spec, Pageable pageable) {
        // 获取数据权限条件
        Specification<T> dataScopeSpec = buildDataScopeSpecification();

        // 合并条件
        Specification<T> finalSpec = spec != null ? spec.and(dataScopeSpec) : dataScopeSpec;

        return super.findAll(finalSpec, pageable);
    }

    @Override
    public List<T> findAll(Specification<T> spec) {
        // 获取数据权限条件
        Specification<T> dataScopeSpec = buildDataScopeSpecification();

        // 合并条件
        Specification<T> finalSpec = spec != null ? spec.and(dataScopeSpec) : dataScopeSpec;

        return super.findAll(finalSpec);
    }

    /**
     * 构建数据权限 Specification
     */
    private Specification<T> buildDataScopeSpecification() {
        return (root, query, cb) -> {
            // 从上下文获取数据权限 SQL 条件
            String dataScopeSql = DataScopeContext.getSql();

            if (dataScopeSql == null || dataScopeSql.isEmpty()) {
                // 没有数据权限条件，返回恒真条件
                return cb.conjunction();
            }

            // 解析 SQL 条件
            // 这里需要解析类似 "AND (dept_id = 'xxx' OR create_by = 'xxx')" 的字符串
            // 并转换为 JPA Criteria Predicate

            // 简化处理：直接使用原生 SQL 条件
            // 这种方式不够优雅，但可以实现功能
            return parseDataScopeSql(root, cb, dataScopeSql);
        };
    }

    /**
     * 解析数据权限 SQL 条件
     */
    private Predicate parseDataScopeSql(Root<T> root, CriteriaBuilder cb, String sql) {
        // 移除开头的 AND
        String condition = sql.trim();
        if (condition.toUpperCase().startsWith("AND")) {
            condition = condition.substring(3).trim();
        }

        // 移除括号
        if (condition.startsWith("(") && condition.endsWith(")")) {
            condition = condition.substring(1, condition.length() - 1).trim();
        }

        // 解析 OR 条件
        String[] orParts = condition.split("\\s+OR\\s+");
        List<Predicate> orPredicates = new ArrayList<>();

        for (String orPart : orParts) {
            orPart = orPart.trim();
            if (orPart.isEmpty()) continue;

            // 解析单个条件
            Predicate predicate = parseSingleCondition(root, cb, orPart);
            if (predicate != null) {
                orPredicates.add(predicate);
            }
        }

        if (orPredicates.isEmpty()) {
            return cb.conjunction();
        }

        return cb.or(orPredicates.toArray(new Predicate[0]));
    }

    /**
     * 解析单个条件
     */
    private Predicate parseSingleCondition(Root<T> root, CriteriaBuilder cb, String condition) {
        // 解析 dept_id IN ('xxx','yyy')
        if (condition.contains(" IN ")) {
            return parseInCondition(root, cb, condition);
        }

        // 解析 dept_id = 'xxx'
        if (condition.contains(" = ")) {
            return parseEqualCondition(root, cb, condition);
        }

        return null;
    }

    /**
     * 解析 IN 条件
     */
    private Predicate parseInCondition(Root<T> root, CriteriaBuilder cb, String condition) {
        int inIndex = condition.toUpperCase().indexOf(" IN ");
        String fieldPart = condition.substring(0, inIndex).trim();
        String valuePart = condition.substring(inIndex + 4).trim();

        // 获取字段名（去除别名）
        String fieldName = fieldPart.contains(".") ? fieldPart.substring(fieldPart.indexOf(".") + 1) : fieldPart;

        // 将下划线命名转换为驼峰命名
        fieldName = toCamelCase(fieldName);

        // 解析值列表
        valuePart = valuePart.replace("(", "").replace(")", "").replace("'", "");
        String[] values = valuePart.split(",");

        List<String> valueList = new ArrayList<>();
        for (String value : values) {
            valueList.add(value.trim());
        }

        return root.get(fieldName).in(valueList);
    }

    /**
     * 解析等于条件
     */
    private Predicate parseEqualCondition(Root<T> root, CriteriaBuilder cb, String condition) {
        int eqIndex = condition.indexOf(" = ");
        String fieldPart = condition.substring(0, eqIndex).trim();
        String valuePart = condition.substring(eqIndex + 3).trim();

        // 获取字段名（去除别名）
        String fieldName = fieldPart.contains(".") ? fieldPart.substring(fieldPart.indexOf(".") + 1) : fieldPart;

        // 将下划线命名转换为驼峰命名
        fieldName = toCamelCase(fieldName);

        // 移除引号
        String value = valuePart.replace("'", "");

        return cb.equal(root.get(fieldName), value);
    }

    /**
     * 将下划线命名转换为驼峰命名
     * 例如: dept_id -> deptId, create_by -> createBy
     */
    private String toCamelCase(String underscoreName) {
        if (underscoreName == null || underscoreName.isEmpty()) {
            return underscoreName;
        }

        StringBuilder result = new StringBuilder();
        boolean nextUpperCase = false;

        for (char c : underscoreName.toCharArray()) {
            if (c == '_') {
                nextUpperCase = true;
            } else if (nextUpperCase) {
                result.append(Character.toUpperCase(c));
                nextUpperCase = false;
            } else {
                result.append(c);
            }
        }

        return result.toString();
    }
}
