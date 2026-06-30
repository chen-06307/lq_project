package cn.edu.guet.cms2.service.impl;

import cn.edu.guet.cms2.dto.UserDTO;
import cn.edu.guet.cms2.entity.User;
import cn.edu.guet.cms2.mapper.UserMapper;
import cn.edu.guet.cms2.service.UserService;
import cn.edu.guet.cms2.util.PageRequest;
import cn.edu.guet.cms2.vo.UserInfoVO;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public IPage<UserInfoVO> getUserInfoPage(PageRequest pageRequest) {
        Page<UserInfoVO> page = new Page<>(pageRequest.getCurrentPage(), pageRequest.getPageSize());
        String username = pageRequest.getParamValue("username");
        String roleName = pageRequest.getParamValue("roleName");
        return userMapper.getUserInfoPage(page, username, roleName);
    }

    @Override
    public List<Integer> getUserRoleIds(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("userId不能为空");
        }
        return userMapper.selectRoleIdsByUserId(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public User createUser(UserDTO userDTO) {
        validateUsername(userDTO);
        ensureUsernameAvailable(userDTO.getUsername(), null);
        User user = new User();
        user.setUsername(userDTO.getUsername());
        String rawPassword = StringUtils.hasText(userDTO.getPassword()) ? userDTO.getPassword() : "123456";
        user.setPassword(passwordEncoder.encode(rawPassword));
        userMapper.insert(user);
        saveUserRoles(user.getId(), userDTO);
        return user;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public User updateUser(Long id, UserDTO userDTO) {
        if (id == null) {
            throw new IllegalArgumentException("userId不能为空");
        }
        validateUsername(userDTO);
        ensureUsernameAvailable(userDTO.getUsername(), id);
        User user = new User();
        user.setId(id);
        user.setUsername(userDTO.getUsername());
        if (StringUtils.hasText(userDTO.getPassword())) {
            user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        }
        userMapper.updateById(user);
        saveUserRoles(id, userDTO);
        return userMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("userId不能为空");
        }
        userMapper.deleteById(id);
    }

    private void saveUserRoles(Long userId, UserDTO userDTO) {
        userMapper.deleteUserRoles(userId);
        if (userDTO.getRoleIds() != null && !userDTO.getRoleIds().isEmpty()) {
            userMapper.insertUserRoles(userId, userDTO.getRoleIds());
        }
    }

    private void validateUsername(UserDTO userDTO) {
        if (userDTO == null || !StringUtils.hasText(userDTO.getUsername())) {
            throw new IllegalArgumentException("用户名不能为空");
        }
    }

    private void ensureUsernameAvailable(String username, Long excludeUserId) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        if (excludeUserId != null) {
            queryWrapper.ne("id", excludeUserId);
        }
        if (userMapper.selectCount(queryWrapper) > 0) {
            throw new IllegalArgumentException("用户名已存在");
        }
    }
}
