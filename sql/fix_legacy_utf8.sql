-- 修复通过错误终端编码导入的酒店管理系统基础数据。
-- 只处理以 C3 开头的 UTF-8 乱码字节，ASCII 和已正确编码的中文不会被改动。

UPDATE sys_menu
SET menu_name = CONVERT(BINARY CONVERT(menu_name USING latin1) USING utf8mb4)
WHERE LEFT(HEX(menu_name), 2) = 'C3';

UPDATE sys_user
SET nick_name = CASE
        WHEN LEFT(HEX(nick_name), 2) = 'C3' THEN CONVERT(BINARY CONVERT(nick_name USING latin1) USING utf8mb4)
        ELSE nick_name
    END,
    remark = CASE
        WHEN LEFT(HEX(remark), 2) = 'C3' THEN CONVERT(BINARY CONVERT(remark USING latin1) USING utf8mb4)
        ELSE remark
    END
WHERE LEFT(HEX(nick_name), 2) = 'C3'
   OR LEFT(HEX(remark), 2) = 'C3';

UPDATE sys_dept
SET dept_name = CASE
        WHEN LEFT(HEX(dept_name), 2) = 'C3' THEN CONVERT(BINARY CONVERT(dept_name USING latin1) USING utf8mb4)
        ELSE dept_name
    END,
    leader = CASE
        WHEN LEFT(HEX(leader), 2) = 'C3' THEN CONVERT(BINARY CONVERT(leader USING latin1) USING utf8mb4)
        ELSE leader
    END
WHERE LEFT(HEX(dept_name), 2) = 'C3'
   OR LEFT(HEX(leader), 2) = 'C3';

UPDATE sys_post
SET post_name = CASE
        WHEN LEFT(HEX(post_name), 2) = 'C3' THEN CONVERT(BINARY CONVERT(post_name USING latin1) USING utf8mb4)
        ELSE post_name
    END,
    remark = CASE
        WHEN LEFT(HEX(remark), 2) = 'C3' THEN CONVERT(BINARY CONVERT(remark USING latin1) USING utf8mb4)
        ELSE remark
    END
WHERE LEFT(HEX(post_name), 2) = 'C3'
   OR LEFT(HEX(remark), 2) = 'C3';

UPDATE sys_role
SET role_name = CASE
        WHEN LEFT(HEX(role_name), 2) = 'C3' THEN CONVERT(BINARY CONVERT(role_name USING latin1) USING utf8mb4)
        ELSE role_name
    END,
    remark = CASE
        WHEN LEFT(HEX(remark), 2) = 'C3' THEN CONVERT(BINARY CONVERT(remark USING latin1) USING utf8mb4)
        ELSE remark
    END
WHERE LEFT(HEX(role_name), 2) = 'C3'
   OR LEFT(HEX(remark), 2) = 'C3';

UPDATE sys_dict_type
SET dict_name = CASE
        WHEN LEFT(HEX(dict_name), 2) = 'C3' THEN CONVERT(BINARY CONVERT(dict_name USING latin1) USING utf8mb4)
        ELSE dict_name
    END,
    remark = CASE
        WHEN LEFT(HEX(remark), 2) = 'C3' THEN CONVERT(BINARY CONVERT(remark USING latin1) USING utf8mb4)
        ELSE remark
    END
WHERE LEFT(HEX(dict_name), 2) = 'C3'
   OR LEFT(HEX(remark), 2) = 'C3';

UPDATE sys_dict_data
SET dict_label = CASE
        WHEN LEFT(HEX(dict_label), 2) = 'C3' THEN CONVERT(BINARY CONVERT(dict_label USING latin1) USING utf8mb4)
        ELSE dict_label
    END,
    remark = CASE
        WHEN LEFT(HEX(remark), 2) = 'C3' THEN CONVERT(BINARY CONVERT(remark USING latin1) USING utf8mb4)
        ELSE remark
    END
WHERE LEFT(HEX(dict_label), 2) = 'C3'
   OR LEFT(HEX(remark), 2) = 'C3';
