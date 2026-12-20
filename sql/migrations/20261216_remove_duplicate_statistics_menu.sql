-- 首页已经展示经营分析仪表盘，移除重复的侧栏菜单入口。
-- 保留 hotel/statistics/index 组件，因为首页仍然复用该组件。
START TRANSACTION;

DELETE role_menu
FROM sys_role_menu AS role_menu
JOIN sys_menu AS menu ON menu.menu_id = role_menu.menu_id
WHERE menu.menu_id = 2007
   OR menu.perms = 'homestay:statistics:view';

DELETE FROM sys_menu
WHERE menu_id = 2007
   OR perms = 'homestay:statistics:view';

COMMIT;
