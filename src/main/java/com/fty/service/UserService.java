package com.fty.service;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fty.dto.ChangePasswordDTO;
import com.fty.dto.UpdateProfileDTO;
import com.fty.dto.UserLoginDTO;
import com.fty.dto.UserRegisterDTO;
import com.fty.entity.User;

public interface UserService extends IService<User> {

    /** 注册 */
    void register(UserRegisterDTO dto);

    /** 登录：成功返回用户，失败返回 null */
    User login(UserLoginDTO dto);

    /** 按用户名查询 */
    User getByUsername(String username);

    /** 修改资料（乐观锁） */
    User updateProfile(Long userId, UpdateProfileDTO dto);

    /** 修改密码 */
    void changePassword(Long userId, ChangePasswordDTO dto);
}
