-- 数据初始化脚本
-- 企业级管理系统脚手架

-- 插入默认菜单数据
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
-- 注意：仪表盘(Dashboard)已改为静态路由，不需要在数据库中配置
-- 静态路由包括：仪表盘、个人中心、系统设置，默认每个人都有权限

-- 系统管理目录
('10000000-0000-0000-0000-000000000001', null, '系统管理', 'C', 'system', null, null, 'system', 1, false, false, '0', '0', 'admin', now(), '系统管理目录'),

-- 用户管理菜单
('10000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000001', '用户管理', 'M', 'user', 'system/user/index', 'system:user:list', 'user', 1, false, false, '0', '0', 'admin', now(), '用户管理菜单'),
('10000000-0000-0000-0000-000000000003', '10000000-0000-0000-0000-000000000002', '列表', 'F', null, null, 'system:user:list', null, 1, false, false, '0', '0', 'admin', now(), '用户列表权限'),
('10000000-0000-0000-0000-000000000004', '10000000-0000-0000-0000-000000000002', '详情', 'F', null, null, 'system:user:info', null, 2, false, false, '0', '0', 'admin', now(), '用户详情权限'),
('10000000-0000-0000-0000-000000000005', '10000000-0000-0000-0000-000000000002', '保存', 'F', null, null, 'system:user:save', null, 3, false, false, '0', '0', 'admin', now(), '用户保存权限'),
('10000000-0000-0000-0000-000000000006', '10000000-0000-0000-0000-000000000002', '删除', 'F', null, null, 'system:user:delete', null, 4, false, false, '0', '0', 'admin', now(), '用户删除权限'),
('10000000-0000-0000-0000-000000000007', '10000000-0000-0000-0000-000000000002', '状态', 'F', null, null, 'system:user:status', null, 5, false, false, '0', '0', 'admin', now(), '用户状态权限'),

-- 角色管理菜单
('10000000-0000-0000-0000-000000000008', '10000000-0000-0000-0000-000000000001', '角色管理', 'M', 'role', 'system/role/index', 'system:role:list', 'role', 2, false, false, '0', '0', 'admin', now(), '角色管理菜单'),
('10000000-0000-0000-0000-000000000009', '10000000-0000-0000-0000-000000000008', '列表', 'F', null, null, 'system:role:list', null, 1, false, false, '0', '0', 'admin', now(), '角色列表权限'),
('10000000-0000-0000-0000-000000000010', '10000000-0000-0000-0000-000000000008', '详情', 'F', null, null, 'system:role:info', null, 2, false, false, '0', '0', 'admin', now(), '角色详情权限'),
('10000000-0000-0000-0000-000000000011', '10000000-0000-0000-0000-000000000008', '保存', 'F', null, null, 'system:role:save', null, 3, false, false, '0', '0', 'admin', now(), '角色保存权限'),
('10000000-0000-0000-0000-000000000012', '10000000-0000-0000-0000-000000000008', '删除', 'F', null, null, 'system:role:delete', null, 4, false, false, '0', '0', 'admin', now(), '角色删除权限'),
('10000000-0000-0000-0000-000000000013', '10000000-0000-0000-0000-000000000008', '状态', 'F', null, null, 'system:role:status', null, 5, false, false, '0', '0', 'admin', now(), '角色状态权限'),
('10000000-0000-0000-0000-000000000014', '10000000-0000-0000-0000-000000000008', '菜单', 'F', null, null, 'system:role:menu', null, 6, false, false, '0', '0', 'admin', now(), '角色菜单权限'),
('10000000-0000-0000-0000-000000000015', '10000000-0000-0000-0000-000000000008', '菜单分配', 'F', null, null, 'system:role:menu:assign', null, 7, false, false, '0', '0', 'admin', now(), '角色菜单分配权限'),

-- 菜单管理菜单
('10000000-0000-0000-0000-000000000016', '10000000-0000-0000-0000-000000000001', '菜单管理', 'M', 'menu', 'system/menu/index', 'system:menu:list', 'menu', 3, false, false, '0', '0', 'admin', now(), '菜单管理菜单'),
('10000000-0000-0000-0000-000000000017', '10000000-0000-0000-0000-000000000016', '列表', 'F', null, null, 'system:menu:list', null, 1, false, false, '0', '0', 'admin', now(), '菜单列表权限'),
('10000000-0000-0000-0000-000000000018', '10000000-0000-0000-0000-000000000016', '树', 'F', null, null, 'system:menu:tree', null, 2, false, false, '0', '0', 'admin', now(), '菜单树权限'),
('10000000-0000-0000-0000-000000000019', '10000000-0000-0000-0000-000000000016', '详情', 'F', null, null, 'system:menu:info', null, 3, false, false, '0', '0', 'admin', now(), '菜单详情权限'),
('10000000-0000-0000-0000-000000000020', '10000000-0000-0000-0000-000000000016', '保存', 'F', null, null, 'system:menu:save', null, 4, false, false, '0', '0', 'admin', now(), '菜单保存权限'),
('10000000-0000-0000-0000-000000000021', '10000000-0000-0000-0000-000000000016', '删除', 'F', null, null, 'system:menu:delete', null, 5, false, false, '0', '0', 'admin', now(), '菜单删除权限'),

-- 部门管理菜单
('10000000-0000-0000-0000-000000000022', '10000000-0000-0000-0000-000000000001', '部门管理', 'M', 'dept', 'system/dept/index', 'system:dept:list', 'dept', 4, false, false, '0', '0', 'admin', now(), '部门管理菜单'),
('10000000-0000-0000-0000-000000000023', '10000000-0000-0000-0000-000000000022', '列表', 'F', null, null, 'system:dept:list', null, 1, false, false, '0', '0', 'admin', now(), '部门列表权限'),
('10000000-0000-0000-0000-000000000024', '10000000-0000-0000-0000-000000000022', '详情', 'F', null, null, 'system:dept:info', null, 2, false, false, '0', '0', 'admin', now(), '部门详情权限'),
('10000000-0000-0000-0000-000000000025', '10000000-0000-0000-0000-000000000022', '保存', 'F', null, null, 'system:dept:save', null, 3, false, false, '0', '0', 'admin', now(), '部门保存权限'),
('10000000-0000-0000-0000-000000000026', '10000000-0000-0000-0000-000000000022', '删除', 'F', null, null, 'system:dept:delete', null, 4, false, false, '0', '0', 'admin', now(), '部门删除权限'),
('10000000-0000-0000-0000-000000000027', '10000000-0000-0000-0000-000000000022', '状态', 'F', null, null, 'system:dept:status', null, 5, false, false, '0', '0', 'admin', now(), '部门状态权限'),

-- 岗位管理菜单
('10000000-0000-0000-0000-000000000028', '10000000-0000-0000-0000-000000000001', '岗位管理', 'M', 'post', 'system/post/index', 'system:post:list', 'post', 5, false, false, '0', '0', 'admin', now(), '岗位管理菜单'),
('10000000-0000-0000-0000-000000000029', '10000000-0000-0000-0000-000000000028', '列表', 'F', null, null, 'system:post:list', null, 1, false, false, '0', '0', 'admin', now(), '岗位列表权限'),
('10000000-0000-0000-0000-000000000030', '10000000-0000-0000-0000-000000000028', '详情', 'F', null, null, 'system:post:info', null, 2, false, false, '0', '0', 'admin', now(), '岗位详情权限'),
('10000000-0000-0000-0000-000000000031', '10000000-0000-0000-0000-000000000028', '保存', 'F', null, null, 'system:post:save', null, 3, false, false, '0', '0', 'admin', now(), '岗位保存权限'),
('10000000-0000-0000-0000-000000000032', '10000000-0000-0000-0000-000000000028', '删除', 'F', null, null, 'system:post:delete', null, 4, false, false, '0', '0', 'admin', now(), '岗位删除权限'),
('10000000-0000-0000-0000-000000000033', '10000000-0000-0000-0000-000000000028', '状态', 'F', null, null, 'system:post:status', null, 5, false, false, '0', '0', 'admin', now(), '岗位状态权限'),
('10000000-0000-0000-0000-000000000034', '10000000-0000-0000-0000-000000000028', '用户', 'F', null, null, 'system:post:user', null, 6, false, false, '0', '0', 'admin', now(), '岗位用户权限'),
('10000000-0000-0000-0000-000000000035', '10000000-0000-0000-0000-000000000028', '用户分配', 'F', null, null, 'system:post:user:assign', null, 7, false, false, '0', '0', 'admin', now(), '岗位用户分配权限'),

