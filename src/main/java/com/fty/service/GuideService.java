package com.fty.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fty.common.BizException;
import com.fty.dto.GuideFormDTO;
import com.fty.entity.Guide;
import com.fty.entity.News;
import com.fty.entity.PlayRecord;
import com.fty.mapper.GuideMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class GuideService extends ServiceImpl<GuideMapper, Guide> {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyy.MM.dd");

    @Resource
    private PlayRecordService recordService;
    @Resource
    private NewsService newsService;

    // ==================== 草稿生成（核心） ====================

    /**
     * 由打卡记录生成攻略草稿。
     *
     * 步骤：取数（按时间正序） → 按自然日分段 → 套固定模板拼装。
     * 全程只用规则，不涉及任何模型。
     */
    @Transactional
    public Guide generateDraft(Long userId, Long newsId) {
        List<PlayRecord> records = recordService.listAsc(userId, newsId);
        if (records.size() < 2) {
            throw new BizException("至少要有 2 条打卡才能汇总成攻略，你还差 "
                    + (2 - records.size()) + " 条");
        }

        News news = newsService.getById(newsId);
        String gameName = news == null ? "未知游戏" : news.getTitle();

        // 按自然日分组（同一天的多条打卡合并成一段）
        Map<LocalDate, List<PlayRecord>> byDay = new LinkedHashMap<>();
        for (PlayRecord r : records) {
            LocalDate day = r.getCreateTime() == null
                    ? LocalDate.now()
                    : r.getCreateTime().toLocalDate();
            byDay.computeIfAbsent(day, k -> new ArrayList<>()).add(r);
        }

        StringBuilder body = new StringBuilder();
        for (Map.Entry<LocalDate, List<PlayRecord>> e : byDay.entrySet()) {
            body.append("【").append(e.getKey().format(DAY)).append("】\n");
            int shots = 0;
            for (PlayRecord r : e.getValue()) {
                if (r.getContent() != null && !r.getContent().trim().isEmpty()) {
                    body.append(r.getContent().trim()).append("\n");
                }
                if (r.getShot() != null && !r.getShot().trim().isEmpty()) {
                    shots++;
                }
            }
            if (shots > 0) {
                body.append("（共 ").append(shots).append(" 张截图）\n");
            }
            body.append("\n");
        }
        body.append("—\n总结与心得：（请补充）");

        LocalDate first = byDay.keySet().iterator().next();
        LocalDate last = null;
        for (LocalDate d : byDay.keySet()) last = d;

        Guide g = new Guide();
        g.setUserId(userId);
        g.setNewsId(newsId);
        g.setTitle(gameName + " 游玩记录｜" + first.format(DAY) + " - " + last.format(DAY));
        g.setBody(body.toString());
        g.setAuditStatus(0);
        g.setAuditRemark("");
        g.setFromRecord(1);
        g.setVersion(0);
        this.save(g);
        return g;
    }

    // ==================== 作者侧 ====================

    /** 新建或修改草稿（只能改自己的，且只能在草稿/驳回状态改） */
    @Transactional
    public Guide saveDraft(Long userId, GuideFormDTO dto) {
        if (dto.getId() == null) {
            Guide g = new Guide();
            g.setUserId(userId);
            g.setNewsId(dto.getNewsId());
            g.setTitle(dto.getTitle().trim());
            g.setBody(dto.getBody());
            g.setAuditStatus(0);
            g.setAuditRemark("");
            g.setFromRecord(0);
            g.setVersion(0);
            this.save(g);
            return g;
        }

        Guide db = this.getById(dto.getId());
        if (db == null) throw new BizException(404, "攻略不存在");
        if (!db.getUserId().equals(userId)) throw new BizException(403, "只能修改自己的攻略");
        if (db.getAuditStatus() == 1) throw new BizException("攻略正在审核中，暂不能修改");
        if (db.getAuditStatus() == 2) throw new BizException("攻略已发布，不能再修改");

        int version = dto.getVersion() == null ? db.getVersion() : dto.getVersion();
        boolean ok = this.lambdaUpdate()
                .eq(Guide::getId, dto.getId())
                .eq(Guide::getVersion, version)
                .set(Guide::getTitle, dto.getTitle().trim())
                .set(Guide::getBody, dto.getBody())
                .set(Guide::getAuditStatus, 0)
                .setSql("version = version + 1")
                .update();
        if (!ok) throw new BizException(409, "内容已被修改，请刷新后重试");
        return this.getById(dto.getId());
    }

    /** 提交审核：0 或 3 → 1 */
    @Transactional
    public void submit(Long userId, Long id) {
        Guide db = this.getById(id);
        if (db == null) throw new BizException(404, "攻略不存在");
        if (!db.getUserId().equals(userId)) throw new BizException(403, "只能提交自己的攻略");
        if (db.getAuditStatus() == 1) throw new BizException("已经在审核队列里了");
        if (db.getAuditStatus() == 2) throw new BizException("攻略已发布，无需重复提交");

        this.lambdaUpdate()
                .eq(Guide::getId, id)
                .set(Guide::getAuditStatus, 1)
                .setSql("version = version + 1")
                .update();
    }

    /** 删除草稿：只有本人、且只有草稿状态可以删 */
    @Transactional
    public void deleteDraft(Long userId, Long id) {
        Guide g = this.getById(id);
        if (g == null) throw new BizException(404, "攻略不存在");
        if (!g.getUserId().equals(userId)) throw new BizException(403, "只能删除自己的攻略");
        if (g.getAuditStatus() != 0) {
            throw new BizException("只有草稿可以删除，已提交审核的攻略不能删");
        }
        this.removeById(id);
    }

    public List<Guide> myGuides(Long userId) {
        return this.lambdaQuery()
                .eq(Guide::getUserId, userId)
                .orderByDesc(Guide::getId)
                .list();
    }

    /** 详情：作者本人或已通过的可以看 */
    public Guide detailForViewer(Long id, Long viewerId) {
        Guide g = this.getById(id);
        if (g == null) throw new BizException(404, "攻略不存在");
        boolean owner = viewerId != null && g.getUserId().equals(viewerId);
        if (!owner && (g.getAuditStatus() == null || g.getAuditStatus() != 2)) {
            throw new BizException(403, "攻略不存在或未通过审核");
        }
        return g;
    }

    // ==================== 公开列表 ====================

    public IPage<Guide> publicPage(int pageNum, int pageSize, Long newsId) {
        Page<Guide> page = new Page<>(Math.max(pageNum, 1), Math.min(Math.max(pageSize, 1), 50));
        return this.lambdaQuery()
                .eq(Guide::getAuditStatus, 2)
                .eq(newsId != null, Guide::getNewsId, newsId)
                .orderByDesc(Guide::getId)
                .page(page);
    }

    // ==================== 后台审核 ====================

    public IPage<Guide> auditPage(int pageNum, int pageSize, Integer status) {
        Page<Guide> page = new Page<>(Math.max(pageNum, 1), Math.min(Math.max(pageSize, 1), 50));
        return this.lambdaQuery()
                .eq(status != null, Guide::getAuditStatus, status)
                .orderByAsc(Guide::getId)
                .page(page);
    }

    /** 审核：通过 = 2，驳回 = 3 */
    @Transactional
    public void audit(Long id, boolean pass, String remark) {
        Guide g = this.getById(id);
        if (g == null) throw new BizException(404, "攻略不存在");
        if (g.getAuditStatus() != 1) throw new BizException("该攻略不在待审状态");

        this.lambdaUpdate()
                .eq(Guide::getId, id)
                .set(Guide::getAuditStatus, pass ? 2 : 3)
                .set(Guide::getAuditRemark, remark == null ? "" : remark)
                .setSql("version = version + 1")
                .update();
    }
}
