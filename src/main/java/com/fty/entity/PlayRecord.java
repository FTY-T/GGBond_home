package com.fty.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 打卡记录（表名 record）。
 * 类名用 PlayRecord 而不是 Record，避免和 java.lang.Record 混淆。
 */
@Data
@TableName("record")
public class PlayRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long newsId;
    /** 进度描述 */
    private String content;
    /** 截图地址 */
    private String shot;
    private LocalDateTime createTime;
}
