package com.fty.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fty.dto.NewsFormDTO;
import com.fty.dto.Result;
import com.fty.entity.News;
import com.fty.service.NewsService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 后台资讯管理：/admin/news/**
 * 权限由 AdminInterceptor 校验（role = 1）。
 */
@RestController
@RequestMapping("/admin/news")
public class AdminNewsController {

    @Resource
    private NewsService newsService;

    /** 后台列表：能看到下架的数据 */
    @GetMapping("/list")
    public Result<IPage<News>> list(@RequestParam(defaultValue = "1") int pageNum,
                                    @RequestParam(defaultValue = "10") int pageSize,
                                    @RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) String category,
                                    @RequestParam(required = false) Integer status) {
        return Result.success(newsService.page(pageNum, pageSize, keyword, category, status));
    }

    @GetMapping("/{id}")
    public Result<News> detail(@PathVariable Long id) {
        return Result.success(newsService.detail(id));
    }

    @PostMapping
    public Result<Long> create(@Validated @RequestBody NewsFormDTO dto) {
        return Result.success("新增成功", newsService.create(dto));
    }

    @PutMapping
    public Result<News> update(@Validated @RequestBody NewsFormDTO dto) {
        return Result.success("修改成功", newsService.update(dto));
    }

    /** 上下架：PUT /admin/news/status/{id}?status=0&version=3 */
    @PutMapping("/status/{id}")
    public Result<Void> changeStatus(@PathVariable Long id,
                                     @RequestParam Integer status,
                                     @RequestParam(required = false) Integer version) {
        newsService.changeStatus(id, status, version);
        return Result.success(status == 1 ? "已上架" : "已下架", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        newsService.remove(id);
        return Result.success("已删除", null);
    }
}
