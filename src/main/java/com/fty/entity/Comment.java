package com.fty.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评论。risk_level 由敏感词规则判定，audit_status 决定是否展示。
 * 1 待审 / 2 通过 / 3 拦截
 */
@Data
@TableName("comment")
public class Comment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    /** 1 资讯 2 攻略 */
    private Integer targetType;
    private Long targetId;
    private String content;
    /** 0 正常 1 灰区 2 违规 */
    private Integer riskLevel;
    /** 1 待审 2 通过 3 拦截 */
    private Integer auditStatus;
    private Integer version;
    private LocalDateTime createTime;
}
