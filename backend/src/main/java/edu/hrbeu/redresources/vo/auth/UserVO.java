package edu.hrbeu.redresources.vo.auth;

import com.fasterxml.jackson.annotation.JsonFormat;
import edu.hrbeu.redresources.entity.SysUser;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserVO {

    private Long id;
    private String number;
    private String name;
    private String dept;
    private String role;
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime createTime;

    public static UserVO from(SysUser user) {
        if (user == null) {
            return null;
        }
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setNumber(user.getNumber());
        vo.setName(user.getName());
        vo.setDept(user.getDept());
        vo.setRole(user.getRole());
        vo.setStatus(user.getStatus());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }
}
