package cn.edu.guet.cms2.controller;

import cn.edu.guet.cms2.annotation.RequiresPermission;
import cn.edu.guet.cms2.dto.RoleAuthorizeDTO;
import cn.edu.guet.cms2.dto.RoleDTO;
import cn.edu.guet.cms2.entity.Permission;
import cn.edu.guet.cms2.entity.Role;
import cn.edu.guet.cms2.service.RoleService;
import cn.edu.guet.cms2.util.PageRequest;
import cn.edu.guet.cms2.util.Result;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/role")
public class RoleController {

    @Autowired
    private RoleService roleService;

    @RequiresPermission("role:list")
    @PostMapping("/getRoleInfoPage")
    public Result<IPage<Role>> getRoleInfoPage(@RequestBody PageRequest pageRequest) {
        log.info("role page query: currentPage={}, pageSize={}", pageRequest.getCurrentPage(), pageRequest.getPageSize());
        return Result.success(roleService.getRoleInfoPage(pageRequest));
    }

    @RequiresPermission("role:add")
    @PostMapping
    public Result<Role> createRole(@RequestBody RoleDTO roleDTO) {
        return Result.success("角色已新增", roleService.createRole(roleDTO));
    }

    @RequiresPermission("role:edit")
    @PutMapping("/{id}")
    public Result<Role> updateRole(@PathVariable Integer id, @RequestBody RoleDTO roleDTO) {
        return Result.success("角色已更新", roleService.updateRole(id, roleDTO));
    }

    @RequiresPermission("role:delete")
    @DeleteMapping("/{id}")
    public Result<?> deleteRole(@PathVariable Integer id) {
        log.info("delete role: {}", id);
        return roleService.deleteRole(id);
    }

    @RequiresPermission("role:assign-permission")
    @GetMapping("/permissionTree")
    public Result<List<Permission>> getPermissionTree() {
        return Result.success(roleService.getPermissionTree());
    }

    @RequiresPermission("role:assign-permission")
    @GetMapping("/{roleId}")
    public Result<List<Integer>> getRolePermissionIds(@PathVariable Integer roleId) {
        return Result.success(roleService.getRolePermissionIds(roleId));
    }

    @RequiresPermission("role:assign-permission")
    @PostMapping("/authorize")
    public Result<String> authorizeRole(@RequestBody RoleAuthorizeDTO roleAuthorizeDTO) {
        roleService.authorizeRole(roleAuthorizeDTO);
        return Result.success("授权保存成功");
    }
}
