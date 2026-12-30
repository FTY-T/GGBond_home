package com.fty.controller;

import com.fty.common.BizException;
import com.fty.dto.RecordAddDTO;
import com.fty.dto.Result;
import com.fty.entity.PlayRecord;
import com.fty.service.PlayRecordService;
import com.fty.util.AuthUtil;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/record")
public class RecordController {

    @Resource
    private PlayRecordService recordService;
    @Resource
    private AuthUtil authUtil;
    @Resource
    private com.fty.service.BadgeService badgeService;

    /** 打卡。返回本次新获得的徽章，前端据此弹提示 */
    @PostMapping
    public Result<Map<String, Object>> add(@Validated @RequestBody RecordAddDTO dto, HttpServletRequest request) {
        Long userId = requireLogin(request);
        PlayRecord saved = recordService.addRecord(userId, dto);
        // 打卡属于行为 1，可能触发徽章
        List<com.fty.entity.Badge> newBadges = badgeService.checkAndGrant(userId, 1);

        Map<String, Object> data = new HashMap<>();
        data.put("record", saved);
        data.put("newBadges", newBadges);
        return Result.success("打卡成功", data);
    }

    /** 我在某款游戏下的打卡列表 */
    @GetMapping("/my/{newsId}")
    public Result<Map<String, Object>> myByGame(@PathVariable Long newsId, HttpServletRequest request) {
        Long userId = requireLogin(request);
        Map<String, Object> data = new HashMap<>();
        data.put("list", recordService.listByGame(userId, newsId));
        data.put("count", recordService.countByGame(userId, newsId));
        data.put("todayDone", recordService.hasToday(userId, newsId));
        data.put("streak", recordService.streak(userId, newsId));
        return Result.success(data);
    }

    /** 我的时间线（全部游戏） */
    @GetMapping("/timeline")
    public Result<List<PlayRecord>> timeline(HttpServletRequest request) {
        Long userId = requireLogin(request);
        return Result.success(recordService.timeline(userId));
    }

    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id, HttpServletRequest request) {
        Long userId = requireLogin(request);
        recordService.removeOwn(userId, id);
        return Result.success("已删除", null);
    }

    private Long requireLogin(HttpServletRequest request) {
        Long userId = authUtil.getUserId(request);
        if (userId == null) throw new BizException(401, "请先登录");
        return userId;
    }
}
