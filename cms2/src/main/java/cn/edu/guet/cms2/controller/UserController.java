package cn.edu.guet.cms2.controller;

import cn.edu.guet.cms2.annotation.RequiresPermission;
import cn.edu.guet.cms2.dto.UserDTO;
import cn.edu.guet.cms2.entity.User;
import cn.edu.guet.cms2.service.UserService;
import cn.edu.guet.cms2.util.PageRequest;
import cn.edu.guet.cms2.util.Result;
import cn.edu.guet.cms2.vo.UserInfoVO;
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
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @RequiresPermission("account:user:list")
    @PostMapping("/page")
    public Result<IPage<UserInfoVO>> getUserInfoPage(@RequestBody PageRequest pageRequest) {
        log.info("user page query: currentPage={}, pageSize={}", pageRequest.getCurrentPage(), pageRequest.getPageSize());
        return Result.success(userService.getUserInfoPage(pageRequest));
    }

    @RequiresPermission("user:edit")
    @GetMapping("/{id}/roles")
    public Result<List<Integer>> getUserRoleIds(@PathVariable Long id) {
        return Result.success(userService.getUserRoleIds(id));
    }

    @RequiresPermission("user:add")
    @PostMapping
    public Result<User> createUser(@RequestBody UserDTO userDTO) {
        return Result.success("用户已新增", userService.createUser(userDTO));
    }

    @RequiresPermission("user:edit")
    @PutMapping("/{id}")
    public Result<User> updateUser(@PathVariable Long id, @RequestBody UserDTO userDTO) {
        return Result.success("用户已更新", userService.updateUser(id, userDTO));
    }

    @RequiresPermission("user:delete")
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("用户已删除");
    }
}
