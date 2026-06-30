package cn.edu.guet.cms2.mapper;

import cn.edu.guet.cms2.entity.User;
import cn.edu.guet.cms2.vo.UserLoginVO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LoginMapper {
    User selectUserByUsername(String username);

    UserLoginVO getUserLoginVOByUsername(String username);
}
