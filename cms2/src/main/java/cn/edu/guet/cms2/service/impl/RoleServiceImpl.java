package cn.edu.guet.cms2.service.impl;

import cn.edu.guet.cms2.dto.RoleAuthorizeDTO;
import cn.edu.guet.cms2.dto.RoleDTO;
import cn.edu.guet.cms2.entity.Permission;
import cn.edu.guet.cms2.entity.Role;
import cn.edu.guet.cms2.mapper.RoleMapper;
import cn.edu.guet.cms2.service.RoleService;
import cn.edu.guet.cms2.util.PageRequest;
import cn.edu.guet.cms2.util.Result;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RoleServiceImpl implements RoleService {

    @Autowired
    private RoleMapper roleMapper;

    @Override
    public IPage<Role> getRoleInfoPage(PageRequest pageRequest) {
        Page<Role> page = new Page<>(pageRequest.getCurrentPage(), pageRequest.getPageSize());
        QueryWrapper<Role> queryWrapper = new QueryWrapper<>();
        if (pageRequest.getParamValue("roleName") != null) {
            queryWrapper.like("name", pageRequest.getParamValue("roleName"));
        }

        return roleMapper.selectPage(page, queryWrapper);
    }

    @Override
    public Role createRole(RoleDTO roleDTO) {
        validateRoleName(roleDTO);
        ensureRoleNameAvailable(roleDTO.getName(), null);
        Role role = new Role();
        role.setName(roleDTO.getName());
        roleMapper.insert(role);
        return role;
    }

    @Override
    public Role updateRole(Integer id, RoleDTO roleDTO) {
        if (id == null) {
            throw new IllegalArgumentException("roleId不能为空");
        }
        validateRoleName(roleDTO);
        ensureRoleNameAvailable(roleDTO.getName(), id);
        Role role = new Role();
        role.setId(id);
        role.setName(roleDTO.getName());
        roleMapper.updateById(role);
        return roleMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deleteRole(Integer id) {
        if (roleMapper.countUsersByRoleId(id) > 0) {
            return Result.fail(400, "该角色下仍有用户，无法删除");
        }
        roleMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @Override
    public List<Permission> getPermissionTree() {
        return buildPermissionTree(roleMapper.selectPermissionList());
    }

    @Override
    public List<Integer> getRolePermissionIds(Integer roleId) {
        return roleMapper.selectPermissionIdsByRoleId(roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void authorizeRole(RoleAuthorizeDTO roleAuthorizeDTO) {
        Integer roleId = roleAuthorizeDTO.getRoleId();
        List<Integer> permissionIds = roleAuthorizeDTO.getPermissionIds();
        if (roleId == null) {
            throw new IllegalArgumentException("roleId不能为空");
        }

        roleMapper.deleteRolePermissions(roleId);
        if (permissionIds == null || permissionIds.isEmpty()) {
            return;
        }
        roleMapper.insertRolePermissions(roleId, permissionIds);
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

    private Permission findChildren(Permission parent, List<Permission> allPermissions) {
        List<Permission> children = allPermissions.stream()
                .filter(permission -> parent.getId().equals(permission.getParentId()))
                .map(permission -> findChildren(permission, allPermissions))
                .collect(Collectors.toList());
        sortPermissions(children);
        parent.setChildren(children);
        return parent;
    }

    private void sortPermissions(List<Permission> permissions) {
        permissions.sort(Comparator.comparing(Permission::getSort, Comparator.nullsLast(Integer::compareTo))
                .thenComparing(Permission::getId, Comparator.nullsLast(Integer::compareTo)));
    }

    private void validateRoleName(RoleDTO roleDTO) {
        if (roleDTO == null || roleDTO.getName() == null || roleDTO.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("角色名称不能为空");
        }
    }

    private void ensureRoleNameAvailable(String name, Integer excludeRoleId) {
        QueryWrapper<Role> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("name", name);
        if (excludeRoleId != null) {
            queryWrapper.ne("id", excludeRoleId);
        }
        if (roleMapper.selectCount(queryWrapper) > 0) {
            throw new IllegalArgumentException("角色名称已存在");
        }
    }
}
