-- Move only the admin account to the top-level 酒店总部 department.
-- The update does nothing if that department is not present.
START TRANSACTION;

UPDATE sys_user AS u
SET u.dept_id = (
    SELECT d.dept_id
    FROM sys_dept AS d
    WHERE d.dept_name = '酒店总部'
      AND d.parent_id = 0
    ORDER BY d.dept_id
    LIMIT 1
)
WHERE u.user_name = 'admin'
  AND EXISTS (
      SELECT 1
      FROM sys_dept AS d
      WHERE d.dept_name = '酒店总部'
        AND d.parent_id = 0
  );

COMMIT;
