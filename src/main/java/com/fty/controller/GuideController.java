package com.fty.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fty.common.BizException;
import com.fty.dto.GuideFormDTO;
import com.fty.dto.Result;
import com.fty.entity.Guide;
import com.fty.service.GuideService;
import com.fty.util.AuthUtil;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/guide")
public class GuideController {

    @Resource
    private GuideService guideService;
    @Resource
    private AuthUtil authUtil;
    @Resource
    private com.fty.service.BadgeService badgeService;

    /** 由打卡记录生成草稿（核心接口） */
    @PostMapping("/draft")
    public Result<Guide> generateDraft(@RequestParam Long newsId, HttpServletRequest request) {
        Long userId = requireLogin(request);
        return Result.success("草稿已生成，补充标题和总结后即可投稿",
                guideService.generateDraft(userId, newsId));
    }

    /** 新建或修改草稿 */
    @PostMapping
    public Result<Guide> save(@Validated @RequestBody GuideFormDTO dto, HttpServletRequest request) {
        Long userId = requireLogin(request);
        return Result.success("已保存", guideService.saveDraft(userId, dto));
    }

    /** 提交审核 */
    @PostMapping("/{id}/submit")
    public Result<java.util.Map<String, Object>> submit(@PathVariable Long id, HttpServletRequest request) {
        Long userId = requireLogin(request);
        guideService.submit(userId, id);
        // 投稿属于行为 2，可能触发徽章
        java.util.List<com.fty.entity.Badge> newBadges = badgeService.checkAndGrant(userId, 2);

        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("newBadges", newBadges);
        return Result.success("已提交审核", data);
    }

    /** 我的攻略（含草稿、驳回） */
    @GetMapping("/my")
    public Result<List<Guide>> my(HttpServletRequest request) {
        Long userId = requireLogin(request);
        return Result.success(guideService.myGuides(userId));
    }

    /** 攻略详情（作者本人或已通过；游客只能看已通过） */
    @GetMapping("/detail/{id}")
    public Result<Guide> detail(@PathVariable Long id, HttpServletRequest request) {
        return Result.success(guideService.detailForViewer(id, authUtil.getUserId(request)));
    }

    /** 公开列表：只看已通过 */
    @GetMapping("/list")
    public Result<IPage<Guide>> list(@RequestParam(defaultValue = "1") int pageNum,
                                     @RequestParam(defaultValue = "10") int pageSize,
                                     @RequestParam(required = false) Long newsId) {
        return Result.success(guideService.publicPage(pageNum, pageSize, newsId));
    }

    /** 删除草稿（仅本人、仅草稿状态） */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = requireLogin(request);
        guideService.deleteDraft(userId, id);
        return Result.success("草稿已删除", null);
    }

    private Long requireLogin(HttpServletRequest request) {
        Long userId = authUtil.getUserId(request);
        if (userId == null) throw new BizException(401, "请先登录");
        return userId;
    }
}
