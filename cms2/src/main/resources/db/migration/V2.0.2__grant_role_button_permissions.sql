INSERT INTO cms2.role_permission (role_id, permission_id)
SELECT 1, p.id
FROM cms2.permission p
WHERE p.code IN ('role:add', 'role:edit', 'role:delete', 'role:assign-permission')
  AND NOT EXISTS (
    SELECT 1
    FROM cms2.role_permission rp
    WHERE rp.role_id = 1
      AND rp.permission_id = p.id
  );
