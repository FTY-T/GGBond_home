package com.fty.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fty.dto.NewsFormDTO;
import com.fty.entity.News;

public interface NewsService extends IService<News> {

    /**
     * 分页查询。
     *
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @param keyword  关键字（模糊匹配标题）
     * @param category 分类（精确）
     * @param status   状态；前台传 1 只看上架，后台传 null 看全部
     */
    IPage<News> page(int pageNum, int pageSize, String keyword, String category, Integer status);

    News detail(Long id);

    /** 新增，返回新 id */
    Long create(NewsFormDTO dto);

    /** 修改（乐观锁） */
    News update(NewsFormDTO dto);

    /** 上下架（乐观锁） */
    void changeStatus(Long id, Integer status, Integer version);

    void remove(Long id);
}
