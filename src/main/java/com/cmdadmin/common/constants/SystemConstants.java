package com.cmdadmin.common.constants;

/**
 * 系统常量类
 * 统一管理系统中的常量值，避免魔法字符串和魔法数字
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
public final class SystemConstants {

    private SystemConstants() {
        // 私有构造函数，防止实例化
    }

    /**
     * 状态常量
     */
    public static final class Status {
        /**
         * 正常
         */
        public static final String NORMAL = "0";
        /**
         * 停用
         */
        public static final String DISABLED = "1";
        /**
         * 删除
         */
        public static final String DELETED = "2";
    }

    /**
     * 菜单类型常量
     */
    public static final class MenuType {
        /**
         * 目录
         */
        public static final String CATALOG = "C";
        /**
         * 菜单
         */
        public static final String MENU = "M";
        /**
         * 按钮
         */
        public static final String BUTTON = "F";
    }

    /**
     * 是否常量
     */
    public static final class YesNo {
        /**
         * 是
         */
        public static final String YES = "0";
        /**
         * 否
         */
        public static final String NO = "1";
    }

    /**
     * 显示状态常量
     */
    public static final class Visible {
        /**
         * 显示
         */
        public static final String SHOW = "0";
        /**
         * 隐藏
         */
        public static final String HIDE = "1";
    }

    /**
     * 用户状态常量
     */
    public static final class UserStatus {
        /**
         * 正常
         */
        public static final String NORMAL = "0";
        /**
         * 停用
         */
        public static final String DISABLED = "1";
        /**
         * 锁定
         */
        public static final String LOCKED = "2";
    }

    /**
     * 性别常量
     */
    public static final class Gender {
        /**
         * 男
         */
        public static final String MALE = "0";
        /**
         * 女
         */
        public static final String FEMALE = "1";
        /**
         * 未知
         */
        public static final String UNKNOWN = "2";
    }

    /**
     * 任务状态常量
     */
    public static final class JobStatus {
        /**
         * 正常
         */
        public static final String NORMAL = "0";
        /**
         * 暂停
         */
        public static final String PAUSED = "1";
    }

    /**
     * 登录状态常量
     */
    public static final class LoginStatus {
        /**
         * 成功
         */
        public static final String SUCCESS = "0";
        /**
         * 失败
         */
        public static final String FAIL = "1";
    }

    /**
     * 操作类型常量
     */
    public static final class OperType {
        /**
         * 新增
         */
        public static final String INSERT = "1";
        /**
         * 修改
         */
        public static final String UPDATE = "2";
        /**
         * 删除
         */
        public static final String DELETE = "3";
        /**
         * 授权
         */
        public static final String GRANT = "4";
        /**
         * 导出
         */
        public static final String EXPORT = "5";
        /**
         * 导入
         */
        public static final String IMPORT = "6";
        /**
         * 强退
         */
        public static final String FORCE = "7";
        /**
         * 生成代码
         */
        public static final String GENCODE = "8";
        /**
         * 清空数据
         */
        public static final String CLEAN = "9";
    }

    /**
     * 缓存相关常量
     */
    public static final class Cache {
        /**
         * 字典缓存前缀
         */
        public static final String DICT_PREFIX = "dict:";
        /**
         * 用户缓存前缀
         */
        public static final String USER_PREFIX = "user:";
        /**
         * 角色缓存前缀
         */
        public static final String ROLE_PREFIX = "role:";
        /**
         * 菜单缓存前缀
         */
        public static final String MENU_PREFIX = "menu:";
    }

    /**
     * 默认密码
     */
    public static final String DEFAULT_PASSWORD = "admin123";

    /**
     * 管理员角色编码
     */
    public static final String ADMIN_ROLE_CODE = "admin";

    /**
     * 普通用户角色编码
     */
    public static final String USER_ROLE_CODE = "user";

    /**
     * 部门经理角色编码
     */
    public static final String DEPT_MANAGER_ROLE_CODE = "dept_manager";

    /**
     * 财务经理角色编码
     */
    public static final String FINANCE_MANAGER_ROLE_CODE = "finance_manager";

    /**
     * HR经理角色编码
     */
    public static final String HR_MANAGER_ROLE_CODE = "hr_manager";

    /**
     * 根节点ID
     */
    public static final String ROOT_NODE_ID = "0";
}
