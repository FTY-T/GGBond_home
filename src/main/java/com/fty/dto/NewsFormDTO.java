package com.fty.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class NewsFormDTO {

    private Long id;

    @NotBlank(message = "游戏名称不能为空")
    @Size(max = 120, message = "游戏名称不能超过 120 字")
    private String title;

    @Size(max = 32)
    private String category;

    @Size(max = 255)
    private String cover;

    @Size(max = 500, message = "简介不能超过 500 字")
    private String summary;

    @Size(max = 255)
    private String storeUrl;

    /** 0 下架 1 上架 */
    private Integer status;

    /** 修改时必传，用于乐观锁 */
    private Integer version;
}
