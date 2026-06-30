package cn.edu.guet.cms2.dto;

import lombok.Data;

import java.util.List;

@Data
public class UserDTO {
    private String username;
    private String password;
    private List<Integer> roleIds;
}
