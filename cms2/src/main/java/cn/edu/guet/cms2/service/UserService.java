package cn.edu.guet.cms2.service;

import cn.edu.guet.cms2.dto.UserDTO;
import cn.edu.guet.cms2.entity.User;
import cn.edu.guet.cms2.util.PageRequest;
import cn.edu.guet.cms2.vo.UserInfoVO;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

public interface UserService {
    IPage<UserInfoVO> getUserInfoPage(PageRequest pageRequest);

    List<Integer> getUserRoleIds(Long userId);

    User createUser(UserDTO userDTO);

    User updateUser(Long id, UserDTO userDTO);

    void deleteUser(Long id);
}
