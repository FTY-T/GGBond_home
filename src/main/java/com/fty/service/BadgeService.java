package com.fty.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fty.entity.Badge;
import com.fty.entity.Comment;
import com.fty.entity.Guide;
import com.fty.entity.PlayRecord;
import com.fty.entity.UserBadge;
import com.fty.mapper.BadgeMapper;
import com.fty.mapper.UserBadgeMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 徽章：规则判定 + 发放记录。
 * 行为发生后调用 checkAndGrant，命中阈值且未发放过则发一枚。
 */
@Service
public class BadgeService extends ServiceImpl<BadgeMapper, Badge> {

    @Resource
    private UserBadgeMapper userBadgeMapper;
    @Resource
    private PlayRecordService recordService;
    @Resource
    private GuideService guideService;
    @Resource
    private CommentService commentService;

    /** 所有启用的规则 */
    public List<Badge> listEnabled() {
        return this.lambdaQuery().eq(Badge::getEnabled, 1).orderByAsc(Badge::getThreshold).list();
    }

    /** 我拿到的徽章 */
    public List<UserBadge> myBadges(Long userId) {
        return userBadgeMapper.selectList(
                new LambdaQueryWrapper<UserBadge>().eq(UserBadge::getUserId, userId));
    }

    /**
     * 行为发生后调用：检查该类型的所有规则，够阈值就发。
     * 返回本次新获得的徽章（前端可以弹提示）。
     */
    @Transactional
    public List<Badge> checkAndGrant(Long userId, int triggerType) {
        List<Badge> rules = this.lambdaQuery()
                .eq(Badge::getEnabled, 1)
                .eq(Badge::getTriggerType, triggerType)
                .list();
        if (rules.isEmpty()) {
            return Collections.emptyList();
        }

        long count = countByTrigger(userId, triggerType);
        List<Badge> granted = new ArrayList<>();
        for (Badge rule : rules) {
            if (count < rule.getThreshold()) {
                continue;
            }
            Long exists = userBadgeMapper.selectCount(
                    new LambdaQueryWrapper<UserBadge>()
                            .eq(UserBadge::getUserId, userId)
                            .eq(UserBadge::getBadgeId, rule.getId()));
            if (exists != null && exists > 0) {
                continue;
            }
            UserBadge ub = new UserBadge();
            ub.setUserId(userId);
            ub.setBadgeId(rule.getId());
            try {
                userBadgeMapper.insert(ub);
                granted.add(rule);
            } catch (Exception ignore) {
                // 并发下唯一索引冲突，说明已经发过了，忽略
            }
        }
        return granted;
    }

    /** 某种行为的累计次数 */
    public long countByTrigger(Long userId, int triggerType) {
        if (triggerType == 1) {
            return recordService.lambdaQuery().eq(PlayRecord::getUserId, userId).count();
        }
        if (triggerType == 2) {
            return guideService.lambdaQuery()
                    .eq(Guide::getUserId, userId)
                    .in(Guide::getAuditStatus, 1, 2)
                    .count();
        }
        if (triggerType == 3) {
            return commentService.lambdaQuery()
                    .eq(Comment::getUserId, userId)
                    .eq(Comment::getAuditStatus, 2)
                    .count();
        }
        return 0;
    }

    /** 徽章名称映射，给前端展示用 */
    public Map<Long, String> nameMap() {
        Map<Long, String> map = new HashMap<>();
        for (Badge b : this.list()) {
            map.put(b.getId(), b.getName());
        }
        return map;
    }

    // ==================== 后台 ====================

    @Transactional
    public Badge saveRule(Badge badge) {
        if (badge.getId() == null) {
            badge.setVersion(0);
            if (badge.getEnabled() == null) badge.setEnabled(1);
            this.save(badge);
        } else {
            Badge db = this.getById(badge.getId());
            if (db == null) throw new com.fty.common.BizException(404, "徽章不存在");
            int version = badge.getVersion() == null ? db.getVersion() : badge.getVersion();
            boolean ok = this.lambdaUpdate()
                    .eq(Badge::getId, badge.getId())
                    .eq(Badge::getVersion, version)
                    .set(Badge::getName, badge.getName())
                    .set(Badge::getIcon, badge.getIcon() == null ? db.getIcon() : badge.getIcon())
                    .set(Badge::getTriggerType, badge.getTriggerType())
                    .set(Badge::getThreshold, badge.getThreshold())
                    .set(Badge::getEnabled, badge.getEnabled() == null ? db.getEnabled() : badge.getEnabled())
                    .setSql("version = version + 1")
                    .update();
            if (!ok) throw new com.fty.common.BizException(409, "该徽章已被修改，请刷新后重试");
            badge = this.getById(badge.getId());
        }
        return badge;
    }
}
