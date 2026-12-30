package com.fty.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class GuideFormDTO {

    /** 有 id 表示修改，没有表示新建 */
    private Long id;

    @NotNull(message = "请选择游戏")
    private Long newsId;

    @NotBlank(message = "标题不能为空")
    @Size(max = 120, message = "标题不能超过 120 字")
    private String title;

    @NotBlank(message = "正文不能为空")
    private String body;

    /** 乐观锁版本 */
    private Integer version;
}
