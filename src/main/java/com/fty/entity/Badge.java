package com.fty.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 徽章规则。trigger_type：1 打卡 2 投稿 3 评论；threshold 为触发阈值。
 * 规则改动只改数据，不改代码——这是"可配置激励"的关键。
 */
@Data
@TableName("badge")
public class Badge {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String icon;
    private Integer triggerType;
    private Integer threshold;
    private Integer enabled;
    private Integer version;
}
