package com.fty.controller;

import com.fty.dto.Result;
import com.fty.entity.Badge;
import com.fty.entity.UserBadge;
import com.fty.service.BadgeService;
import com.fty.util.AuthUtil;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/badge")
public class BadgeController {

    @Resource
    private BadgeService badgeService;
    @Resource
    private AuthUtil authUtil;

    /** 全部徽章规则 + 我是否已获得（未登录也能看规则） */
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list(HttpServletRequest request) {
        Long userId = authUtil.getUserId(request);

        Set<Long> mine = new HashSet<>();
        if (userId != null) {
            for (UserBadge ub : badgeService.myBadges(userId)) {
                mine.add(ub.getBadgeId());
            }
        }

        List<Map<String, Object>> data = new ArrayList<>();
        for (Badge b : badgeService.listEnabled()) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", b.getId());
            m.put("name", b.getName());
            m.put("icon", b.getIcon());
            m.put("triggerType", b.getTriggerType());
            m.put("threshold", b.getThreshold());
            m.put("owned", mine.contains(b.getId()));
            data.add(m);
        }
        return Result.success(data);
    }

    /** 我获得的徽章数量 */
    @GetMapping("/my")
    public Result<List<UserBadge>> my(HttpServletRequest request) {
        Long userId = authUtil.getUserId(request);
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        return Result.success(badgeService.myBadges(userId));
    }
}