-- 字典管理菜单
('10000000-0000-0000-0000-000000000036', '10000000-0000-0000-0000-000000000001', '字典管理', 'M', 'dict', 'system/dict/index', 'system:dict:list', 'dict', 6, false, false, '0', '0', 'admin', now(), '字典管理菜单'),
('10000000-0000-0000-0000-000000000037', '10000000-0000-0000-0000-000000000036', '类型列表', 'F', null, null, 'system:dict:type:list', null, 1, false, false, '0', '0', 'admin', now(), '字典类型列表权限'),
('10000000-0000-0000-0000-000000000038', '10000000-0000-0000-0000-000000000036', '类型详情', 'F', null, null, 'system:dict:type:info', null, 2, false, false, '0', '0', 'admin', now(), '字典类型详情权限'),
('10000000-0000-0000-0000-000000000039', '10000000-0000-0000-0000-000000000036', '类型保存', 'F', null, null, 'system:dict:type:save', null, 3, false, false, '0', '0', 'admin', now(), '字典类型保存权限'),
('10000000-0000-0000-0000-000000000040', '10000000-0000-0000-0000-000000000036', '类型删除', 'F', null, null, 'system:dict:type:delete', null, 4, false, false, '0', '0', 'admin', now(), '字典类型删除权限'),
('10000000-0000-0000-0000-000000000041', '10000000-0000-0000-0000-000000000036', '项列表', 'F', null, null, 'system:dict:item:list', null, 5, false, false, '0', '0', 'admin', now(), '字典项列表权限'),
('10000000-0000-0000-0000-000000000042', '10000000-0000-0000-0000-000000000036', '项详情', 'F', null, null, 'system:dict:item:info', null, 6, false, false, '0', '0', 'admin', now(), '字典项详情权限'),
('10000000-0000-0000-0000-000000000043', '10000000-0000-0000-0000-000000000036', '项保存', 'F', null, null, 'system:dict:item:save', null, 7, false, false, '0', '0', 'admin', now(), '字典项保存权限'),
('10000000-0000-0000-0000-000000000044', '10000000-0000-0000-0000-000000000036', '项删除', 'F', null, null, 'system:dict:item:delete', null, 8, false, false, '0', '0', 'admin', now(), '字典项删除权限'),
('10000000-0000-0000-0000-000000000045', '10000000-0000-0000-0000-000000000036', '项批量删除', 'F', null, null, 'system:dict:item:batchDelete', null, 9, false, false, '0', '0', 'admin', now(), '字典项批量删除权限'),
('10000000-0000-0000-0000-000000000046', '10000000-0000-0000-0000-000000000036', '刷新缓存', 'F', null, null, 'system:dict:type:refresh', null, 10, false, false, '0', '0', 'admin', now(), '字典类型刷新缓存权限'),
('10000000-0000-0000-0000-000000000047', '10000000-0000-0000-0000-000000000036', '项刷新缓存', 'F', null, null, 'system:dict:item:refresh', null, 11, false, false, '0', '0', 'admin', now(), '字典项刷新缓存权限'),

-- 日志管理菜单
('10000000-0000-0000-0000-000000000088', null, '日志管理', 'C', 'log', null, null, 'log', 7, false, false, '0', '0', 'admin', now(), '日志管理菜单'),

-- 登录日志子菜单
('10000000-0000-0000-0000-000000000089', '10000000-0000-0000-0000-000000000088', '登录日志', 'M', 'login', 'log/login/index', 'system:log:login:list', 'log', 1, false, false, '0', '0', 'admin', now(), '登录日志菜单'),
('10000000-0000-0000-0000-000000000101', '10000000-0000-0000-0000-000000000089', '列表', 'F', null, null, 'system:log:login:list', null, 1, false, false, '0', '0', 'admin', now(), '登录日志列表权限'),
('10000000-0000-0000-0000-000000000102', '10000000-0000-0000-0000-000000000089', '详情', 'F', null, null, 'system:log:login:info', null, 2, false, false, '0', '0', 'admin', now(), '登录日志详情权限'),
('10000000-0000-0000-0000-000000000103', '10000000-0000-0000-0000-000000000089', '删除', 'F', null, null, 'system:log:login:delete', null, 3, false, false, '0', '0', 'admin', now(), '登录日志删除权限'),
('10000000-0000-0000-0000-000000000104', '10000000-0000-0000-0000-000000000089', '批量删除', 'F', null, null, 'system:log:login:batchDelete', null, 4, false, false, '0', '0', 'admin', now(), '登录日志批量删除权限'),

-- 操作日志子菜单
('10000000-0000-0000-0000-000000000093', '10000000-0000-0000-0000-000000000088', '操作日志', 'M', 'oper', 'log/oper/index', 'system:log:oper:list', 'log', 2, false, false, '0', '0', 'admin', now(), '操作日志菜单'),
('10000000-0000-0000-0000-000000000105', '10000000-0000-0000-0000-000000000093', '列表', 'F', null, null, 'system:log:oper:list', null, 1, false, false, '0', '0', 'admin', now(), '操作日志列表权限'),
('10000000-0000-0000-0000-000000000106', '10000000-0000-0000-0000-000000000093', '详情', 'F', null, null, 'system:log:oper:info', null, 2, false, false, '0', '0', 'admin', now(), '操作日志详情权限'),
('10000000-0000-0000-0000-000000000107', '10000000-0000-0000-0000-000000000093', '删除', 'F', null, null, 'system:log:oper:delete', null, 3, false, false, '0', '0', 'admin', now(), '操作日志删除权限'),
('10000000-0000-0000-0000-000000000108', '10000000-0000-0000-0000-000000000093', '批量删除', 'F', null, null, 'system:log:oper:batchDelete', null, 4, false, false, '0', '0', 'admin', now(), '操作日志批量删除权限'),

-- 异常日志子菜单
('10000000-0000-0000-0000-000000000097', '10000000-0000-0000-0000-000000000088', '异常日志', 'M', 'exception', 'log/error/index', 'system:log:exception:list', 'log', 3, false, false, '0', '0', 'admin', now(), '异常日志菜单'),
('10000000-0000-0000-0000-000000000109', '10000000-0000-0000-0000-000000000097', '列表', 'F', null, null, 'system:log:exception:list', null, 1, false, false, '0', '0', 'admin', now(), '异常日志列表权限'),
('10000000-0000-0000-0000-000000000110', '10000000-0000-0000-0000-000000000097', '详情', 'F', null, null, 'system:log:exception:info', null, 2, false, false, '0', '0', 'admin', now(), '异常日志详情权限'),
('10000000-0000-0000-0000-000000000111', '10000000-0000-0000-0000-000000000097', '删除', 'F', null, null, 'system:log:exception:delete', null, 3, false, false, '0', '0', 'admin', now(), '异常日志删除权限'),
('10000000-0000-0000-0000-000000000112', '10000000-0000-0000-0000-000000000097', '批量删除', 'F', null, null, 'system:log:exception:batchDelete', null, 4, false, false, '0', '0', 'admin', now(), '异常日志批量删除权限'),

-- 监控管理菜单
('10000000-0000-0000-0000-000000000062', null, '监控管理', 'C', 'monitor', null, null, 'monitor', 8, false, false, '0', '0', 'admin', now(), '监控管理菜单'),

-- 服务器监控子菜单
('10000000-0000-0000-0000-000000000063', '10000000-0000-0000-0000-000000000062', '服务器监控', 'M', 'server', 'monitor/server/index', 'system:monitor:list', 'server', 1, false, false, '0', '0', 'admin', now(), '服务器监控菜单'),
('10000000-0000-0000-0000-000000000064', '10000000-0000-0000-0000-000000000063', '信息', 'F', null, null, 'system:monitor:info', null, 1, false, false, '0', '0', 'admin', now(), '服务器信息权限'),
('10000000-0000-0000-0000-000000000065', '10000000-0000-0000-0000-000000000063', '负载', 'F', null, null, 'system:monitor:load', null, 2, false, false, '0', '0', 'admin', now(), '服务器负载权限'),

