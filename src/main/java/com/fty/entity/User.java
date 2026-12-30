package com.fty.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private String nickname;
    private String avatar;
    private String email;
    /** 0 玩家，1 管理员 */
    private Integer role;
    /** 0 禁用，1 正常 */
    private Integer status;
    /** 乐观锁版本 */
    private Integer version;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
