package com.fty.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fty.common.BizException;
import com.fty.dto.ChangePasswordDTO;
import com.fty.dto.UpdateProfileDTO;
import com.fty.dto.UserLoginDTO;
import com.fty.dto.UserRegisterDTO;
import com.fty.entity.User;
import com.fty.mapper.UserMapper;
import com.fty.service.UserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    @Transactional
    public void register(UserRegisterDTO dto) {
        if (getByUsername(dto.getUsername()) != null) {
            throw new BizException("该账号已被注册");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(encoder.encode(dto.getPassword()));
        String nickname = dto.getNickname();
        user.setNickname(nickname == null || nickname.trim().isEmpty()
                ? dto.getUsername() : nickname.trim());
        user.setAvatar("");
        user.setEmail("");
        user.setRole(0);
        user.setStatus(1);
        user.setVersion(0);
        this.save(user);
    }

    @Override
    public User login(UserLoginDTO dto) {
        User user = getByUsername(dto.getUsername());
        if (user == null || !encoder.matches(dto.getPassword(), user.getPassword())) {
            return null;
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException("账号已被禁用，请联系管理员");
        }
        return user;
    }

    @Override
    public User getByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username).last("limit 1");
        return this.baseMapper.selectOne(wrapper);
    }

    @Override
    @Transactional
    public User updateProfile(Long userId, UpdateProfileDTO dto) {
        User db = this.baseMapper.selectById(userId);
        if (db == null) {
            throw new BizException(401, "用户不存在");
        }
        int version = dto.getVersion() == null ? db.getVersion() : dto.getVersion();

        boolean ok = this.lambdaUpdate()
                .eq(User::getId, userId)
                .eq(User::getVersion, version)
                .set(User::getNickname, dto.getNickname() == null ? db.getNickname() : dto.getNickname().trim())
                .set(User::getAvatar, dto.getAvatar() == null ? db.getAvatar() : dto.getAvatar())
                .set(User::getEmail, dto.getEmail() == null ? db.getEmail() : dto.getEmail())
                .setSql("version = version + 1")
                .update();

        if (!ok) {
            throw new BizException(409, "数据已被他人修改，请刷新后重试");
        }
        return this.baseMapper.selectById(userId);
    }

    @Override
    @Transactional
    public void changePassword(Long userId, ChangePasswordDTO dto) {
        User db = this.baseMapper.selectById(userId);
        if (db == null) {
            throw new BizException(401, "用户不存在");
        }
        if (!encoder.matches(dto.getOldPassword(), db.getPassword())) {
            throw new BizException("原密码不正确");
        }
        if (dto.getOldPassword().equals(dto.getNewPassword())) {
            throw new BizException("新密码不能与原密码相同");
        }
        int version = dto.getVersion() == null ? db.getVersion() : dto.getVersion();

        boolean ok = this.lambdaUpdate()
                .eq(User::getId, userId)
                .eq(User::getVersion, version)
                .set(User::getPassword, encoder.encode(dto.getNewPassword()))
                .setSql("version = version + 1")
                .update();

        if (!ok) {
            throw new BizException(409, "数据已被他人修改，请重新登录后再试");
        }
    }
}
