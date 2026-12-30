package com.fty.controller;

import com.fty.dto.Result;
import com.fty.entity.Badge;
import com.fty.service.BadgeService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/** 后台徽章规则管理，/admin/** 已由 AdminInterceptor 校验 */
@RestController
@RequestMapping("/admin/badge")
public class AdminBadgeController {

    @Resource
    private BadgeService badgeService;

    @GetMapping("/list")
    public Result<List<Badge>> list() {
        return Result.success(badgeService.list());
    }

    @PostMapping
    public Result<Badge> create(@RequestBody Badge badge) {
        badge.setId(null);
        return Result.success("新增成功", badgeService.saveRule(badge));
    }

    @PutMapping
    public Result<Badge> update(@RequestBody Badge badge) {
        return Result.success("修改成功", badgeService.saveRule(badge));
    }

    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        badgeService.removeById(id);
        return Result.success("已删除", null);
    }
}
