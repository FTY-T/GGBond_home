package com.fty.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class CommentAddDTO {

    @NotNull(message = "缺少评论目标")
    private Integer targetType;   // 1 资讯 2 攻略

    @NotNull(message = "缺少评论目标")
    private Long targetId;

    @NotBlank(message = "评论内容不能为空")
    @Size(max = 1000, message = "评论不能超过 1000 字")
    private String content;
}
