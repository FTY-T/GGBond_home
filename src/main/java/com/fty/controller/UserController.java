package com.fty.controller;

import com.fty.common.BizException;
import com.fty.dto.ChangePasswordDTO;
import com.fty.dto.Result;
import com.fty.dto.UpdateProfileDTO;
import com.fty.dto.UserLoginDTO;
import com.fty.dto.UserRegisterDTO;
import com.fty.entity.User;
import com.fty.service.UserService;
import com.fty.util.AuthUtil;
import com.fty.util.JwtTokenUtil;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserService userService;
    @Resource
    private JwtTokenUtil jwtTokenUtil;
    @Resource
    private AuthUtil authUtil;

    /** 注册（白名单） */
    @PostMapping("/register")
    public Result<String> register(@Validated @RequestBody UserRegisterDTO dto) {
        userService.register(dto);
        return Result.success("注册成功，请前往登录", null);
    }

    /** 登录（白名单） */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Validated @RequestBody UserLoginDTO dto) {
        User user = userService.login(dto);
        if (user == null) {
            throw new BizException(400, "账号或密码错误");
        }
        String token = jwtTokenUtil.generateToken(user.getId().toString());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", toSafeUser(user));
        return Result.success("登录成功", data);
    }

    /** 当前登录用户 */
    @GetMapping("/me")
    public Result<Map<String, Object>> me(HttpServletRequest request) {
        Long userId = requireLogin(request);
        return Result.success(toSafeUser(userService.getById(userId)));
    }

    /** 修改资料 */
    @PutMapping("/profile")
    public Result<Map<String, Object>> updateProfile(@Validated @RequestBody UpdateProfileDTO dto,
                                                     HttpServletRequest request) {
        Long userId = requireLogin(request);
        return Result.success("资料已更新", toSafeUser(userService.updateProfile(userId, dto)));
    }

    /** 修改密码 */
    @PutMapping("/password")
    public Result<Void> changePassword(@Validated @RequestBody ChangePasswordDTO dto,
                                       HttpServletRequest request) {
        Long userId = requireLogin(request);
        userService.changePassword(userId, dto);
        return Result.success("密码已修改，请重新登录", null);
    }

    private Long requireLogin(HttpServletRequest request) {
        Long userId = authUtil.getUserId(request);
        if (userId == null) {
            throw new BizException(401, "请先登录");
        }
        return userId;
    }

    /** 返回给前端前去掉密码 */
    private Map<String, Object> toSafeUser(User u) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", u.getId());
        m.put("username", u.getUsername());
        m.put("nickname", u.getNickname());
        m.put("avatar", u.getAvatar());
        m.put("email", u.getEmail());
        m.put("role", u.getRole());
        m.put("version", u.getVersion());
        m.put("createTime", u.getCreateTime());
        return m;
    }
}
