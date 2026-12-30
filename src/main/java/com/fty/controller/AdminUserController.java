package com.fty.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fty.common.BizException;
import com.fty.dto.Result;
import com.fty.entity.User;
import com.fty.service.UserService;
import com.fty.util.AuthUtil;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户管理（管理员）。/admin/** 已由 AdminInterceptor 校验 role = 1。
 * 所有返回都不包含密码。
 */
@RestController
@RequestMapping("/admin/user")
public class AdminUserController {

    @Resource
    private UserService userService;
    @Resource
    private AuthUtil authUtil;

    /** 用户列表：支持按账号/昵称模糊搜索、按角色筛选 */
    @GetMapping("/list")
    public Result<Map<String, Object>> list(@RequestParam(defaultValue = "1") int pageNum,
                                            @RequestParam(defaultValue = "10") int pageSize,
                                            @RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) Integer role) {
        Page<User> page = new Page<>(Math.max(pageNum, 1), Math.min(Math.max(pageSize, 1), 50));

        LambdaQueryWrapper<User> w = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            String k = keyword.trim();
            w.and(q -> q.like(User::getUsername, k).or().like(User::getNickname, k));
        }
        if (role != null) {
            w.eq(User::getRole, role);
        }
        w.orderByDesc(User::getId);

        IPage<User> result = userService.page(page, w);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (User u : result.getRecords()) {
            rows.add(toSafe(u));
        }

        Map<String, Object> data = new HashMap<>();
        data.put("records", rows);
        data.put("total", result.getTotal());
        return Result.success(data);
    }

    /** 启用/禁用账号：PUT /admin/user/{id}/status?status=0&version=3 */
    @PutMapping("/{id}/status")
    public Result<Void> changeStatus(@PathVariable Long id,
                                     @RequestParam Integer status,
                                     @RequestParam(required = false) Integer version,
                                     HttpServletRequest request) {
        if (status != 0 && status != 1) {
            throw new BizException("状态只能是 0 或 1");
        }
        Long selfId = authUtil.getUserId(request);
        if (selfId != null && selfId.equals(id)) {
            throw new BizException("不能禁用或启用自己");
        }
        User db = userService.getById(id);
        if (db == null) throw new BizException(404, "用户不存在");

        int v = version == null ? db.getVersion() : version;
        boolean ok = userService.lambdaUpdate()
                .eq(User::getId, id)
                .eq(User::getVersion, v)
                .set(User::getStatus, status)
                .setSql("version = version + 1")
                .update();
        if (!ok) throw new BizException(409, "该用户已被修改，请刷新后重试");

        return Result.success(status == 1 ? "已启用" : "已禁用", null);
    }

    /** 调整角色：PUT /admin/user/{id}/role?role=0|1 */
    @PutMapping("/{id}/role")
    public Result<Void> changeRole(@PathVariable Long id,
                                   @RequestParam Integer role,
                                   @RequestParam(required = false) Integer version,
                                   HttpServletRequest request) {
        if (role != 0 && role != 1) {
            throw new BizException("角色只能是 0 或 1");
        }
        Long selfId = authUtil.getUserId(request);
        if (selfId != null && selfId.equals(id)) {
            throw new BizException("不能修改自己的角色");
        }
        User db = userService.getById(id);
        if (db == null) throw new BizException(404, "用户不存在");

        int v = version == null ? db.getVersion() : version;
        boolean ok = userService.lambdaUpdate()
                .eq(User::getId, id)
                .eq(User::getVersion, v)
                .set(User::getRole, role)
                .setSql("version = version + 1")
                .update();
        if (!ok) throw new BizException(409, "该用户已被修改，请刷新后重试");

        return Result.success(role == 1 ? "已设为管理员" : "已取消管理员", null);
    }

    private Map<String, Object> toSafe(User u) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", u.getId());
        m.put("username", u.getUsername());
        m.put("nickname", u.getNickname());
        m.put("avatar", u.getAvatar());
        m.put("email", u.getEmail());
        m.put("role", u.getRole());
        m.put("status", u.getStatus());
        m.put("version", u.getVersion());
        m.put("createTime", u.getCreateTime());
        return m;
    }
}
