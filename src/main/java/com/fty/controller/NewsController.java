package com.fty.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fty.dto.Result;
import com.fty.entity.News;
import com.fty.service.NewsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 前台资讯接口：游客可看（在拦截器白名单里）。
 * 只返回上架（status = 1）的数据。
 */
@RestController
@RequestMapping("/news")
public class NewsController {

    @Resource
    private NewsService newsService;

    /** 列表：分页 + 关键字模糊 + 分类筛选 */
    @GetMapping("/list")
    public Result<IPage<News>> list(@RequestParam(defaultValue = "1") int pageNum,
                                    @RequestParam(defaultValue = "10") int pageSize,
                                    @RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) String category) {
        return Result.success(newsService.page(pageNum, pageSize, keyword, category, 1));
    }

    /** 详情 */
    @GetMapping("/detail/{id}")
    public Result<News> detail(@PathVariable Long id) {
        News news = newsService.detail(id);
        if (news.getStatus() != null && news.getStatus() == 0) {
            return Result.error(404, "资讯已下架");
        }
        return Result.success(news);
    }
}
