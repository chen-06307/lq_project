UPDATE cms2.permission
SET path = CASE code
    WHEN 'dashboard:view' THEN '/dashboard/welcome'
    WHEN 'account:manage' THEN '/dashboard/account'
    WHEN 'account:user:list' THEN '/dashboard/account/user'
    WHEN 'role:manage' THEN '/dashboard/role'
    WHEN 'role:list' THEN '/dashboard/role/list'
    WHEN 'permission:manage' THEN '/dashboard/permission'
    WHEN 'permission:list' THEN '/dashboard/permission/list'
    WHEN 'content:manage' THEN '/dashboard/content'
    WHEN 'content:news:list' THEN '/dashboard/content/news'
    WHEN 'content:notice:list' THEN '/dashboard/content/notice'
    WHEN 'content:activity:list' THEN '/dashboard/content/activity'
    WHEN 'content:party:list' THEN '/dashboard/content/party'
    WHEN 'content:studentnews:list' THEN '/dashboard/content/studentnews'
    ELSE path
END
WHERE code IN (
    'dashboard:view',
    'account:manage',
    'account:user:list',
    'role:manage',
    'role:list',
    'permission:manage',
    'permission:list',
    'content:manage',
    'content:news:list',
    'content:notice:list',
    'content:activity:list',
    'content:party:list',
    'content:studentnews:list'
);
