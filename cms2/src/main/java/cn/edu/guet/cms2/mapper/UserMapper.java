package cn.edu.guet.cms2.mapper;

import cn.edu.guet.cms2.entity.User;
import cn.edu.guet.cms2.vo.UserInfoVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    IPage<UserInfoVO> getUserInfoPage(
            Page<UserInfoVO> page,
            @Param("username") String username,
            @Param("roleName") String roleName
    );

    void deleteUserRoles(Long userId);

    void insertUserRoles(@Param("userId") Long userId, @Param("roleIds") List<Integer> roleIds);

    List<Integer> selectRoleIdsByUserId(Long userId);
}
