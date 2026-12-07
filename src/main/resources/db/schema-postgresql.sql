-- 数据库初始化脚本
-- 企业级管理系统脚手架

-- 注意：不需要创建 uuid-ossp 扩展，因为使用 CHAR(36) 存储 UUID

-- 创建菜单表
drop table if exists sys_menu cascade;
create table sys_menu (
                         id char(36) default gen_random_uuid() primary key,
                          parent_id char(36),
                          menu_name varchar(100) not null,
                          menu_type varchar(10) not null,
                          path varchar(255),
                          component varchar(255),
                          perms varchar(100),
                          icon varchar(100),
                          order_num int default 0,
                          is_frame boolean default false,
                          is_cache boolean default false,
                          visible varchar(10) default '0',
                          status varchar(10) default '0',
                          create_by varchar(50),
                          create_time timestamp default current_timestamp,
                          update_by varchar(50),
                          update_time timestamp default current_timestamp,
                          remark varchar(500)
);

-- 创建角色表
drop table if exists sys_role cascade;
create table sys_role (
                         id char(36) default gen_random_uuid() primary key,
                          role_name varchar(100) not null,
                          role_key varchar(100) not null,
                          data_scope varchar(10) default '1',
                          status varchar(10) default '0',
                          create_by varchar(50),
                          create_time timestamp default current_timestamp,
                          update_by varchar(50),
                          update_time timestamp default current_timestamp,
                          remark varchar(500)
);

-- 创建用户表
drop table if exists sys_user cascade;
create table sys_user (
                         id char(36) default gen_random_uuid() primary key,
                          dept_id char(36),
                          user_name varchar(50) not null unique,
                          nick_name varchar(100) not null,
                          user_type varchar(20) default '00',
                          email varchar(100),
                          phonenumber varchar(11),
                          sex varchar(1) default '0',
                          avatar varchar(255),
                          password varchar(255) not null,
                          status varchar(10) default '0',
                          del_flag varchar(1) default '0',
                          login_ip varchar(128),
                          login_date timestamp,
                          create_by varchar(50),
                          create_time timestamp default current_timestamp,
                          update_by varchar(50),
                          update_time timestamp default current_timestamp,
                          remark varchar(500)
);

-- 创建角色菜单关联表
drop table if exists sys_role_menu cascade;
create table sys_role_menu (
                              id char(36) default gen_random_uuid() primary key,
                               role_id char(36) not null,
                               menu_id char(36) not null,
                               unique(role_id, menu_id)
);

-- 创建角色部门关联表（用于数据权限）
drop table if exists sys_role_dept cascade;
create table sys_role_dept (
                              id char(36) default gen_random_uuid() primary key,
                               role_id char(36) not null,
                               dept_id char(36) not null,
                               unique(role_id, dept_id)
);

-- 创建用户角色关联表
drop table if exists sys_user_role cascade;
create table sys_user_role (
                              id char(36) default gen_random_uuid() primary key,
                               user_id char(36) not null,
                               role_id char(36) not null,
                               unique(user_id, role_id)
);

-- 创建岗位表
drop table if exists sys_post cascade;
create table sys_post (
                         id char(36) default gen_random_uuid() primary key,
                          post_name varchar(100) not null,
                          post_code varchar(100) not null,
                          post_sort int default 0,
                          status varchar(10) default '0',
                          del_flag varchar(1) default '0',
                          create_by varchar(50),
                          create_time timestamp default current_timestamp,
                          update_by varchar(50),
                          update_time timestamp default current_timestamp,
                          remark varchar(500)
);

-- 创建用户岗位关联表
drop table if exists sys_user_post cascade;
create table sys_user_post (
                              id char(36) default gen_random_uuid() primary key,
                               user_id char(36) not null,
                               post_id char(36) not null,
                               unique(user_id, post_id)
);

-- 创建部门表
drop table if exists sys_dept cascade;
create table sys_dept (
                         id char(36) default gen_random_uuid() primary key,
                          parent_id char(36),
                          dept_name varchar(100) not null,
                          order_num int default 0,
                          leader varchar(50),
                          phone varchar(11),
                          email varchar(100),
                          status varchar(10) default '0',
                          del_flag varchar(1) default '0',
                          create_by varchar(50),
                          create_time timestamp default current_timestamp,
                          update_by varchar(50),
                          update_time timestamp default current_timestamp,
                          remark varchar(500)
);

