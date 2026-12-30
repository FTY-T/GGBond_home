package com.fty.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fty.common.BizException;
import com.fty.dto.RecordAddDTO;
import com.fty.entity.PlayRecord;
import com.fty.mapper.PlayRecordMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PlayRecordService extends ServiceImpl<PlayRecordMapper, PlayRecord> {

    @Transactional
    public PlayRecord addRecord(Long userId, RecordAddDTO dto) {
        PlayRecord r = new PlayRecord();
        r.setUserId(userId);
        r.setNewsId(dto.getNewsId());
        r.setContent(dto.getContent().trim());
        r.setShot(dto.getShot() == null ? "" : dto.getShot());
        this.save(r);
        return r;
    }

    /** 我在某款游戏下的打卡，按时间倒序 */
    public List<PlayRecord> listByGame(Long userId, Long newsId) {
        return this.lambdaQuery()
                .eq(PlayRecord::getUserId, userId)
                .eq(PlayRecord::getNewsId, newsId)
                .orderByDesc(PlayRecord::getCreateTime)
                .list();
    }

    /** 我的全部打卡（时间线） */
    public List<PlayRecord> timeline(Long userId) {
        return this.lambdaQuery()
                .eq(PlayRecord::getUserId, userId)
                .orderByDesc(PlayRecord::getCreateTime)
                .list();
    }

    /** 今日是否已打卡（用于"今天已经打过卡"提示） */
    public boolean hasToday(Long userId, Long newsId) {
        LocalDate today = LocalDate.now();
        return this.lambdaQuery()
                .eq(PlayRecord::getUserId, userId)
                .eq(PlayRecord::getNewsId, newsId)
                .ge(PlayRecord::getCreateTime, today.atStartOfDay())
                .count() > 0;
    }

    /** 统计某款游戏下打了多少卡 */
    public long countByGame(Long userId, Long newsId) {
        return this.lambdaQuery()
                .eq(PlayRecord::getUserId, userId)
                .eq(PlayRecord::getNewsId, newsId)
                .count();
    }

    /**
     * 连续打卡天数：从今天（或昨天）往前数，遇到断档就停。
     * 今天还没打卡但昨天打了，仍算连续，避免早上起来显示"已中断"。
     */
    public int streak(Long userId, Long newsId) {
        List<PlayRecord> list = this.lambdaQuery()
                .eq(PlayRecord::getUserId, userId)
                .eq(PlayRecord::getNewsId, newsId)
                .list();
        if (list.isEmpty()) return 0;

        java.util.Set<LocalDate> days = new java.util.HashSet<>();
        for (PlayRecord r : list) {
            if (r.getCreateTime() != null) {
                days.add(r.getCreateTime().toLocalDate());
            }
        }

        LocalDate cursor = LocalDate.now();
        if (!days.contains(cursor)) {
            cursor = cursor.minusDays(1);
            if (!days.contains(cursor)) return 0;
        }
        int n = 0;
        while (days.contains(cursor)) {
            n++;
            cursor = cursor.minusDays(1);
        }
        return n;
    }

    @Transactional
    public void removeOwn(Long userId, Long id) {
        PlayRecord r = this.getById(id);
        if (r == null) {
            throw new BizException(404, "打卡记录不存在");
        }
        if (!r.getUserId().equals(userId)) {
            throw new BizException(403, "只能删除自己的打卡");
        }
        this.removeById(id);
    }

    /** 生成草稿用：按时间正序取该玩家在某游戏下的全部打卡 */
    public List<PlayRecord> listAsc(Long userId, Long newsId) {
        return this.lambdaQuery()
                .eq(PlayRecord::getUserId, userId)
                .eq(PlayRecord::getNewsId, newsId)
                .orderByAsc(PlayRecord::getCreateTime)
                .orderByAsc(PlayRecord::getId)
                .list();
    }

    /** 按用户分组统计（后台用） */
    public long countAll() {
        return this.count();
    }
}
