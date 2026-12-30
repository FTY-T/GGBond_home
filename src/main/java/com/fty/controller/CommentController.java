package com.fty.controller;

import com.fty.common.BizException;
import com.fty.dto.CommentAddDTO;
import com.fty.dto.Result;
import com.fty.entity.Comment;
import com.fty.service.CommentService;
import com.fty.util.AuthUtil;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/comment")
public class CommentController {

    @Resource
    private CommentService commentService;
    @Resource
    private AuthUtil authUtil;
    @Resource
    private com.fty.service.BadgeService badgeService;

    /**
     * 发评论。返回结果里带 auditStatus，前端据此提示：
     * 2 已通过 / 1 审核中 / 3 已拦截
     */
    @PostMapping
    public Result<java.util.Map<String, Object>> add(@Validated @RequestBody CommentAddDTO dto,
                                                     HttpServletRequest request) {
        Long userId = requireLogin(request);
        Comment c = commentService.add(userId, dto);
        if (c.getAuditStatus() == 3) {
            return Result.error(400, "评论含违规内容，已拦截");
        }

        java.util.List<com.fty.entity.Badge> newBadges = new java.util.ArrayList<>();
        String msg;
        if (c.getAuditStatus() == 1) {
            msg = "评论已提交，等待人工审核后展示";
        } else {
            // 直接通过的才算一次有效评论，可能触发徽章
            newBadges = badgeService.checkAndGrant(userId, 3);
            msg = "评论成功";
        }

        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("comment", c);
        data.put("newBadges", newBadges);
        return Result.success(msg, data);
    }

    /** 某个目标下的评论（只返回审核通过的，并带发布人昵称） */
    @GetMapping("/list")
    public Result<List<java.util.Map<String, Object>>> list(@RequestParam Integer targetType,
                                                            @RequestParam Long targetId) {
        return Result.success(commentService.listPublicWithNickname(targetType, targetId));
    }

    private Long requireLogin(HttpServletRequest request) {
        Long userId = authUtil.getUserId(request);
        if (userId == null) throw new BizException(401, "请先登录");
        return userId;
    }
}
