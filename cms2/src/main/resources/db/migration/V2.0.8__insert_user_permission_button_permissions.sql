INSERT INTO cms2.permission (name, type, code, path, parent_id, sort)
SELECT '新增用户', 'BUTTON', 'user:add', NULL, p.id, 1
FROM cms2.permission p
WHERE p.code = 'account:user:list'
  AND NOT EXISTS (SELECT 1 FROM cms2.permission WHERE code = 'user:add');

INSERT INTO cms2.permission (name, type, code, path, parent_id, sort)
SELECT '编辑用户', 'BUTTON', 'user:edit', NULL, p.id, 2
FROM cms2.permission p
WHERE p.code = 'account:user:list'
  AND NOT EXISTS (SELECT 1 FROM cms2.permission WHERE code = 'user:edit');

INSERT INTO cms2.permission (name, type, code, path, parent_id, sort)
SELECT '删除用户', 'BUTTON', 'user:delete', NULL, p.id, 3
FROM cms2.permission p
WHERE p.code = 'account:user:list'
  AND NOT EXISTS (SELECT 1 FROM cms2.permission WHERE code = 'user:delete');

INSERT INTO cms2.permission (name, type, code, path, parent_id, sort)
SELECT '新增权限', 'BUTTON', 'permission:add', NULL, p.id, 1
FROM cms2.permission p
WHERE p.code = 'permission:list'
  AND NOT EXISTS (SELECT 1 FROM cms2.permission WHERE code = 'permission:add');

INSERT INTO cms2.permission (name, type, code, path, parent_id, sort)
SELECT '编辑权限', 'BUTTON', 'permission:edit', NULL, p.id, 2
FROM cms2.permission p
WHERE p.code = 'permission:list'
  AND NOT EXISTS (SELECT 1 FROM cms2.permission WHERE code = 'permission:edit');

INSERT INTO cms2.permission (name, type, code, path, parent_id, sort)
SELECT '删除权限', 'BUTTON', 'permission:delete', NULL, p.id, 3
FROM cms2.permission p
WHERE p.code = 'permission:list'
  AND NOT EXISTS (SELECT 1 FROM cms2.permission WHERE code = 'permission:delete');

INSERT INTO cms2.role_permission (role_id, permission_id)
SELECT 1, p.id
FROM cms2.permission p
WHERE p.code IN ('user:add', 'user:edit', 'user:delete', 'permission:add', 'permission:edit', 'permission:delete')
  AND NOT EXISTS (
    SELECT 1
    FROM cms2.role_permission rp
    WHERE rp.role_id = 1
      AND rp.permission_id = p.id
  );
