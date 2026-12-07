package com.cmdadmin.example.controller;

import com.cmdadmin.common.annotation.OperLog;
import com.cmdadmin.common.constants.BusinessType;
import com.cmdadmin.common.response.Result;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 虚拟滚动表格示例控制器
 * 演示大数据量表格的分页加载和虚拟滚动
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@RestController
@RequestMapping("/example/virtual-scroll")
@RequiredArgsConstructor
public class VirtualScrollController {

    private static final String[] NAMES = {"张三", "李四", "王五", "赵六", "钱七", "孙八", "周九", "吴十", "郑十一", "王十二"};
    private static final String[] DEPARTMENTS = {"技术部", "产品部", "运营部", "市场部", "人事部", "财务部", "销售部", "客服部"};
    private static final String[] POSITIONS = {"工程师", "产品经理", "运营专员", "市场经理", "HR", "会计", "销售代表", "客服"};
    private static final String[] CITIES = {"北京", "上海", "广州", "深圳", "杭州", "成都", "武汉", "西安"};
    private static final String[] STATUSES = {"在职", "离职", "试用期", "休假"};
    private static final Random RANDOM = new Random();

    /**
     * 获取大数据量列表（支持分页）
     * 用于演示虚拟滚动表格
     */
    @GetMapping("/list")
    @OperLog(title = "虚拟滚动表格", businessType = BusinessType.SELECT, businessTypeName = "查询数据")
    public Result<Page<UserData>> getList(
            @PageableDefault(size = 100) Pageable pageable,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String status) {

        // 生成模拟数据
        List<UserData> allData = generateMockData(10000);

        // 过滤数据
        List<UserData> filteredData = allData.stream()
                .filter(item -> {
                    if (keyword != null && !keyword.isEmpty()) {
                        return item.getName().contains(keyword) ||
                               item.getEmail().contains(keyword) ||
                               item.getPhone().contains(keyword);
                    }
                    return true;
                })
                .filter(item -> {
                    if (department != null && !department.isEmpty()) {
                        return department.equals(item.getDepartment());
                    }
                    return true;
                })
                .filter(item -> {
                    if (status != null && !status.isEmpty()) {
                        return status.equals(item.getStatus());
                    }
                    return true;
                })
                .toList();

        // 使用 Spring Data 的分页
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filteredData.size());
        List<UserData> pageData = start < filteredData.size() ? filteredData.subList(start, end) : new ArrayList<>();
        
        Page<UserData> resultPage = new PageImpl<>(pageData, pageable, filteredData.size());
        return Result.success(resultPage);
    }

    /**
     * 获取部门列表（用于筛选）
     */
    @GetMapping("/departments")
    @OperLog(title = "虚拟滚动表格", businessType = BusinessType.SELECT, businessTypeName = "获取部门列表")
    public Result<List<String>> getDepartments() {
        return Result.success(List.of(DEPARTMENTS));
    }

    /**
     * 获取状态列表（用于筛选）
     */
    @GetMapping("/statuses")
    @OperLog(title = "虚拟滚动表格", businessType = BusinessType.SELECT, businessTypeName = "获取状态列表")
    public Result<List<String>> getStatuses() {
        return Result.success(List.of(STATUSES));
    }

    /**
     * 生成模拟数据
     */
    private List<UserData> generateMockData(int count) {
        List<UserData> data = new ArrayList<>(count);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        for (int i = 1; i <= count; i++) {
            UserData user = new UserData();
            user.setId(String.valueOf(i));
            user.setName(NAMES[RANDOM.nextInt(NAMES.length)] + i);
            user.setAge(22 + RANDOM.nextInt(20));
            user.setDepartment(DEPARTMENTS[RANDOM.nextInt(DEPARTMENTS.length)]);
            user.setPosition(POSITIONS[RANDOM.nextInt(POSITIONS.length)]);
            user.setCity(CITIES[RANDOM.nextInt(CITIES.length)]);
            user.setStatus(STATUSES[RANDOM.nextInt(STATUSES.length)]);
            user.setSalary(5000 + RANDOM.nextInt(20000));
            user.setPhone("138" + String.format("%08d", RANDOM.nextInt(100000000)));
            user.setEmail("user" + i + "@example.com");
            user.setJoinDate(LocalDateTime.now().minusDays(RANDOM.nextInt(3650)).format(formatter));
            user.setAddress(CITIES[RANDOM.nextInt(CITIES.length)] + "市" + (RANDOM.nextInt(100) + 1) + "号街道");
            user.setPerformance(RANDOM.nextInt(100));
            data.add(user);
        }

        return data;
    }

    @Data
    public static class UserData {
        private String id;
        private String name;
        private int age;
        private String department;
        private String position;
        private String city;
        private String status;
        private int salary;
        private String phone;
        private String email;
        private String joinDate;
        private String address;
        private int performance;
    }
}
