INSERT INTO cms2.permission (name, type, code, path, parent_id, sort)
SELECT '编辑新闻', 'BUTTON', 'news:edit', NULL, p.id, 3
FROM cms2.permission p
WHERE p.code = 'content:news:list'
  AND NOT EXISTS (SELECT 1 FROM cms2.permission WHERE code = 'news:edit');

INSERT INTO cms2.permission (name, type, code, path, parent_id, sort)
SELECT '删除新闻', 'BUTTON', 'news:delete', NULL, p.id, 4
FROM cms2.permission p
WHERE p.code = 'content:news:list'
  AND NOT EXISTS (SELECT 1 FROM cms2.permission WHERE code = 'news:delete');

INSERT INTO cms2.permission (name, type, code, path, parent_id, sort)
SELECT '审核新闻', 'BUTTON', 'news:audit', NULL, p.id, 5
FROM cms2.permission p
WHERE p.code = 'content:news:list'
  AND NOT EXISTS (SELECT 1 FROM cms2.permission WHERE code = 'news:audit');

INSERT INTO cms2.role_permission (role_id, permission_id)
SELECT 1, p.id
FROM cms2.permission p
WHERE p.code IN ('news:edit', 'news:delete', 'news:audit')
  AND NOT EXISTS (
    SELECT 1
    FROM cms2.role_permission rp
    WHERE rp.role_id = 1
      AND rp.permission_id = p.id
  );
