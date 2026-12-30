package com.fty.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fty.common.BizException;
import com.fty.dto.CommentAddDTO;
import com.fty.entity.Comment;
import com.fty.entity.User;
import com.fty.mapper.CommentMapper;
import com.fty.util.SensitiveWordUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CommentService extends ServiceImpl<CommentMapper, Comment> {

    @Resource
    private UserService userService;

    /**
     * 发评论：先过敏感词规则，再决定去向。
     * 这一步就是"双层审核"的第一层，人工只处理灰区。
     */
    @Transactional
    public Comment add(Long userId, CommentAddDTO dto) {
        SensitiveWordUtil.Risk risk = SensitiveWordUtil.check(dto.getContent());

        Comment c = new Comment();
        c.setUserId(userId);
        c.setTargetType(dto.getTargetType());
        c.setTargetId(dto.getTargetId());
        c.setContent(SensitiveWordUtil.mask(dto.getContent().trim()));
        c.setRiskLevel(risk.level);
        c.setAuditStatus(risk.auditStatus);
        c.setVersion(0);
        this.save(c);
        return c;
    }

    /** 公开列表：只返回审核通过的 */
    public List<Comment> listPublic(Integer targetType, Long targetId) {
        return this.lambdaQuery()
                .eq(Comment::getTargetType, targetType)
                .eq(Comment::getTargetId, targetId)
                .eq(Comment::getAuditStatus, 2)
                .orderByAsc(Comment::getId)
                .list();
    }

    /** 公开列表（带昵称），供前台展示 */
    public List<Map<String, Object>> listPublicWithNickname(Integer targetType, Long targetId) {
        List<Comment> list = listPublic(targetType, targetId);
        List<Map<String, Object>> out = new ArrayList<>();
        for (Comment c : list) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", c.getId());
            m.put("userId", c.getUserId());
            m.put("nickname", nicknameOf(c.getUserId()));
            m.put("content", c.getContent());
            m.put("createTime", c.getCreateTime());
            out.add(m);
        }
        return out;
    }

    private String nicknameOf(Long userId) {
        if (userId == null) return "匿名玩家";
        User u = userService.getById(userId);
        if (u == null) return "已注销用户";
        String nick = u.getNickname();
        if (nick == null || nick.trim().isEmpty()) {
            return u.getUsername();
        }
        return nick;
    }

    /** 后台：待审队列（默认 status=1 灰区） */
    public IPage<Comment> auditPage(int pageNum, int pageSize, Integer status) {
        Page<Comment> page = new Page<>(Math.max(pageNum, 1), Math.min(Math.max(pageSize, 1), 50));
        return this.lambdaQuery()
                .eq(status != null, Comment::getAuditStatus, status)
                .orderByAsc(Comment::getId)
                .page(page);
    }

    /** 人工裁决：1 待审 → 2 通过 / 3 拦截 */
    @Transactional
    public void audit(Long id, boolean pass) {
        Comment c = this.getById(id);
        if (c == null) throw new BizException(404, "评论不存在");
        if (c.getAuditStatus() != 1) {
            throw new BizException("该评论不在待审状态（当前：" + statusText(c.getAuditStatus()) + "）");
        }
        this.lambdaUpdate()
                .eq(Comment::getId, id)
                .set(Comment::getAuditStatus, pass ? 2 : 3)
                .setSql("version = version + 1")
                .update();
    }

    /** 已通过但被举报下架 */
    @Transactional
    public void takeDown(Long id) {
        Comment c = this.getById(id);
        if (c == null) throw new BizException(404, "评论不存在");
        this.lambdaUpdate()
                .eq(Comment::getId, id)
                .set(Comment::getAuditStatus, 3)
                .setSql("version = version + 1")
                .update();
    }

    public long countByUser(Long userId) {
        return this.lambdaQuery().eq(Comment::getUserId, userId).count();
    }

    private String statusText(Integer s) {
        if (s == null) return "未知";
        if (s == 1) return "待审";
        if (s == 2) return "已通过";
        if (s == 3) return "已拦截";
        return "未知";
    }
}
