package com.fty.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fty.common.BizException;
import com.fty.entity.Favorite;
import com.fty.entity.Guide;
import com.fty.mapper.FavoriteMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
public class FavoriteService extends ServiceImpl<FavoriteMapper, Favorite> {

    @Resource
    private GuideService guideService;

    /** 收藏 / 取消收藏，返回 true 表示当前已收藏 */
    @Transactional
    public boolean toggle(Long userId, Long guideId) {
        Guide g = guideService.getById(guideId);
        if (g == null) throw new BizException(404, "攻略不存在");
        if (g.getAuditStatus() == null || g.getAuditStatus() != 2) {
            throw new BizException("只能收藏已通过审核的攻略");
        }

        Long exists = this.lambdaQuery()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getGuideId, guideId)
                .count();
        if (exists != null && exists > 0) {
            this.lambdaUpdate()
                    .eq(Favorite::getUserId, userId)
                    .eq(Favorite::getGuideId, guideId)
                    .remove();
            return false;
        }
        Favorite f = new Favorite();
        f.setUserId(userId);
        f.setGuideId(guideId);
        try {
            this.save(f);
        } catch (Exception e) {
            // 并发重复收藏被唯一索引挡住，视为已收藏
            return true;
        }
        return true;
    }

    public boolean isFavorited(Long userId, Long guideId) {
        if (userId == null) return false;
        Long n = this.lambdaQuery()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getGuideId, guideId)
                .count();
        return n != null && n > 0;
    }

    /** 我的收藏（带攻略内容） */
    public List<Guide> myFavorites(Long userId) {
        List<Favorite> fs = this.lambdaQuery()
                .eq(Favorite::getUserId, userId)
                .orderByDesc(Favorite::getId)
                .list();
        List<Guide> result = new ArrayList<>();
        for (Favorite f : fs) {
            Guide g = guideService.getById(f.getGuideId());
            if (g != null) {
                result.add(g);
            }
        }
        return result;
    }

    public long countByGuide(Long guideId) {
        return this.lambdaQuery().eq(Favorite::getGuideId, guideId).count();
    }
}
