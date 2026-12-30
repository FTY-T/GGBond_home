package com.fty.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fty.common.BizException;
import com.fty.dto.NewsFormDTO;
import com.fty.entity.News;
import com.fty.mapper.NewsMapper;
import com.fty.service.NewsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class NewsServiceImpl extends ServiceImpl<NewsMapper, News> implements NewsService {

    @Override
    public IPage<News> page(int pageNum, int pageSize, String keyword, String category, Integer status) {
        Page<News> page = new Page<>(Math.max(pageNum, 1), Math.min(Math.max(pageSize, 1), 50));

        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(News::getTitle, keyword.trim());
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(News::getCategory, category.trim());
        }
        if (status != null) {
            wrapper.eq(News::getStatus, status);
        }
        wrapper.orderByDesc(News::getId);
        return this.page(page, wrapper);
    }

    @Override
    public News detail(Long id) {
        News news = this.getById(id);
        if (news == null) {
            throw new BizException(404, "资讯不存在或已下架");
        }
        return news;
    }

    @Override
    @Transactional
    public Long create(NewsFormDTO dto) {
        News news = new News();
        news.setTitle(dto.getTitle().trim());
        news.setCategory(dto.getCategory() == null ? "" : dto.getCategory());
        news.setCover(dto.getCover() == null ? "" : dto.getCover());
        news.setSummary(dto.getSummary() == null ? "" : dto.getSummary());
        news.setStoreUrl(dto.getStoreUrl() == null ? "" : dto.getStoreUrl());
        news.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        news.setVersion(0);
        this.save(news);
        return news.getId();
    }

    @Override
    @Transactional
    public News update(NewsFormDTO dto) {
        if (dto.getId() == null) {
            throw new BizException("缺少资讯 id");
        }
        News db = this.getById(dto.getId());
        if (db == null) {
            throw new BizException(404, "资讯不存在");
        }
        int version = dto.getVersion() == null ? db.getVersion() : dto.getVersion();

        boolean ok = this.lambdaUpdate()
                .eq(News::getId, dto.getId())
                .eq(News::getVersion, version)
                .set(News::getTitle, dto.getTitle().trim())
                .set(News::getCategory, dto.getCategory() == null ? db.getCategory() : dto.getCategory())
                .set(News::getCover, dto.getCover() == null ? db.getCover() : dto.getCover())
                .set(News::getSummary, dto.getSummary() == null ? db.getSummary() : dto.getSummary())
                .set(News::getStoreUrl, dto.getStoreUrl() == null ? db.getStoreUrl() : dto.getStoreUrl())
                .set(News::getStatus, dto.getStatus() == null ? db.getStatus() : dto.getStatus())
                .setSql("version = version + 1")
                .update();

        if (!ok) {
            throw new BizException(409, "该资讯已被他人修改，请刷新后重试");
        }
        return this.getById(dto.getId());
    }

    @Override
    @Transactional
    public void changeStatus(Long id, Integer status, Integer version) {
        News db = this.getById(id);
        if (db == null) {
            throw new BizException(404, "资讯不存在");
        }
        int v = version == null ? db.getVersion() : version;
        boolean ok = this.lambdaUpdate()
                .eq(News::getId, id)
                .eq(News::getVersion, v)
                .set(News::getStatus, status)
                .setSql("version = version + 1")
                .update();
        if (!ok) {
            throw new BizException(409, "该资讯已被他人修改，请刷新后重试");
        }
    }

    @Override
    @Transactional
    public void remove(Long id) {
        if (this.getById(id) == null) {
            throw new BizException(404, "资讯不存在");
        }
        this.removeById(id);
    }
}
