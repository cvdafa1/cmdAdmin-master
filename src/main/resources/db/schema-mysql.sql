-- 数据库初始化脚本 - MySQL 8.0 版本
-- 企业级管理系统脚手架

-- 注意：使用 CHAR(36) 存储 UUID，使用 (uuid_to_bin(uuid())) 生成 UUID

-- 创建菜单表
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id CHAR(36) DEFAULT (UUID()) PRIMARY KEY,
    parent_id CHAR(36),
    menu_name VARCHAR(100) NOT NULL,
    menu_type VARCHAR(10) NOT NULL,
    path VARCHAR(255),
    component VARCHAR(255),
    perms VARCHAR(100),
    icon VARCHAR(100),
    order_num INT DEFAULT 0,
    is_frame TINYINT(1) DEFAULT 0,
    is_cache TINYINT(1) DEFAULT 0,
    visible VARCHAR(10) DEFAULT '0',
    status VARCHAR(10) DEFAULT '0',
    create_by VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    remark VARCHAR(500)
);

-- 创建角色表
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id CHAR(36) DEFAULT (UUID()) PRIMARY KEY,
    role_name VARCHAR(100) NOT NULL,
    role_key VARCHAR(100) NOT NULL,
    data_scope VARCHAR(10) DEFAULT '1',
    status VARCHAR(10) DEFAULT '0',
    create_by VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    remark VARCHAR(500)
);

-- 创建用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id CHAR(36) DEFAULT (UUID()) PRIMARY KEY,
    dept_id CHAR(36),
    user_name VARCHAR(50) NOT NULL UNIQUE,
    nick_name VARCHAR(100) NOT NULL,
    user_type VARCHAR(20) DEFAULT '00',
    email VARCHAR(100),
    phonenumber VARCHAR(11),
    sex VARCHAR(1) DEFAULT '0',
    avatar VARCHAR(255),
    password VARCHAR(255) NOT NULL,
    status VARCHAR(10) DEFAULT '0',
    del_flag VARCHAR(1) DEFAULT '0',
    login_ip VARCHAR(128),
    login_date TIMESTAMP,
    create_by VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    remark VARCHAR(500)
);

-- 创建角色菜单关联表
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    id CHAR(36) DEFAULT (UUID()) PRIMARY KEY,
    role_id CHAR(36) NOT NULL,
    menu_id CHAR(36) NOT NULL,
    UNIQUE KEY uk_role_menu (role_id, menu_id)
);

-- 创建角色部门关联表（用于数据权限）
DROP TABLE IF EXISTS sys_role_dept;
CREATE TABLE sys_role_dept (
    id CHAR(36) DEFAULT (UUID()) PRIMARY KEY,
    role_id CHAR(36) NOT NULL,
    dept_id CHAR(36) NOT NULL,
    UNIQUE KEY uk_role_dept (role_id, dept_id)
);

-- 创建用户角色关联表
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id CHAR(36) DEFAULT (UUID()) PRIMARY KEY,
    user_id CHAR(36) NOT NULL,
    role_id CHAR(36) NOT NULL,
    UNIQUE KEY uk_user_role (user_id, role_id)
);

-- 创建岗位表
DROP TABLE IF EXISTS sys_post;
CREATE TABLE sys_post (
    id CHAR(36) DEFAULT (UUID()) PRIMARY KEY,
    post_name VARCHAR(100) NOT NULL,
    post_code VARCHAR(100) NOT NULL,
    post_sort INT DEFAULT 0,
    status VARCHAR(10) DEFAULT '0',
    del_flag VARCHAR(1) DEFAULT '0',
    create_by VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    remark VARCHAR(500)
);

-- 创建用户岗位关联表
DROP TABLE IF EXISTS sys_user_post;
CREATE TABLE sys_user_post (
    id CHAR(36) DEFAULT (UUID()) PRIMARY KEY,
    user_id CHAR(36) NOT NULL,
    post_id CHAR(36) NOT NULL,
    UNIQUE KEY uk_user_post (user_id, post_id)
);

-- 创建部门表
DROP TABLE IF EXISTS sys_dept;
CREATE TABLE sys_dept (
    id CHAR(36) DEFAULT (UUID()) PRIMARY KEY,
    parent_id CHAR(36),
    dept_name VARCHAR(100) NOT NULL,
    order_num INT DEFAULT 0,
    leader VARCHAR(50),
    phone VARCHAR(11),
    email VARCHAR(100),
    status VARCHAR(10) DEFAULT '0',
    del_flag VARCHAR(1) DEFAULT '0',
    create_by VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    remark VARCHAR(500)
);