-- 创建字典类型表
drop table if exists sys_dict_type cascade;
create table sys_dict_type (
                             id char(36) default gen_random_uuid() primary key,
                              dict_name varchar(100) not null,
                              dict_type varchar(100) not null unique,
                              status varchar(10) default '0',
                              sort_order int default 0,
                              create_by varchar(50),
                              create_time timestamp default current_timestamp,
                              update_by varchar(50),
                              update_time timestamp default current_timestamp,
                              remark varchar(500)
);

-- 创建字典项表
drop table if exists sys_dict_item cascade;
create table sys_dict_item (
                            id char(36) default gen_random_uuid() primary key,
                             dict_type_id char(36) not null,
                             dict_label varchar(100) not null,
                             dict_value varchar(100) not null,
                             status varchar(10) default '0',
                             sort_order int default 0,
                             css_class varchar(100),
                             is_default varchar(1) default 'N',
                             create_by varchar(50),
                             create_time timestamp default current_timestamp,
                             update_by varchar(50),
                             update_time timestamp default current_timestamp,
                             remark varchar(500)
);

-- 创建索引以提高查询性能
create index idx_menu_parent on sys_menu(parent_id);
create index idx_user_dept on sys_user(dept_id);
create index idx_dept_parent on sys_dept(parent_id);
create index idx_role_menu_role on sys_role_menu(role_id);
create index idx_role_menu_menu on sys_role_menu(menu_id);
create index idx_role_dept_role on sys_role_dept(role_id);
create index idx_role_dept_dept on sys_role_dept(dept_id);

-- ============================================
-- 数据权限示例表
-- ============================================

-- 创建销售订单表（用于数据权限示例）
drop table if exists example_sales_order cascade;
create table example_sales_order (
    id char(36) default gen_random_uuid() primary key,
    order_no varchar(64) not null unique,
    customer_name varchar(100),
    amount decimal(18, 2),
    dept_id char(36),
    dept_name varchar(100),
    create_by char(36),
    create_by_name varchar(100),
    create_time timestamp default current_timestamp,
    status char(1) default '0',
    remark varchar(500)
);

-- 创建部门销售统计表（用于数据权限示例）
drop table if exists example_dept_sales cascade;
create table example_dept_sales (
    id char(36) default gen_random_uuid() primary key,
    dept_id char(36),
    dept_name varchar(100),
    sales_month varchar(7),
    sales_amount decimal(18, 2),
    order_count int,
    create_by char(36),
    create_time timestamp default current_timestamp,
    unique(dept_id, sales_month)
);

-- 创建数据权限示例表的索引
create index idx_sales_order_dept_id on example_sales_order(dept_id);
create index idx_sales_order_create_by on example_sales_order(create_by);
create index idx_sales_order_create_time on example_sales_order(create_time);
create index idx_dept_sales_dept_id on example_dept_sales(dept_id);
create index idx_dept_sales_sales_month on example_dept_sales(sales_month);
create index idx_user_role_user on sys_user_role(user_id);
create index idx_user_role_role on sys_user_role(role_id);
create index idx_dict_item_type on sys_dict_item(dict_type_id);
create index idx_dict_type on sys_dict_type(dict_type);
create index idx_user_post_user on sys_user_post(user_id);
create index idx_user_post_post on sys_user_post(post_id);

-- 创建登录日志表
drop table if exists sys_login_log cascade;
create table sys_login_log (
                              id char(36) default gen_random_uuid() primary key,
                              user_id char(36),
                              user_name varchar(100),
                              login_ip varchar(128),
                              login_location varchar(255),
                              browser varchar(100),
                              os varchar(100),
                              status varchar(1) not null,
                              msg varchar(500),
                              login_time timestamp default current_timestamp,
                              create_by varchar(50),
                              create_time timestamp default current_timestamp,
                              update_by varchar(50),
                              update_time timestamp default current_timestamp,
                              remark varchar(500)
);

-- 创建操作日志表
drop table if exists sys_oper_log cascade;
create table sys_oper_log (
                              id char(36) default gen_random_uuid() primary key,
                              title varchar(100) not null,
                              business_type varchar(2) not null,
                              business_type_name varchar(50),
                              method varchar(255),
                              request_method varchar(10),
                              operator_type varchar(1),
                              oper_id char(36),
                              oper_name varchar(100),
                              dept_name varchar(100),
                              oper_url varchar(255),
                              oper_ip varchar(128),
                              oper_location varchar(255),
                              oper_param text,
                              json_result text,
                              status varchar(1) not null,
                              error_msg text,
                              oper_time timestamp default current_timestamp,
                              cost_time bigint,
                              create_by varchar(50),
                              create_time timestamp default current_timestamp,
                              update_by varchar(50),
                              update_time timestamp default current_timestamp,
                              remark varchar(500)
);

