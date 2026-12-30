package com.fty.controller;

import com.fty.common.BizException;
import com.fty.dto.Result;
import com.fty.entity.Guide;
import com.fty.service.FavoriteService;
import com.fty.util.AuthUtil;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/favorite")
public class FavoriteController {

    @Resource
    private FavoriteService favoriteService;
    @Resource
    private AuthUtil authUtil;

    /** 收藏 / 取消收藏（同一个接口切换） */
    @PostMapping("/{guideId}")
    public Result<Map<String, Object>> toggle(@PathVariable Long guideId, HttpServletRequest request) {
        Long userId = requireLogin(request);
        boolean fav = favoriteService.toggle(userId, guideId);
        Map<String, Object> data = new HashMap<>();
        data.put("favorited", fav);
        data.put("count", favoriteService.countByGuide(guideId));
        return Result.success(fav ? "已收藏" : "已取消收藏", data);
    }

    /** 我的收藏列表 */
    @GetMapping("/my")
    public Result<List<Guide>> my(HttpServletRequest request) {
        Long userId = requireLogin(request);
        return Result.success(favoriteService.myFavorites(userId));
    }

    /** 查询是否已收藏 */
    @GetMapping("/check/{guideId}")
    public Result<Boolean> check(@PathVariable Long guideId, HttpServletRequest request) {
        Long userId = authUtil.getUserId(request);
        return Result.success(favoriteService.isFavorited(userId, guideId));
    }

    private Long requireLogin(HttpServletRequest request) {
        Long userId = authUtil.getUserId(request);
        if (userId == null) throw new BizException(401, "请先登录");
        return userId;
    }
}
