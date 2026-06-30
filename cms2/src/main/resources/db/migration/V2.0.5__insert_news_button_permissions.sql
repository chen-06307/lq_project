INSERT INTO cms2.permission (name, type, code, path, parent_id, sort)
SELECT '查询新闻', 'BUTTON', 'news:list', NULL, p.id, 1
FROM cms2.permission p
WHERE p.code = 'content:news:list'
  AND NOT EXISTS (SELECT 1 FROM cms2.permission WHERE code = 'news:list');

INSERT INTO cms2.permission (name, type, code, path, parent_id, sort)
SELECT '新增新闻', 'BUTTON', 'news:add', NULL, p.id, 2
FROM cms2.permission p
WHERE p.code = 'content:news:list'
  AND NOT EXISTS (SELECT 1 FROM cms2.permission WHERE code = 'news:add');

INSERT INTO cms2.role_permission (role_id, permission_id)
SELECT 1, p.id
FROM cms2.permission p
WHERE p.code IN ('news:list', 'news:add')
  AND NOT EXISTS (
    SELECT 1
    FROM cms2.role_permission rp
    WHERE rp.role_id = 1
      AND rp.permission_id = p.id
  );
