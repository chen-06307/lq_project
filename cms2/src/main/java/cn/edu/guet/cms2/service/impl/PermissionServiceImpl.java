package cn.edu.guet.cms2.service.impl;

import cn.edu.guet.cms2.dto.PermissionDTO;
import cn.edu.guet.cms2.entity.Permission;
import cn.edu.guet.cms2.mapper.PermissionMapper;
import cn.edu.guet.cms2.service.PermissionService;
import cn.edu.guet.cms2.util.PageRequest;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PermissionServiceImpl implements PermissionService {

    @Autowired
    private PermissionMapper permissionMapper;

    @Override
    public IPage<Permission> getPermissionPage(PageRequest pageRequest) {
        PageRequest safePageRequest = pageRequest == null ? new PageRequest() : pageRequest;
        Page<Permission> page = new Page<>(safePageRequest.getCurrentPage(), safePageRequest.getPageSize());
        QueryWrapper<Permission> queryWrapper = new QueryWrapper<>();

        String name = safePageRequest.getParamValue("name");
        String code = safePageRequest.getParamValue("code");
        String menuType = safePageRequest.getParamValue("menuType");
        if (StringUtils.hasText(name)) {
            queryWrapper.like("name", name);
        }
        if (StringUtils.hasText(code)) {
            queryWrapper.like("code", code);
        }
        if (StringUtils.hasText(menuType)) {
            queryWrapper.eq("type", menuType);
        }
        queryWrapper.orderByAsc("parent_id", "sort", "id");

        return permissionMapper.selectPage(page, queryWrapper);
    }

    @Override
    public List<Permission> getPermissionTree() {
        QueryWrapper<Permission> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("parent_id", "sort", "id");
        return buildPermissionTree(permissionMapper.selectList(queryWrapper));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Permission createPermission(PermissionDTO permissionDTO) {
        validatePermission(permissionDTO, null);
        ensureCodeAvailable(permissionDTO.getCode(), null);

        Permission permission = new Permission();
        fillPermission(permission, permissionDTO);
        permissionMapper.insert(permission);
        return permissionMapper.selectById(permission.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Permission updatePermission(Integer id, PermissionDTO permissionDTO) {
        if (id == null) {
            throw new IllegalArgumentException("权限ID不能为空");
        }
        Permission permission = permissionMapper.selectById(id);
        if (permission == null) {
            throw new IllegalArgumentException("权限不存在");
        }

        validatePermission(permissionDTO, id);
        ensureCodeAvailable(permissionDTO.getCode(), id);
        fillPermission(permission, permissionDTO);
        permissionMapper.updateById(permission);
        return permissionMapper.selectById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deletePermission(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("权限ID不能为空");
        }
        Permission permission = permissionMapper.selectById(id);
        if (permission == null) {
            throw new IllegalArgumentException("权限不存在");
        }

        QueryWrapper<Permission> childWrapper = new QueryWrapper<>();
        childWrapper.eq("parent_id", id);
        if (permissionMapper.selectCount(childWrapper) > 0) {
            throw new IllegalArgumentException("当前权限存在子权限，请先删除子权限");
        }

        permissionMapper.deleteById(id);
    }

    private void validatePermission(PermissionDTO permissionDTO, Integer currentPermissionId) {
        if (permissionDTO == null || !StringUtils.hasText(permissionDTO.getName())) {
            throw new IllegalArgumentException("权限名称不能为空");
        }
        if (permissionDTO.getMenuType() == null) {
            throw new IllegalArgumentException("权限类型不能为空");
        }

        Integer parentId = permissionDTO.getParentId() == null ? 0 : permissionDTO.getParentId();
        if (currentPermissionId != null && parentId.equals(currentPermissionId)) {
            throw new IllegalArgumentException("父级权限不能选择自己");
        }
        if (parentId > 0) {
            Permission parent = permissionMapper.selectById(parentId);
            if (parent == null) {
                throw new IllegalArgumentException("父级权限不存在");
            }
            if (currentPermissionId != null && isDescendant(parentId, currentPermissionId)) {
                throw new IllegalArgumentException("父级权限不能选择自己的子权限");
            }
        }
    }

    private void ensureCodeAvailable(String code, Integer currentPermissionId) {
        if (!StringUtils.hasText(code)) {
            return;
        }

        QueryWrapper<Permission> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("code", code.trim());
        if (currentPermissionId != null) {
            queryWrapper.ne("id", currentPermissionId);
        }
        if (permissionMapper.selectCount(queryWrapper) > 0) {
            throw new IllegalArgumentException("权限标识已存在");
        }
    }

    private boolean isDescendant(Integer possibleDescendantId, Integer ancestorId) {
        Set<Integer> visited = new HashSet<>();
        Permission current = permissionMapper.selectById(possibleDescendantId);
        while (current != null && current.getParentId() != null && current.getParentId() > 0) {
            if (visited.contains(current.getId())) {
                return false;
            }
            visited.add(current.getId());
            if (current.getParentId().equals(ancestorId)) {
                return true;
            }
            current = permissionMapper.selectById(current.getParentId());
        }
        return false;
    }

    private void fillPermission(Permission permission, PermissionDTO permissionDTO) {
        permission.setName(permissionDTO.getName().trim());
        permission.setMenuType(permissionDTO.getMenuType());
        permission.setCode(StringUtils.hasText(permissionDTO.getCode()) ? permissionDTO.getCode().trim() : null);
        permission.setPath(StringUtils.hasText(permissionDTO.getPath()) ? permissionDTO.getPath().trim() : null);
        permission.setParentId(permissionDTO.getParentId() == null ? 0 : permissionDTO.getParentId());
        permission.setSort(permissionDTO.getSort() == null ? 0 : permissionDTO.getSort());
    }

    private List<Permission> buildPermissionTree(List<Permission> permissions) {
        List<Permission> tree = new ArrayList<>();
        if (permissions == null || permissions.isEmpty()) {
            return tree;
        }

        for (Permission permission : permissions) {
            if (permission.getParentId() == null || permission.getParentId() == 0) {
                tree.add(findChildren(permission, permissions));
            }
        }
        sortPermissions(tree);
        return tree;
    }

    private Permission findChildren(Permission parent, List<Permission> permissions) {
        parent.setChildren(permissions.stream()
                .filter(permission -> parent.getId().equals(permission.getParentId()))
                .map(permission -> findChildren(permission, permissions))
                .collect(Collectors.toList()));
        sortPermissions(parent.getChildren());
        return parent;
    }

    private void sortPermissions(List<Permission> permissions) {
        permissions.sort(Comparator.comparing(Permission::getSort, Comparator.nullsLast(Integer::compareTo))
                .thenComparing(Permission::getId, Comparator.nullsLast(Integer::compareTo)));
    }
}