-- 创建字典类型表
DROP TABLE IF EXISTS sys_dict_type;
CREATE TABLE sys_dict_type (
    id CHAR(36) DEFAULT (UUID()) PRIMARY KEY,
    dict_name VARCHAR(100) NOT NULL,
    dict_type VARCHAR(100) NOT NULL UNIQUE,
    status VARCHAR(10) DEFAULT '0',
    sort_order INT DEFAULT 0,
    create_by VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    remark VARCHAR(500)
);

-- 创建字典项表
DROP TABLE IF EXISTS sys_dict_item;
CREATE TABLE sys_dict_item (
    id CHAR(36) DEFAULT (UUID()) PRIMARY KEY,
    dict_type_id CHAR(36) NOT NULL,
    dict_label VARCHAR(100) NOT NULL,
    dict_value VARCHAR(100) NOT NULL,
    status VARCHAR(10) DEFAULT '0',
    sort_order INT DEFAULT 0,
    css_class VARCHAR(100),
    is_default VARCHAR(1) DEFAULT 'N',
    create_by VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    remark VARCHAR(500)
);

-- 创建索引以提高查询性能
CREATE INDEX idx_menu_parent ON sys_menu(parent_id);
CREATE INDEX idx_user_dept ON sys_user(dept_id);
CREATE INDEX idx_dept_parent ON sys_dept(parent_id);
CREATE INDEX idx_role_menu_role ON sys_role_menu(role_id);
CREATE INDEX idx_role_menu_menu ON sys_role_menu(menu_id);
CREATE INDEX idx_role_dept_role ON sys_role_dept(role_id);
CREATE INDEX idx_role_dept_dept ON sys_role_dept(dept_id);
CREATE INDEX idx_user_role_user ON sys_user_role(user_id);
CREATE INDEX idx_user_role_role ON sys_user_role(role_id);
CREATE INDEX idx_dict_item_type ON sys_dict_item(dict_type_id);
CREATE INDEX idx_dict_type ON sys_dict_type(dict_type);
CREATE INDEX idx_user_post_user ON sys_user_post(user_id);
CREATE INDEX idx_user_post_post ON sys_user_post(post_id);

-- 创建登录日志表
DROP TABLE IF EXISTS sys_login_log;
CREATE TABLE sys_login_log (
    id CHAR(36) DEFAULT (UUID()) PRIMARY KEY,
    user_id CHAR(36),
    user_name VARCHAR(100),
    login_ip VARCHAR(128),
    login_location VARCHAR(255),
    browser VARCHAR(100),
    os VARCHAR(100),
    status VARCHAR(1) NOT NULL,
    msg VARCHAR(500),
    login_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    remark VARCHAR(500)
);

-- 创建操作日志表
DROP TABLE IF EXISTS sys_oper_log;
CREATE TABLE sys_oper_log (
    id CHAR(36) DEFAULT (UUID()) PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    business_type VARCHAR(2) NOT NULL,
    business_type_name VARCHAR(50),
    method VARCHAR(255),
    request_method VARCHAR(10),
    operator_type VARCHAR(1),
    oper_id CHAR(36),
    oper_name VARCHAR(100),
    dept_name VARCHAR(100),
    oper_url VARCHAR(255),
    oper_ip VARCHAR(128),
    oper_location VARCHAR(255),
    oper_param TEXT,
    json_result TEXT,
    status VARCHAR(1) NOT NULL,
    error_msg TEXT,
    oper_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    cost_time BIGINT,
    create_by VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    remark VARCHAR(500)
);

-- 创建异常日志表
DROP TABLE IF EXISTS sys_exception_log;
CREATE TABLE sys_exception_log (
    id CHAR(36) DEFAULT (UUID()) PRIMARY KEY,
    exception_type VARCHAR(255),
    exception_msg TEXT,
    exception_stack TEXT,
    method VARCHAR(255),
    request_url VARCHAR(255),
    request_method VARCHAR(10),
    oper_ip VARCHAR(128),
    oper_id CHAR(36),
    oper_name VARCHAR(100),
    request_param TEXT,
    user_agent TEXT,
    exception_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    remark VARCHAR(500)
);

-- 创建日志表索引
CREATE INDEX idx_login_log_user ON sys_login_log(user_id);
CREATE INDEX idx_login_log_time ON sys_login_log(login_time);
CREATE INDEX idx_oper_log_user ON sys_oper_log(oper_id);
CREATE INDEX idx_oper_log_time ON sys_oper_log(oper_time);
CREATE INDEX idx_exception_log_time ON sys_exception_log(exception_time);
CREATE INDEX idx_exception_log_user ON sys_exception_log(oper_id);