-- 缓存监控子菜单
('10000000-0000-0000-0000-000000000066', '10000000-0000-0000-0000-000000000062', '缓存监控', 'M', 'cache', 'monitor/cache/index', 'system:cache:list', 'cache', 2, false, false, '0', '0', 'admin', now(), '缓存监控菜单'),
('10000000-0000-0000-0000-000000000067', '10000000-0000-0000-0000-000000000066', '列表', 'F', null, null, 'system:cache:list', null, 1, false, false, '0', '0', 'admin', now(), '缓存列表权限'),
('10000000-0000-0000-0000-000000000068', '10000000-0000-0000-0000-000000000066', '详情', 'F', null, null, 'system:cache:info', null, 2, false, false, '0', '0', 'admin', now(), '缓存详情权限'),
('10000000-0000-0000-0000-000000000069', '10000000-0000-0000-0000-000000000066', '删除', 'F', null, null, 'system:cache:delete', null, 3, false, false, '0', '0', 'admin', now(), '缓存删除权限'),
('10000000-0000-0000-0000-000000000070', '10000000-0000-0000-0000-000000000066', '批量删除', 'F', null, null, 'system:cache:batchDelete', null, 4, false, false, '0', '0', 'admin', now(), '缓存批量删除权限'),
('10000000-0000-0000-0000-000000000071', '10000000-0000-0000-0000-000000000066', '清空', 'F', null, null, 'system:cache:clear', null, 5, false, false, '0', '0', 'admin', now(), '缓存清空权限'),



-- 参数管理菜单
('10000000-0000-0000-0000-000000000072', '10000000-0000-0000-0000-000000000001', '参数管理', 'M', 'param', 'system/param/index', 'system:param:list', 'param', 8, false, false, '0', '0', 'admin', now(), '参数管理菜单'),
('10000000-0000-0000-0000-000000000073', '10000000-0000-0000-0000-000000000072', '列表', 'F', null, null, 'system:param:list', null, 1, false, false, '0', '0', 'admin', now(), '参数列表权限'),
('10000000-0000-0000-0000-000000000074', '10000000-0000-0000-0000-000000000072', '详情', 'F', null, null, 'system:param:info', null, 2, false, false, '0', '0', 'admin', now(), '参数详情权限'),
('10000000-0000-0000-0000-000000000075', '10000000-0000-0000-0000-000000000072', '保存', 'F', null, null, 'system:param:save', null, 3, false, false, '0', '0', 'admin', now(), '参数保存权限'),
('10000000-0000-0000-0000-000000000076', '10000000-0000-0000-0000-000000000072', '更新', 'F', null, null, 'system:param:update', null, 4, false, false, '0', '0', 'admin', now(), '参数更新权限'),
('10000000-0000-0000-0000-000000000077', '10000000-0000-0000-0000-000000000072', '删除', 'F', null, null, 'system:param:delete', null, 5, false, false, '0', '0', 'admin', now(), '参数删除权限'),
('10000000-0000-0000-0000-000000000078', '10000000-0000-0000-0000-000000000072', '批量删除', 'F', null, null, 'system:param:batchDelete', null, 6, false, false, '0', '0', 'admin', now(), '参数批量删除权限'),
('10000000-0000-0000-0000-000000000079', '10000000-0000-0000-0000-000000000072', '状态更新', 'F', null, null, 'system:param:updateStatus', null, 7, false, false, '0', '0', 'admin', now(), '参数状态更新权限'),
('10000000-0000-0000-0000-000000000080', '10000000-0000-0000-0000-000000000072', '值查询', 'F', null, null, 'system:param:getValue', null, 8, false, false, '0', '0', 'admin', now(), '参数值查询权限'),

-- 通知公告菜单
('10000000-0000-0000-0000-000000000081', '10000000-0000-0000-0000-000000000001', '通知公告', 'M', 'notice', 'system/notice/index', 'system:notice:list', 'notice', 9, false, false, '0', '0', 'admin', now(), '通知公告管理菜单'),
('10000000-0000-0000-0000-000000000082', '10000000-0000-0000-0000-000000000081', '列表', 'F', null, null, 'system:notice:list', null, 1, false, false, '0', '0', 'admin', now(), '通知公告列表权限'),
('10000000-0000-0000-0000-000000000083', '10000000-0000-0000-0000-000000000081', '详情', 'F', null, null, 'system:notice:info', null, 2, false, false, '0', '0', 'admin', now(), '通知公告详情权限'),
('10000000-0000-0000-0000-000000000084', '10000000-0000-0000-0000-000000000081', '保存', 'F', null, null, 'system:notice:save', null, 3, false, false, '0', '0', 'admin', now(), '通知公告保存权限'),
('10000000-0000-0000-0000-000000000085', '10000000-0000-0000-0000-000000000081', '更新', 'F', null, null, 'system:notice:update', null, 4, false, false, '0', '0', 'admin', now(), '通知公告更新权限'),
('10000000-0000-0000-0000-000000000086', '10000000-0000-0000-0000-000000000081', '删除', 'F', null, null, 'system:notice:delete', null, 5, false, false, '0', '0', 'admin', now(), '通知公告删除权限'),
('10000000-0000-0000-0000-000000000087', '10000000-0000-0000-0000-000000000081', '批量删除', 'F', null, null, 'system:notice:batchDelete', null, 6, false, false, '0', '0', 'admin', now(), '通知公告批量删除权限'),
('10000000-0000-0000-0000-000000000113', '10000000-0000-0000-0000-000000000081', '状态更新', 'F', null, null, 'system:notice:updateStatus', null, 7, false, false, '0', '0', 'admin', now(), '通知公告状态更新权限'),
('10000000-0000-0000-0000-000000000114', '10000000-0000-0000-0000-000000000081', '发布', 'F', null, null, 'system:notice:publish', null, 8, false, false, '0', '0', 'admin', now(), '通知公告发布权限'),

-- ============================================
-- 定时任务管理模块
-- ============================================

-- 定时任务菜单（系统管理下的菜单）
('10000000-0000-0000-0000-000000000115', '10000000-0000-0000-0000-000000000001', '定时任务', 'M', 'job', 'system/job/index', 'system:job:list', 'timer', 10, false, false, '0', '0', 'admin', now(), '定时任务管理菜单'),

-- 定时任务按钮权限
('10000000-0000-0000-0000-000000000116', '10000000-0000-0000-0000-000000000115', '查询', 'F', null, null, 'system:job:query', null, 1, false, false, '0', '0', 'admin', now(), '任务查询权限'),
('10000000-0000-0000-0000-000000000117', '10000000-0000-0000-0000-000000000115', '新增', 'F', null, null, 'system:job:add', null, 2, false, false, '0', '0', 'admin', now(), '任务新增权限'),
('10000000-0000-0000-0000-000000000118', '10000000-0000-0000-0000-000000000115', '修改', 'F', null, null, 'system:job:edit', null, 3, false, false, '0', '0', 'admin', now(), '任务修改权限'),
('10000000-0000-0000-0000-000000000119', '10000000-0000-0000-0000-000000000115', '删除', 'F', null, null, 'system:job:remove', null, 4, false, false, '0', '0', 'admin', now(), '任务删除权限'),
('10000000-0000-0000-0000-000000000120', '10000000-0000-0000-0000-000000000115', '执行', 'F', null, null, 'system:job:run', null, 5, false, false, '0', '0', 'admin', now(), '任务执行权限'),
('10000000-0000-0000-0000-000000000121', '10000000-0000-0000-0000-000000000115', '日志查看', 'F', null, null, 'system:job:log:query', null, 6, false, false, '0', '0', 'admin', now(), '任务日志查看权限');

-- 插入默认角色数据
INSERT INTO sys_role (id, role_name, role_key, data_scope, status, create_by, create_time, remark)
VALUES
('20000000-0000-0000-0000-000000000001', '超级管理员', 'admin', '1', '0', 'admin', now(), '超级管理员角色'),
('20000000-0000-0000-0000-000000000002', '普通管理员', 'common', '1', '0', 'admin', now(), '普通管理员角色'),
('20000000-0000-0000-0000-000000000003', '测试角色(停用)', 'test', '1', '1', 'admin', now(), '测试停用状态显示');

