package com.fty.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class RecordAddDTO {

    @NotNull(message = "请选择游戏")
    private Long newsId;

    @NotBlank(message = "请写一句进度描述")
    @Size(max = 500, message = "进度描述不能超过 500 字")
    private String content;

    @Size(max = 255)
    private String shot;
}
