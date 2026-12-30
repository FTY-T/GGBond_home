package com.fty.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 攻略。状态机：
 * 0 草稿（仅作者可见） → 1 待审 → 2 通过 / 3 驳回
 */
@Data
@TableName("guide")
public class Guide {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long newsId;
    private String title;
    private String body;
    /** 0 草稿 1 待审 2 通过 3 驳回 */
    private Integer auditStatus;
    private String auditRemark;
    /** 1 表示由打卡记录生成 */
    private Integer fromRecord;
    private Integer version;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