-- 插入管理员用户数据
-- admin 用户密码：admin123
-- test 用户密码：test123
INSERT INTO sys_user (id, dept_id, user_name, nick_name, user_type, email, phonenumber, sex, avatar, password, status, del_flag, create_by, create_time, remark)
VALUES
('30000000-0000-0000-0000-000000000001', '60000000-0000-0000-0000-000000000001', 'admin', '超级管理员', '00', 'admin@cmdadmin.com', '13800138000', '0', 'https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif?imageView2/1/w/80/h/80', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', now(), '超级管理员用户'),
('30000000-0000-0000-0000-000000000002', '60000000-0000-0000-0000-000000000002', 'test', '测试用户', '00', 'test@cmdadmin.com', '13800138001', '0', 'https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif?imageView2/1/w/80/h/80', '$2a$10$uYPHLMVLJckBf2iE3Ktl1uENEa0dpF4Lqsl4fLfhBg8JWX8o/ZtL.', '0', '0', 'admin', now(), '测试用户'),
('30000000-0000-0000-0000-000000000003', '60000000-0000-0000-0000-000000000002', 'zhangsan', '张三', '00', 'zhangsan@cmdadmin.com', '13800138002', '0', 'https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif?imageView2/1/w/80/h/80', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', now(), '研发中心开发工程师'),
('30000000-0000-0000-0000-000000000004', '60000000-0000-0000-0000-000000000002', 'lisi', '李四', '00', 'lisi@cmdadmin.com', '13800138003', '0', 'https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif?imageView2/1/w/80/h/80', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '1', '0', 'admin', now(), '研发中心测试工程师（已停用）'),
('30000000-0000-0000-0000-000000000005', '60000000-0000-0000-0000-000000000005', 'wangwu', '王五', '00', 'wangwu@cmdadmin.com', '13800138004', '0', 'https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif?imageView2/1/w/80/h/80', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', now(), '产品部产品经理'),
('30000000-0000-0000-0000-000000000006', '60000000-0000-0000-0000-000000000006', 'zhaoliu', '赵六', '00', 'zhaoliu@cmdadmin.com', '13800138005', '0', 'https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif?imageView2/1/w/80/h/80', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', now(), '运营部运营专员'),
('30000000-0000-0000-0000-000000000007', '60000000-0000-0000-0000-000000000007', 'qianqi', '钱七', '00', 'qianqi@cmdadmin.com', '13800138006', '1', 'https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif?imageView2/1/w/80/h/80', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', now(), '人事部人事专员（女）'),
('30000000-0000-0000-0000-000000000008', '60000000-0000-0000-0000-000000000008', 'sunba', '孙八', '00', 'sunba@cmdadmin.com', '13800138007', '0', 'https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif?imageView2/1/w/80/h/80', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', now(), '财务部财务专员'),
('30000000-0000-0000-0000-000000000009', '60000000-0000-0000-0000-000000000002', 'zhoujiu', '周九', '00', 'zhoujiu@cmdadmin.com', '13800138008', '0', 'https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif?imageView2/1/w/80/h/80', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', now(), '研发中心架构师'),
('30000000-0000-0000-0000-000000000010', '60000000-0000-0000-0000-000000000002', 'wushi', '吴十', '00', 'wushi@cmdadmin.com', '13800138009', '1', 'https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif?imageView2/1/w/80/h/80', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '1', '0', 'admin', now(), '研发中心UI设计师（女，已停用）'),
('30000000-0000-0000-0000-000000000011', '60000000-0000-0000-0000-000000000005', 'chenyi', '陈一', '00', 'chenyi@cmdadmin.com', '13800138010', '0', 'https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif?imageView2/1/w/80/h/80', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', now(), '产品部高级产品经理'),
('30000000-0000-0000-0000-000000000012', '60000000-0000-0000-0000-000000000006', 'liuer', '刘二', '00', 'liuer@cmdadmin.com', '13800138011', '0', 'https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif?imageView2/1/w/80/h/80', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', now(), '运营部运营经理');

-- 插入用户岗位关联数据
INSERT INTO sys_user_post (user_id, post_id)
VALUES 
('30000000-0000-0000-0000-000000000003', '50000000-0000-0000-0000-000000000002'),
('30000000-0000-0000-0000-000000000004', '50000000-0000-0000-0000-000000000003'),
('30000000-0000-0000-0000-000000000005', '50000000-0000-0000-0000-000000000004'),
('30000000-0000-0000-0000-000000000009', '50000000-0000-0000-0000-000000000002'),
('30000000-0000-0000-0000-000000000011', '50000000-0000-0000-0000-000000000004');

-- 插入用户角色关联数据
INSERT INTO sys_user_role (user_id, role_id)
VALUES 
('30000000-0000-0000-0000-000000000003', '20000000-0000-0000-0000-000000000002'),
('30000000-0000-0000-0000-000000000004', '20000000-0000-0000-0000-000000000002'),
('30000000-0000-0000-0000-000000000005', '20000000-0000-0000-0000-000000000002'),
('30000000-0000-0000-0000-000000000006', '20000000-0000-0000-0000-000000000002'),
('30000000-0000-0000-0000-000000000007', '20000000-0000-0000-0000-000000000002'),
('30000000-0000-0000-0000-000000000008', '20000000-0000-0000-0000-000000000002'),
('30000000-0000-0000-0000-000000000009', '20000000-0000-0000-0000-000000000002'),
('30000000-0000-0000-0000-000000000010', '20000000-0000-0000-0000-000000000002'),
('30000000-0000-0000-0000-000000000011', '20000000-0000-0000-0000-000000000002'),
('30000000-0000-0000-0000-000000000012', '20000000-0000-0000-0000-000000000002');

-- 插入部门数据
INSERT INTO sys_dept (id, parent_id, dept_name, order_num, leader, phone, email, status, del_flag, create_by, create_time, remark)
VALUES 
('60000000-0000-0000-0000-000000000001', null, '总公司', 1, '张三', '13800138000', 'zhangsan@cmdadmin.com', '0', '0', 'admin', now(), '总公司'),
('60000000-0000-0000-0000-000000000002', '60000000-0000-0000-0000-000000000001', '研发中心', 1, '李四', '13800138001', 'lisi@cmdadmin.com', '0', '0', 'admin', now(), '研发中心'),
('60000000-0000-0000-0000-000000000003', '60000000-0000-0000-0000-000000000002', '开发部', 1, '王五', '13800138002', 'wangwu@cmdadmin.com', '0', '0', 'admin', now(), '开发部'),
('60000000-0000-0000-0000-000000000004', '60000000-0000-0000-0000-000000000002', '测试部', 2, '赵六', '13800138003', 'zhaoliu@cmdadmin.com', '0', '0', 'admin', now(), '测试部'),
('60000000-0000-0000-0000-000000000005', '60000000-0000-0000-0000-000000000001', '产品部', 2, '钱七', '13800138004', 'qianqi@cmdadmin.com', '0', '0', 'admin', now(), '产品部'),
('60000000-0000-0000-0000-000000000006', '60000000-0000-0000-0000-000000000001', '运营部', 3, '孙八', '13800138005', 'sunba@cmdadmin.com', '0', '0', 'admin', now(), '运营部'),
('60000000-0000-0000-0000-000000000007', '60000000-0000-0000-0000-000000000001', '人事部', 4, '周九', '13800138006', 'zhoujiu@cmdadmin.com', '0', '0', 'admin', now(), '人事部'),
('60000000-0000-0000-0000-000000000008', '60000000-0000-0000-0000-000000000001', '财务部', 5, '吴十', '13800138007', 'wushi@cmdadmin.com', '0', '0', 'admin', now(), '财务部');

-- 插入用户角色关联数据
INSERT INTO sys_user_role (user_id, role_id)
VALUES 
('30000000-0000-0000-0000-000000000001', '20000000-0000-0000-0000-000000000001'),
('30000000-0000-0000-0000-000000000002', '20000000-0000-0000-0000-000000000002');

-- 插入默认岗位数据
INSERT INTO sys_post (id, post_name, post_code, post_sort, status, del_flag, create_by, create_time, remark)
VALUES 
('50000000-0000-0000-0000-000000000001', '系统管理员', 'ADMIN', 1, '0', '0', 'admin', now(), '系统管理员岗位'),
('50000000-0000-0000-0000-000000000002', '开发工程师', 'DEV', 2, '0', '0', 'admin', now(), '开发工程师岗位'),
('50000000-0000-0000-0000-000000000003', '测试工程师', 'TEST', 3, '0', '0', 'admin', now(), '测试工程师岗位'),
('50000000-0000-0000-0000-000000000004', '产品经理', 'PM', 4, '0', '0', 'admin', now(), '产品经理岗位');

-- 插入用户岗位关联数据
INSERT INTO sys_user_post (user_id, post_id)
VALUES 
('30000000-0000-0000-0000-000000000001', '50000000-0000-0000-0000-000000000001'),
('30000000-0000-0000-0000-000000000002', '50000000-0000-0000-0000-000000000002');

-- 插入字典类型数据
INSERT INTO sys_dict_type (id, dict_name, dict_type, status, sort_order, create_by, create_time, remark)
VALUES 
('40000000-0000-0000-0000-000000000001', '性别', 'sys_user_sex', '0', 1, 'admin', now(), '用户性别字典'),
('40000000-0000-0000-0000-000000000002', '用户状态', 'sys_user_status', '0', 2, 'admin', now(), '用户状态字典'),
('40000000-0000-0000-0000-000000000003', '部门状态', 'sys_dept_status', '0', 3, 'admin', now(), '部门状态字典'),
('40000000-0000-0000-0000-000000000004', '菜单类型', 'sys_menu_type', '0', 4, 'admin', now(), '菜单类型字典'),
('40000000-0000-0000-0000-000000000005', '菜单可见性', 'sys_menu_visible', '0', 5, 'admin', now(), '菜单可见性字典');

-- 插入字典项数据
-- 性别字典项
INSERT INTO sys_dict_item (id, dict_type_id, dict_label, dict_value, status, sort_order, is_default, create_by, create_time, remark)
VALUES 
('41000000-0000-0000-0000-000000000001', '40000000-0000-0000-0000-000000000001', '男', '0', '0', 1, 'Y', 'admin', now(), '男性'),
('41000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '女', '1', '0', 2, 'N', 'admin', now(), '女性'),
('41000000-0000-0000-0000-000000000003', '40000000-0000-0000-0000-000000000001', '未知', '2', '0', 3, 'N', 'admin', now(), '未知性别');

-- 用户状态字典项
INSERT INTO sys_dict_item (id, dict_type_id, dict_label, dict_value, status, sort_order, is_default, create_by, create_time, remark)
VALUES 
('41000000-0000-0000-0000-000000000004', '40000000-0000-0000-0000-000000000002', '正常', '0', '0', 1, 'Y', 'admin', now(), '用户状态正常'),
('41000000-0000-0000-0000-000000000005', '40000000-0000-0000-0000-000000000002', '停用', '1', '0', 2, 'N', 'admin', now(), '用户状态停用');

-- 部门状态字典项
INSERT INTO sys_dict_item (id, dict_type_id, dict_label, dict_value, status, sort_order, is_default, create_by, create_time, remark)
VALUES 
('41000000-0000-0000-0000-000000000006', '40000000-0000-0000-0000-000000000003', '正常', '0', '0', 1, 'Y', 'admin', now(), '部门状态正常'),
('41000000-0000-0000-0000-000000000007', '40000000-0000-0000-0000-000000000003', '停用', '1', '0', 2, 'N', 'admin', now(), '部门状态停用');

-- 菜单类型字典项
INSERT INTO sys_dict_item (id, dict_type_id, dict_label, dict_value, status, sort_order, is_default, create_by, create_time, remark)
VALUES 
('41000000-0000-0000-0000-000000000008', '40000000-0000-0000-0000-000000000004', '目录', 'C', '0', 1, 'Y', 'admin', now(), '菜单类型为目录'),
('41000000-0000-0000-0000-000000000009', '40000000-0000-0000-0000-000000000004', '菜单', 'M', '0', 2, 'N', 'admin', now(), '菜单类型为菜单'),
('41000000-0000-0000-0000-000000000010', '40000000-0000-0000-0000-000000000004', '按钮', 'F', '0', 3, 'N', 'admin', now(), '菜单类型为按钮');

-- 菜单可见性字典项
INSERT INTO sys_dict_item (id, dict_type_id, dict_label, dict_value, status, sort_order, is_default, create_by, create_time, remark)
VALUES 
('41000000-0000-0000-0000-000000000011', '40000000-0000-0000-0000-000000000005', '可见', '0', '0', 1, 'Y', 'admin', now(), '菜单可见'),
('41000000-0000-0000-0000-000000000012', '40000000-0000-0000-0000-000000000005', '隐藏', '1', '0', 2, 'N', 'admin', now(), '菜单隐藏');

-- ============================================
-- 定时任务示例数据
-- ============================================

-- 插入定时任务示例数据
INSERT INTO sys_job (id, job_name, job_group, invoke_target, cron_expression, misfire_policy, concurrent, status, remark, create_by, create_time)
VALUES 
-- 系统监控类任务（最少1小时执行一次）
('70000000-0000-0000-0000-000000000001', '服务器负载监控', 'monitor', 'serverLoadMonitorJob', '0 0 * * * ?', '3', '1', '0', '每小时执行一次服务器负载监控，记录CPU、内存、磁盘使用情况', 'admin', now()),
('70000000-0000-0000-0000-000000000002', '数据库连接池监控', 'monitor', 'dbPoolMonitorJob', '0 0 * * * ?', '3', '1', '0', '每小时检查数据库连接池状态', 'admin', now()),

-- 系统维护类任务
('70000000-0000-0000-0000-000000000003', '清理过期日志', 'maintenance', 'cleanExpiredLogJob', '0 0 3 * * ?', '3', '1', '0', '每天凌晨3点清理30天前的系统日志', 'admin', now()),
('70000000-0000-0000-0000-000000000004', '数据库备份', 'maintenance', 'databaseBackupJob', '0 0 2 * * ?', '2', '1', '1', '每天凌晨2点执行数据库备份（已暂停）', 'admin', now()),
('70000000-0000-0000-0000-000000000005', '清理临时文件', 'maintenance', 'cleanTempFileJob', '0 0 4 * * ?', '3', '1', '0', '每天凌晨4点清理系统临时文件', 'admin', now()),

-- 业务处理类任务（最少1小时执行一次）
('70000000-0000-0000-0000-000000000006', '数据同步', 'business', 'dataSyncJob', '0 0 * * * ?', '1', '0', '0', '每小时同步一次业务数据，允许并发执行', 'admin', now()),
('70000000-0000-0000-0000-000000000007', '订单超时处理', 'business', 'orderTimeoutJob', '0 0 * * * ?', '1', '1', '0', '每小时检查并处理超时订单', 'admin', now()),
('70000000-0000-0000-0000-000000000008', '统计报表生成', 'business', 'reportGenerateJob', '0 30 1 * * ?', '2', '1', '0', '每天凌晨1点30分生成昨日统计报表', 'admin', now());

-- ============================================
-- 示例管理模块（已按功能分类）
-- ============================================

-- 示例管理一级菜单（目录类型）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000200', null, '示例管理', 'C', 'example', null, null, 'Collection', 9, false, false, '0', '0', 'admin', now(), '示例管理目录（包含各类功能示例）');

-- ============================================
-- 列表示例分类
-- ============================================
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES
('10000000-0000-0000-0000-000000000300', '10000000-0000-0000-0000-000000000200', '列表示例', 'C', 'list-examples', null, null, 'Grid', 1, false, false, '0', '0', 'admin', now(), '表格和列表相关示例');

-- 复杂表格（菜单类型）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES
('10000000-0000-0000-0000-000000000219', '10000000-0000-0000-0000-000000000300', '复杂表格', 'M', 'complex-table', 'example/table/index', 'example:table:list', 'Grid', 1, false, false, '0', '0', 'admin', now(), '复杂表格示例（多级表头、行内编辑、树形表格）');

-- 复杂表格按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000220', '10000000-0000-0000-0000-000000000219', '表格查询', 'F', null, null, 'example:table:query', null, 1, false, false, '0', '0', 'admin', now(), '表格查询权限'),
('10000000-0000-0000-0000-000000000221', '10000000-0000-0000-0000-000000000219', '表格编辑', 'F', null, null, 'example:table:edit', null, 2, false, false, '0', '0', 'admin', now(), '表格编辑权限'),
('10000000-0000-0000-0000-000000000222', '10000000-0000-0000-0000-000000000219', '表格导出', 'F', null, null, 'example:table:export', null, 3, false, false, '0', '0', 'admin', now(), '表格导出权限');

-- Excel导入导出（菜单类型）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES
('10000000-0000-0000-0000-000000000223', '10000000-0000-0000-0000-000000000300', 'Excel导入导出', 'M', 'excel-import-export', 'example/excel/index', 'example:excel:list', 'Document', 2, false, false, '0', '0', 'admin', now(), 'Excel文件导入导出示例');

-- Excel导入导出按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000224', '10000000-0000-0000-0000-000000000223', 'Excel导入', 'F', null, null, 'example:excel:import', null, 1, false, false, '0', '0', 'admin', now(), 'Excel导入权限'),
('10000000-0000-0000-0000-000000000225', '10000000-0000-0000-0000-000000000223', 'Excel导出', 'F', null, null, 'example:excel:export', null, 2, false, false, '0', '0', 'admin', now(), 'Excel导出权限');

-- 拖拽排序看板（菜单类型）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES
('10000000-0000-0000-0000-000000000228', '10000000-0000-0000-0000-000000000300', '拖拽排序看板', 'M', 'drag-kanban', 'example/kanban/index', 'example:kanban:list', 'Grid', 3, false, false, '0', '0', 'admin', now(), '拖拽排序看板示例（类似Trello）');

-- 拖拽排序看板按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000229', '10000000-0000-0000-0000-000000000228', '任务管理', 'F', null, null, 'example:kanban:manage', null, 1, false, false, '0', '0', 'admin', now(), '看板任务管理权限');

-- ============================================
-- 图表示例分类
-- ============================================
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000301', '10000000-0000-0000-0000-000000000200', '图表示例', 'C', 'chart-examples', null, null, 'TrendCharts', 2, false, false, '0', '0', 'admin', now(), '数据可视化图表相关示例');

-- ECharts图表（菜单类型）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000216', '10000000-0000-0000-0000-000000000301', 'ECharts图表', 'M', 'echarts', 'example/charts/index', 'example:charts:list', 'TrendCharts', 1, false, false, '0', '0', 'admin', now(), 'ECharts数据可视化图表示例');

-- ECharts图表按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000217', '10000000-0000-0000-0000-000000000216', '图表查看', 'F', null, null, 'example:charts:view', null, 1, false, false, '0', '0', 'admin', now(), '图表查看权限'),
('10000000-0000-0000-0000-000000000218', '10000000-0000-0000-0000-000000000216', '图表导出', 'F', null, null, 'example:charts:export', null, 2, false, false, '0', '0', 'admin', now(), '图表导出权限');

-- 数据可视化大屏（菜单类型）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000239', '10000000-0000-0000-0000-000000000301', '数据可视化大屏', 'M', 'dashboard', 'example/dashboard/index', 'example:dashboard:list', 'Monitor', 2, false, false, '0', '0', 'admin', now(), '数据可视化大屏展示');

-- 数据可视化大屏按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000240', '10000000-0000-0000-0000-000000000239', '大屏查看', 'F', null, null, 'example:dashboard:view', null, 1, false, false, '0', '0', 'admin', now(), '大屏查看权限');

-- 实时数据图表（菜单类型）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000241', '10000000-0000-0000-0000-000000000301', '实时数据图表', 'M', 'realtime', 'example/realtime/index', 'example:realtime:list', 'VideoPlay', 3, false, false, '0', '0', 'admin', now(), 'WebSocket实时数据图表');

-- 实时数据图表按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000242', '10000000-0000-0000-0000-000000000241', '数据查看', 'F', null, null, 'example:realtime:view', null, 1, false, false, '0', '0', 'admin', now(), '实时数据查看权限');

-- ============================================
-- 表单示例分类
-- ============================================
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000302', '10000000-0000-0000-0000-000000000200', '表单示例', 'C', 'form-examples', null, null, 'Document', 3, false, false, '0', '0', 'admin', now(), '表单相关示例');

-- 动态表单示例（菜单类型）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000201', '10000000-0000-0000-0000-000000000302', '动态表单示例', 'M', 'dynamic-form', 'example/form/index', 'example:form:list', 'Document', 1, false, false, '0', '0', 'admin', now(), 'form-create 动态表单渲染示例');

-- 动态表单示例按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000203', '10000000-0000-0000-0000-000000000201', '表单查询', 'F', null, null, 'example:form:query', null, 1, false, false, '0', '0', 'admin', now(), '表单列表查询权限'),
('10000000-0000-0000-0000-000000000204', '10000000-0000-0000-0000-000000000201', '表单新增', 'F', null, null, 'example:form:add', null, 2, false, false, '0', '0', 'admin', now(), '表单新增权限'),
('10000000-0000-0000-0000-000000000205', '10000000-0000-0000-0000-000000000201', '表单修改', 'F', null, null, 'example:form:edit', null, 3, false, false, '0', '0', 'admin', now(), '表单修改权限'),
('10000000-0000-0000-0000-000000000206', '10000000-0000-0000-0000-000000000201', '表单删除', 'F', null, null, 'example:form:delete', null, 4, false, false, '0', '0', 'admin', now(), '表单删除权限');

-- 表单设计器（菜单类型）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES
('10000000-0000-0000-0000-000000000202', '10000000-0000-0000-0000-000000000302', '表单设计器', 'M', 'form-designer', 'example/designer/index', 'example:designer:list', 'EditPen', 2, false, false, '0', '0', 'admin', now(), 'form-create 可视化表单设计器');

-- 表单设计器按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000207', '10000000-0000-0000-0000-000000000202', '设计器使用', 'F', null, null, 'example:designer:use', null, 1, false, false, '0', '0', 'admin', now(), '表单设计器使用权限'),
('10000000-0000-0000-0000-000000000208', '10000000-0000-0000-0000-000000000202', '表单保存', 'F', null, null, 'example:designer:save', null, 2, false, false, '0', '0', 'admin', now(), '表单设计保存权限');

-- 分步表单（菜单类型）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES
('10000000-0000-0000-0000-000000000226', '10000000-0000-0000-0000-000000000302', '分步表单', 'M', 'step-wizard', 'example/wizard/index', 'example:wizard:list', 'List', 3, false, false, '0', '0', 'admin', now(), '分步表单Wizard示例');

-- 分步表单按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000227', '10000000-0000-0000-0000-000000000226', '表单提交', 'F', null, null, 'example:wizard:submit', null, 1, false, false, '0', '0', 'admin', now(), '分步表单提交权限');

-- ============================================
-- 文件处理分类
-- ============================================
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES
('10000000-0000-0000-0000-000000000303', '10000000-0000-0000-0000-000000000200', '文件处理', 'C', 'file-examples', null, null, 'Folder', 4, false, false, '0', '0', 'admin', now(), '文件上传、预览、处理相关示例');

-- 文件上传下载（菜单类型）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES
('10000000-0000-0000-0000-000000000212', '10000000-0000-0000-0000-000000000303', '文件上传下载', 'M', 'file-upload', 'example/upload/index', 'example:upload:list', 'Upload', 1, false, false, '0', '0', 'admin', now(), '文件上传下载示例（拖拽上传、分片上传、文件管理）');

-- 文件上传下载按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000213', '10000000-0000-0000-0000-000000000212', '文件上传', 'F', null, null, 'example:upload:upload', null, 1, false, false, '0', '0', 'admin', now(), '文件上传权限'),
('10000000-0000-0000-0000-000000000214', '10000000-0000-0000-0000-000000000212', '文件下载', 'F', null, null, 'example:upload:download', null, 2, false, false, '0', '0', 'admin', now(), '文件下载权限'),
('10000000-0000-0000-0000-000000000215', '10000000-0000-0000-0000-000000000212', '文件删除', 'F', null, null, 'example:upload:delete', null, 3, false, false, '0', '0', 'admin', now(), '文件删除权限');

-- 文件在线预览（菜单类型）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES
('10000000-0000-0000-0000-000000000236', '10000000-0000-0000-0000-000000000303', '文件在线预览', 'M', 'file-preview', 'example/preview/index', 'example:preview:list', 'View', 2, false, false, '0', '0', 'admin', now(), 'PDF/图片/Office文件在线预览');

-- 文件在线预览按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000237', '10000000-0000-0000-0000-000000000236', '文件预览', 'F', null, null, 'example:preview:view', null, 1, false, false, '0', '0', 'admin', now(), '文件预览权限'),
('10000000-0000-0000-0000-000000000238', '10000000-0000-0000-0000-000000000236', '文件下载', 'F', null, null, 'example:preview:download', null, 2, false, false, '0', '0', 'admin', now(), '文件下载权限');

-- 图片裁剪与预览（菜单类型）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES
('10000000-0000-0000-0000-000000000243', '10000000-0000-0000-0000-000000000303', '图片裁剪与预览', 'M', 'image-crop', 'example/image-cropper/index', 'example:image:cropper:list', 'Crop', 3, false, false, '0', '0', 'admin', now(), '图片裁剪、压缩、预览和上传');

-- 图片裁剪与预览按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000244', '10000000-0000-0000-0000-000000000243', '图片裁剪', 'F', null, null, 'example:image:cropper:use', null, 1, false, false, '0', '0', 'admin', now(), '图片裁剪权限');

-- ============================================
-- 编辑器示例分类
-- ============================================
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000304', '10000000-0000-0000-0000-000000000200', '编辑器示例', 'C', 'editor-examples', null, null, 'Edit', 5, false, false, '0', '0', 'admin', now(), '富文本和代码编辑器示例');

-- 富文本编辑器（菜单类型）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000209', '10000000-0000-0000-0000-000000000304', '富文本编辑器', 'M', 'rich-editor', 'example/editor/index', 'example:editor:list', 'Edit', 1, false, false, '0', '0', 'admin', now(), 'WangEditor 富文本编辑器示例');

-- 富文本编辑器按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000210', '10000000-0000-0000-0000-000000000209', '编辑器使用', 'F', null, null, 'example:editor:use', null, 1, false, false, '0', '0', 'admin', now(), '富文本编辑器使用权限'),
('10000000-0000-0000-0000-000000000211', '10000000-0000-0000-0000-000000000209', '内容保存', 'F', null, null, 'example:editor:save', null, 2, false, false, '0', '0', 'admin', now(), '富文本内容保存权限');

-- 代码编辑器（菜单类型）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES
('10000000-0000-0000-0000-000000000245', '10000000-0000-0000-0000-000000000304', '代码编辑器', 'M', 'code-editor', 'example/monaco/index', 'example:monaco:list', 'Code', 2, false, false, '0', '0', 'admin', now(), 'Monaco Editor 代码编辑器');

-- 代码编辑器按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000246', '10000000-0000-0000-0000-000000000245', '代码编辑', 'F', null, null, 'example:monaco:edit', null, 1, false, false, '0', '0', 'admin', now(), '代码编辑权限');

-- ============================================
-- 地图与定位分类
-- ============================================
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES
('10000000-0000-0000-0000-000000000305', '10000000-0000-0000-0000-000000000200', '地图与定位', 'C', 'map-examples', null, null, 'MapLocation', 6, false, false, '0', '0', 'admin', now(), '地图集成和位置服务示例');

-- 高德地图（菜单类型）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES
('10000000-0000-0000-0000-000000000233', '10000000-0000-0000-0000-000000000305', '高德地图', 'M', 'amap-map', 'example/map/index', 'example:map:list', 'MapLocation', 1, false, false, '0', '0', 'admin', now(), '高德地图集成示例');

-- 高德地图按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000234', '10000000-0000-0000-0000-000000000233', '地图查看', 'F', null, null, 'example:map:view', null, 1, false, false, '0', '0', 'admin', now(), '地图查看权限'),
('10000000-0000-0000-0000-000000000235', '10000000-0000-0000-0000-000000000233', '路径规划', 'F', null, null, 'example:map:route', null, 2, false, false, '0', '0', 'admin', now(), '路径规划权限');

-- ============================================
-- 工具示例分类
-- ============================================
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES
('10000000-0000-0000-0000-000000000307', '10000000-0000-0000-0000-000000000200', '工具示例', 'C', 'tool-examples', null, null, 'Tools', 8, false, false, '0', '0', 'admin', now(), '常用工具和功能示例');

-- 打印功能（菜单类型）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES
('10000000-0000-0000-0000-000000000230', '10000000-0000-0000-0000-000000000307', '打印功能', 'M', 'print-page', 'example/print/index', 'example:print:list', 'Printer', 1, false, false, '0', '0', 'admin', now(), '页面打印和PDF导出示例');

-- 打印功能按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES 
('10000000-0000-0000-0000-000000000231', '10000000-0000-0000-0000-000000000230', '页面打印', 'F', null, null, 'example:print:print', null, 1, false, false, '0', '0', 'admin', now(), '页面打印权限'),
('10000000-0000-0000-0000-000000000232', '10000000-0000-0000-0000-000000000230', 'PDF导出', 'F', null, null, 'example:print:pdf', null, 2, false, false, '0', '0', 'admin', now(), 'PDF导出权限');

-- ============================================
-- 权限示例分类
-- ============================================
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES
('10000000-0000-0000-0000-000000000308', '10000000-0000-0000-0000-000000000200', '权限示例', 'C', 'permission-examples', null, null, 'Lock', 9, false, false, '0', '0', 'admin', now(), '角色权限控制示例');

-- 角色权限示例（菜单类型）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES
('10000000-0000-0000-0000-000000000249', '10000000-0000-0000-0000-000000000308', '角色权限控制', 'M', 'role-permission', 'example/role/index', 'example:role:list', 'UserFilled', 1, false, false, '0', '0', 'admin', now(), '演示 hasRole 和 hasAuthority 的使用');

-- 角色权限示例按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES
('10000000-0000-0000-0000-000000000250', '10000000-0000-0000-0000-000000000249', '查看权限', 'F', null, null, 'example:role:list', null, 1, false, false, '0', '0', 'admin', now(), '查看权限信息'),
('10000000-0000-0000-0000-000000000251', '10000000-0000-0000-0000-000000000249', '特殊权限', 'F', null, null, 'example:role:permission', null, 2, false, false, '0', '0', 'admin', now(), '特殊权限字符串'),
('10000000-0000-0000-0000-000000000252', '10000000-0000-0000-0000-000000000249', '组合权限', 'F', null, null, 'example:role:combined', null, 3, false, false, '0', '0', 'admin', now(), '组合权限验证');

-- 数据权限示例 - DemoOrder（菜单类型）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES
('10000000-0000-0000-0000-000000000267', '10000000-0000-0000-0000-000000000308', '订单数据权限', 'M', 'demo-order', 'example/demo-order/index', 'example:demo-order:list', 'Document', 3, false, false, '0', '0', 'admin', now(), '使用真实数据演示数据权限控制');

-- 订单数据权限示例按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES
('10000000-0000-0000-0000-000000000268', '10000000-0000-0000-0000-000000000267', '查看列表', 'F', null, null, 'example:demo-order:list', null, 1, false, false, '0', '0', 'admin', now(), '查看订单列表'),
('10000000-0000-0000-0000-000000000269', '10000000-0000-0000-0000-000000000267', '全部数据', 'F', null, null, 'example:demo-order:all', null, 2, false, false, '0', '0', 'admin', now(), '查看全部订单'),
('10000000-0000-0000-0000-000000000270', '10000000-0000-0000-0000-000000000267', '测试权限', 'F', null, null, 'example:demo-order:test', null, 3, false, false, '0', '0', 'admin', now(), '测试不同数据权限');

-- ============================================
-- 虚拟滚动表格（移到列表示例分类下）
-- ============================================

-- 虚拟滚动表格（菜单类型）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES
('10000000-0000-0000-0000-000000000253', '10000000-0000-0000-0000-000000000300', '虚拟滚动表格', 'M', 'virtual-scroll', 'example/virtual-scroll/index', 'example:virtualscroll:list', 'DataLine', 2, false, false, '0', '0', 'admin', now(), '演示大数据量表格的虚拟滚动');

-- 虚拟滚动表格按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES
('10000000-0000-0000-0000-000000000254', '10000000-0000-0000-0000-000000000253', '查看数据', 'F', null, null, 'example:virtualscroll:list', null, 1, false, false, '0', '0', 'admin', now(), '查看虚拟滚动表格数据');

-- ============================================
-- 在线 Excel 编辑器（Luckysheet）
-- ============================================

-- 在线 Excel 编辑器菜单
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES
('10000000-0000-0000-0000-000000000255', '10000000-0000-0000-0000-000000000300', '在线Excel编辑器', 'M', 'luckysheet', 'example/luckysheet/index', 'example:luckysheet:edit', 'Grid', 3, false, false, '0', '0', 'admin', now(), '基于 Luckysheet 的在线 Excel 编辑器');

-- 在线 Excel 编辑器按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, is_frame, is_cache, visible, status, create_by, create_time, remark)
VALUES
('10000000-0000-0000-0000-000000000256', '10000000-0000-0000-0000-000000000255', '编辑表格', 'F', null, null, 'example:luckysheet:edit', null, 1, false, false, '0', '0', 'admin', now(), '编辑在线表格'),
('10000000-0000-0000-0000-000000000257', '10000000-0000-0000-0000-000000000255', '导入Excel', 'F', null, null, 'example:luckysheet:import', null, 2, false, false, '0', '0', 'admin', now(), '导入 Excel 文件'),
('10000000-0000-0000-0000-000000000258', '10000000-0000-0000-0000-000000000255', '导出Excel', 'F', null, null, 'example:luckysheet:export', null, 3, false, false, '0', '0', 'admin', now(), '导出 Excel 文件');

-- ============================================
-- 系统参数数据
-- ============================================

-- 高德地图配置参数
INSERT INTO sys_param (id, param_key, param_value, param_name, param_type, description, status, sort_order, create_by, create_time, update_by, update_time, remark)
VALUES
('80000000-0000-0000-0000-000000000001', 'amap.key', '7b4b5661cd64e70b3b4ef03ea787a2f0', '高德地图API Key', NULL, '高德地图开发者平台申请的API Key', '0', 1, '30000000-0000-0000-0000-000000000001', now(), '30000000-0000-0000-0000-000000000001', now(), ''),
('80000000-0000-0000-0000-000000000002', 'amap.security.config', '91cba3688e00bc0e58497da697822887', '高德地图安全密钥', NULL, '高德地图开发者平台申请的安全密钥', '0', 2, '30000000-0000-0000-0000-000000000001', now(), '30000000-0000-0000-0000-000000000001', now(), '');

-- 清除可能存在的旧格式参数缓存（解决序列化方式变更后的兼容性问题）
-- 注意：这需要在应用启动后由应用程序执行，SQL脚本中仅作标记
-- 实际清理逻辑应在应用启动时通过代码完成

-- ============================================
-- 角色菜单关联（必须在所有菜单插入之后执行）
-- ============================================

-- 为超级管理员角色关联所有菜单
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT '20000000-0000-0000-0000-000000000001' as role_id, id as menu_id FROM sys_menu
ON CONFLICT (role_id, menu_id) DO NOTHING;

-- 为普通管理员角色关联非系统管理菜单（排除系统管理及其子菜单）
-- 系统管理菜单ID范围：10000000-0000-0000-0000-000000000001 到 10000000-0000-0000-0000-000000000087
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT '20000000-0000-0000-0000-000000000002' as role_id, id as menu_id FROM sys_menu
WHERE id < '10000000-0000-0000-0000-000000000001' OR id > '10000000-0000-0000-0000-000000000087'
ON CONFLICT (role_id, menu_id) DO NOTHING;

-- ============================================
-- 数据权限示例测试数据
-- ============================================

-- 插入销售订单测试数据（用于演示数据权限）
-- 开发部(d3)的订单 - 使用sys_dept表中的开发部ID
INSERT INTO example_sales_order (id, order_no, customer_name, amount, dept_id, dept_name, create_by, create_by_name, create_time, status, remark) VALUES
('SALE000000000000000000000000000001', 'SO20240101001', '客户A', 15000.00, '60000000-0000-0000-0000-000000000003', '开发部', '10000000-0000-0000-0000-000000000001', '张三', '2024-01-15 10:30:00', '0', '开发部订单1'),
('SALE000000000000000000000000000002', 'SO20240101002', '客户B', 28000.00, '60000000-0000-0000-0000-000000000003', '开发部', '10000000-0000-0000-0000-000000000001', '张三', '2024-01-16 14:20:00', '0', '开发部订单2'),
('SALE000000000000000000000000000003', 'SO20240101003', '客户C', 32000.00, '60000000-0000-0000-0000-000000000003', '开发部', '10000000-0000-0000-0000-000000000002', '李四', '2024-01-17 09:15:00', '0', '开发部订单3'),
('SALE000000000000000000000000000004', 'SO20240101004', '客户D', 18500.00, '60000000-0000-0000-0000-000000000003', '开发部', '10000000-0000-0000-0000-000000000002', '李四', '2024-01-18 16:45:00', '0', '开发部订单4');

-- 测试部(d4)的订单 - 使用sys_dept表中的测试部ID
INSERT INTO example_sales_order (id, order_no, customer_name, amount, dept_id, dept_name, create_by, create_by_name, create_time, status, remark) VALUES
('SALE000000000000000000000000000005', 'SO20240102001', '客户E', 45000.00, '60000000-0000-0000-0000-000000000004', '测试部', '10000000-0000-0000-0000-000000000003', '王五', '2024-01-15 11:00:00', '0', '测试部订单1'),
('SALE000000000000000000000000000006', 'SO20240102002', '客户F', 52000.00, '60000000-0000-0000-0000-000000000004', '测试部', '10000000-0000-0000-0000-000000000003', '王五', '2024-01-16 13:30:00', '0', '测试部订单2'),
('SALE000000000000000000000000000007', 'SO20240102003', '客户G', 38000.00, '60000000-0000-0000-0000-000000000004', '测试部', '10000000-0000-0000-0000-000000000004', '赵六', '2024-01-17 15:20:00', '0', '测试部订单3');

-- 研发中心(d2)的订单 - 使用sys_dept表中的研发中心ID
INSERT INTO example_sales_order (id, order_no, customer_name, amount, dept_id, dept_name, create_by, create_by_name, create_time, status, remark) VALUES
('SALE000000000000000000000000000008', 'SO20240103001', '客户H', 22000.00, '60000000-0000-0000-0000-000000000002', '研发中心', '10000000-0000-0000-0000-000000000005', '孙七', '2024-01-15 09:00:00', '0', '研发中心订单1'),
('SALE000000000000000000000000000009', 'SO20240103002', '客户I', 35000.00, '60000000-0000-0000-0000-000000000002', '研发中心', '10000000-0000-0000-0000-000000000006', '周八', '2024-01-16 10:30:00', '0', '研发中心订单2');

-- 总公司(d1)的订单 - 使用sys_dept表中的总公司ID
INSERT INTO example_sales_order (id, order_no, customer_name, amount, dept_id, dept_name, create_by, create_by_name, create_time, status, remark) VALUES
('SALE000000000000000000000000000010', 'SO20240104001', '客户J', 18000.00, '60000000-0000-0000-0000-000000000001', '总公司', '10000000-0000-0000-0000-000000000007', '吴九', '2024-01-15 14:00:00', '0', '总公司订单1'),
('SALE000000000000000000000000000011', 'SO20240104002', '客户K', 25000.00, '60000000-0000-0000-0000-000000000001', '总公司', '10000000-0000-0000-0000-000000000008', '郑十', '2024-01-16 11:30:00', '0', '总公司订单2'),
('SALE000000000000000000000000000012', 'SO20240104003', '客户L', 42000.00, '60000000-0000-0000-0000-000000000001', '总公司', '10000000-0000-0000-0000-000000000008', '郑十', '2024-01-17 16:00:00', '0', '总公司订单3');

-- 插入部门销售统计数据
INSERT INTO example_dept_sales (id, dept_id, dept_name, sales_month, sales_amount, order_count, create_by, create_time) VALUES
('DS000000000000000000000000000001', '60000000-0000-0000-0000-000000000003', '开发部', '2024-01', 93500.00, 4, '10000000-0000-0000-0000-000000000001', now()),
('DS000000000000000000000000000002', '60000000-0000-0000-0000-000000000004', '测试部', '2024-01', 135000.00, 3, '10000000-0000-0000-0000-000000000003', now()),
('DS000000000000000000000000000003', '60000000-0000-0000-0000-000000000002', '研发中心', '2024-01', 57000.00, 2, '10000000-0000-0000-0000-000000000005', now()),
('DS000000000000000000000000000004', '60000000-0000-0000-0000-000000000001', '总公司', '2024-01', 85000.00, 3, '10000000-0000-0000-0000-000000000007', now());

-- 为普通管理员角色设置数据范围（本部门数据权限）
UPDATE sys_role SET data_scope = '3' WHERE id = '20000000-0000-0000-0000-000000000002';

-- 为测试角色设置自定义数据范围（可查看技术部和市场部）
-- 先创建一个测试角色（如果不存在）
INSERT INTO sys_role (id, role_name, role_key, data_scope, status, create_by, create_time, remark) VALUES
('20000000-0000-0000-0000-000000000003', '数据权限测试角色', 'test:data:scope', '2', '0', 'admin', now(), '用于测试自定义数据权限')
ON CONFLICT (id) DO NOTHING;

-- 为测试角色配置自定义数据权限（开发部和测试部）
INSERT INTO sys_role_dept (id, role_id, dept_id) VALUES
('RD000000000000000000000000000001', '20000000-0000-0000-0000-000000000003', '60000000-0000-0000-0000-000000000003'),
('RD000000000000000000000000000002', '20000000-0000-0000-0000-000000000003', '60000000-0000-0000-0000-000000000004');