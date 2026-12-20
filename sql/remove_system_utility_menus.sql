-- Remove the three system menu entries shown in the menu manager and all descendants.
-- Review and back up the target database before running this migration.
START TRANSACTION;

CREATE TEMPORARY TABLE tmp_remove_system_menu_ids (
    menu_id BIGINT PRIMARY KEY
);

INSERT IGNORE INTO tmp_remove_system_menu_ids (menu_id)
SELECT menu_id
FROM sys_menu
WHERE parent_id = 1
  AND menu_name IN ('参数设置', '通知公告', '日志管理');

-- Collect nested menu pages and permission-button entries.
INSERT IGNORE INTO tmp_remove_system_menu_ids (menu_id)
SELECT child.menu_id
FROM sys_menu AS child
JOIN tmp_remove_system_menu_ids AS parent
  ON child.parent_id = parent.menu_id;

INSERT IGNORE INTO tmp_remove_system_menu_ids (menu_id)
SELECT child.menu_id
FROM sys_menu AS child
JOIN tmp_remove_system_menu_ids AS parent
  ON child.parent_id = parent.menu_id;

INSERT IGNORE INTO tmp_remove_system_menu_ids (menu_id)
SELECT child.menu_id
FROM sys_menu AS child
JOIN tmp_remove_system_menu_ids AS parent
  ON child.parent_id = parent.menu_id;

DELETE role_menu
FROM sys_role_menu AS role_menu
JOIN tmp_remove_system_menu_ids AS remove_ids
  ON remove_ids.menu_id = role_menu.menu_id;

DELETE menu
FROM sys_menu AS menu
JOIN tmp_remove_system_menu_ids AS remove_ids
  ON remove_ids.menu_id = menu.menu_id;

DROP TEMPORARY TABLE tmp_remove_system_menu_ids;
COMMIT;