-- 创建异常日志表
drop table if exists sys_exception_log cascade;
create table sys_exception_log (
                                  id char(36) default gen_random_uuid() primary key,
                                  exception_type varchar(255),
                                  exception_msg text,
                                  exception_stack text,
                                  method varchar(255),
                                  request_url varchar(255),
                                  request_method varchar(10),
                                  oper_ip varchar(128),
                                  oper_id char(36),
                                  oper_name varchar(100),
                                  request_param text,
                                  user_agent text,
                                  exception_time timestamp default current_timestamp,
                                  create_by varchar(50),
                                  create_time timestamp default current_timestamp,
                                  update_by varchar(50),
                                  update_time timestamp default current_timestamp,
                                  remark varchar(500)
);

-- 创建日志表索引
create index idx_login_log_user on sys_login_log(user_id);
create index idx_login_log_time on sys_login_log(login_time);
create index idx_oper_log_user on sys_oper_log(oper_id);
create index idx_oper_log_time on sys_oper_log(oper_time);
create index idx_exception_log_time on sys_exception_log(exception_time);
create index idx_exception_log_user on sys_exception_log(oper_id);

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

-- 如果需要启用 uuid-ossp 扩展（如果需要使用 uuid_generate_v4() 函数）
-- CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 创建定时任务调度表
DROP TABLE IF EXISTS sys_job CASCADE;
CREATE TABLE sys_job (
    id CHAR(36) DEFAULT gen_random_uuid() PRIMARY KEY,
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
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(job_name, job_group)
);

-- 创建定时任务日志表
DROP TABLE IF EXISTS sys_job_log CASCADE;
CREATE TABLE sys_job_log (
    id CHAR(36) DEFAULT gen_random_uuid() PRIMARY KEY,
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
drop table if exists sys_param cascade;
create table sys_param (
                         id char(36) default gen_random_uuid() primary key,
                          param_key varchar(100) not null unique,
                          param_value varchar(500) not null,
                          param_name varchar(100) not null,
                          param_type varchar(10),
                          description varchar(500),
                          status varchar(10) default '0',
                          sort_order int default 0,
                          create_by varchar(50),
                          create_time timestamp default current_timestamp,
                          update_by varchar(50),
                          update_time timestamp default current_timestamp,
                          remark varchar(500)
);

-- 创建通知公告表
drop table if exists sys_notice cascade;
create table sys_notice (
                         id char(36) default gen_random_uuid() primary key,
                          notice_title varchar(200) not null,
                          notice_content text not null,
                          notice_type varchar(10),
                          status varchar(10) default '0',
                          publisher varchar(50),
                          publish_time timestamp,
                          start_time timestamp,
                          end_time timestamp,
                          read_count int default 0,
                          create_by varchar(50),
                          create_time timestamp default current_timestamp,
                          update_by varchar(50),
                          update_time timestamp default current_timestamp,
                          remark varchar(500)
);

-- 创建索引
create index idx_param_key on sys_param(param_key);
create index idx_param_type on sys_param(param_type);
create index idx_param_status on sys_param(status);
create index idx_notice_type on sys_notice(notice_type);
create index idx_notice_status on sys_notice(status);

-- 如果使用 PostgreSQL 13+，也可以使用内置的 gen_random_uuid() 函数
-- 将 default (uuid_generate_v4()) 改为 default gen_random_uuid()

-- ============================================
-- 在线 Excel 表格数据存储表
-- ============================================
drop table if exists example_luckysheet cascade;
create table example_luckysheet (
    id char(36) default gen_random_uuid() primary key,
    sheet_name varchar(200) not null,
    sheet_data text not null,
    description varchar(500),
    create_by varchar(50),
    create_time timestamp default current_timestamp,
    update_by varchar(50),
    update_time timestamp default current_timestamp,
    remark varchar(500)
);

-- 创建索引
create index idx_luckysheet_name on example_luckysheet(sheet_name);
create index idx_luckysheet_create_time on example_luckysheet(create_time);