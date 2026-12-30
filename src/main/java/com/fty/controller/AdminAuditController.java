package com.fty.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fty.dto.Result;
import com.fty.entity.Guide;
import com.fty.service.GuideService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 后台审核。整个 /admin/** 已由 AdminInterceptor 校验 role = 1。
 */
@RestController
@RequestMapping("/admin")
public class AdminAuditController {

    @Resource
    private GuideService guideService;

    /** 待审列表，默认只看待审（status=1） */
    @GetMapping("/guide/list")
    public Result<IPage<Guide>> list(@RequestParam(defaultValue = "1") int pageNum,
                                     @RequestParam(defaultValue = "10") int pageSize,
                                     @RequestParam(required = false) Integer status) {
        return Result.success(guideService.auditPage(pageNum, pageSize, status == null ? 1 : status));
    }

    /** 通过：POST /admin/guide/{id}/pass */
    @PostMapping("/guide/{id}/pass")
    public Result<Void> pass(@PathVariable Long id,
                             @RequestParam(required = false) String remark) {
        guideService.audit(id, true, remark);
        return Result.success("已通过", null);
    }

    /** 驳回：POST /admin/guide/{id}/reject?remark=xxx */
    @PostMapping("/guide/{id}/reject")
    public Result<Void> reject(@PathVariable Long id,
                               @RequestParam(required = false) String remark) {
        guideService.audit(id, false, remark);
        return Result.success("已驳回", null);
    }

    // ==================== 评论审核（双层审核的第二层） ====================

    @Resource
    private com.fty.service.CommentService commentService;

    /** 待审评论队列，默认 status=1 */
    @GetMapping("/comment/list")
    public Result<IPage<com.fty.entity.Comment>> commentList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer status) {
        return Result.success(commentService.auditPage(pageNum, pageSize, status == null ? 1 : status));
    }

    @PostMapping("/comment/{id}/pass")
    public Result<Void> commentPass(@PathVariable Long id) {
        commentService.audit(id, true);
        return Result.success("已放行", null);
    }

    @PostMapping("/comment/{id}/reject")
    public Result<Void> commentReject(@PathVariable Long id) {
        commentService.audit(id, false);
        return Result.success("已拦截", null);
    }
}