-- 索引说明：
-- 1. idx_menu_parent: 用于菜单树查询
-- 2. idx_user_dept: 用于按部门查询用户
-- 3. idx_dept_parent: 用于部门树查询
-- 4. idx_role_menu_role: 用于按角色查询菜单权限
-- 5. idx_role_menu_menu: 用于按菜单查询角色
-- 6. idx_user_role_user: 用于按用户查询角色
-- 7. idx_user_role_role: 用于按角色查询用户
-- 8. idx_user_post_user: 用于按用户查询岗位
-- 9. idx_user_post_post: 用于按岗位查询用户

-- 创建定时任务调度表
DROP TABLE IF EXISTS sys_job;
CREATE TABLE sys_job (
    id CHAR(36) DEFAULT (UUID()) PRIMARY KEY,
    job_name VARCHAR(100) NOT NULL,
    job_group VARCHAR(100) NOT NULL DEFAULT 'DEFAULT',
    invoke_target VARCHAR(500) NOT NULL,
    cron_expression VARCHAR(255) NOT NULL,
    misfire_policy VARCHAR(20) DEFAULT '3',
    concurrent VARCHAR(1) DEFAULT '1',
    status VARCHAR(1) DEFAULT '0',
    remark VARCHAR(500),
    create_by VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_job_name_group (job_name, job_group)
);

-- 创建定时任务日志表
DROP TABLE IF EXISTS sys_job_log;
CREATE TABLE sys_job_log (
    id CHAR(36) DEFAULT (UUID()) PRIMARY KEY,
    job_name VARCHAR(100) NOT NULL,
    job_group VARCHAR(100) NOT NULL,
    job_params TEXT,
    status VARCHAR(1) NOT NULL DEFAULT '0',
    result TEXT,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP,
    execute_time BIGINT,
    error_msg TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建定时任务相关索引
CREATE INDEX idx_job_name_group ON sys_job(job_name, job_group);
CREATE INDEX idx_job_status ON sys_job(status);
CREATE INDEX idx_job_log_name ON sys_job_log(job_name);
CREATE INDEX idx_job_log_status ON sys_job_log(status);
CREATE INDEX idx_job_log_time ON sys_job_log(create_time);

-- 创建参数管理表
DROP TABLE IF EXISTS sys_param;
CREATE TABLE sys_param (
    id CHAR(36) DEFAULT (UUID()) PRIMARY KEY,
    param_key VARCHAR(100) NOT NULL UNIQUE,
    param_value VARCHAR(500) NOT NULL,
    param_name VARCHAR(100) NOT NULL,
    param_type VARCHAR(10),
    description VARCHAR(500),
    status VARCHAR(10) DEFAULT '0',
    sort_order INT DEFAULT 0,
    create_by VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    remark VARCHAR(500)
);

-- 创建通知公告表
DROP TABLE IF EXISTS sys_notice;
CREATE TABLE sys_notice (
    id CHAR(36) DEFAULT (UUID()) PRIMARY KEY,
    notice_title VARCHAR(200) NOT NULL,
    notice_content TEXT NOT NULL,
    notice_type VARCHAR(10),
    status VARCHAR(10) DEFAULT '0',
    publisher VARCHAR(50),
    publish_time TIMESTAMP,
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    read_count INT DEFAULT 0,
    create_by VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    remark VARCHAR(500)
);

-- 创建索引
CREATE INDEX idx_param_key ON sys_param(param_key);
CREATE INDEX idx_param_type ON sys_param(param_type);
CREATE INDEX idx_param_status ON sys_param(status);
CREATE INDEX idx_notice_type ON sys_notice(notice_type);
CREATE INDEX idx_notice_status ON sys_notice(status);

-- ============================================
-- 在线 Excel 表格数据存储表
-- ============================================
DROP TABLE IF EXISTS example_luckysheet;
CREATE TABLE example_luckysheet (
    id CHAR(36) DEFAULT (UUID()) PRIMARY KEY,
    sheet_name VARCHAR(200) NOT NULL,
    sheet_data TEXT NOT NULL,
    description VARCHAR(500),
    create_by VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    remark VARCHAR(500)
);

-- 创建索引
CREATE INDEX idx_luckysheet_name ON example_luckysheet(sheet_name);
CREATE INDEX idx_luckysheet_create_time ON example_luckysheet(create_time);
