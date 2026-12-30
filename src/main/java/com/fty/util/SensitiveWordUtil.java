package com.fty.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 敏感词与风险分级（"柔性双层审核"的第一层）。
 *
 * 思路：
 *   强违规（人身攻击、广告、违法）→ 直接拦截，不进人工
 *   灰区（情绪词、争议词）      → 标记为待审，交给人工
 *   干净                        → 直接通过
 *
 * 这样人工只需要处理灰区，不必全量过一遍。
 */
public final class SensitiveWordUtil {

    /** 强违规：命中即拦截 */
    private static final List<String> BLOCK_WORDS = Arrays.asList(
            "傻逼", "煞笔", "脑残", "去死", "垃圾人", "狗东西",
            "加微信", "加QQ", "代练", "出售账号", "私聊交易", "刷单"
    );

    /** 灰区：命中进人工队列 */
    private static final List<String> REVIEW_WORDS = Arrays.asList(
            "垃圾", "废物", "坑人", "退钱", "骗", "辣鸡", "弱智", "滚"
    );

    public enum Risk {
        /** 0 正常，直接通过 */
        NORMAL(0, 2),
        /** 1 灰区，待人工审核 */
        GRAY(1, 1),
        /** 2 违规，直接拦截 */
        BLOCK(2, 3);

        public final int level;
        /** 对应的 comment.audit_status */
        public final int auditStatus;

        Risk(int level, int auditStatus) {
            this.level = level;
            this.auditStatus = auditStatus;
        }
    }

    private SensitiveWordUtil() {
    }

    /** 判定风险等级 */
    public static Risk check(String text) {
        if (text == null || text.trim().isEmpty()) {
            return Risk.NORMAL;
        }
        String lower = text.toLowerCase();
        for (String w : BLOCK_WORDS) {
            if (lower.contains(w)) return Risk.BLOCK;
        }
        for (String w : REVIEW_WORDS) {
            if (lower.contains(w)) return Risk.GRAY;
        }
        return Risk.NORMAL;
    }

    /** 命中强违规词时打码，返回用于展示的文本 */
    public static String mask(String text) {
        if (text == null || text.trim().isEmpty()) {
            return text;
        }
        String result = text;
        for (String w : BLOCK_WORDS) {
            StringBuilder stars = new StringBuilder();
            for (int i = 0; i < w.length(); i++) {
                stars.append('*');
            }
            result = result.replace(w, stars.toString());
        }
        return result;
    }

    /** 命中哪些强违规词（给后台审核看） */
    public static List<String> hitBlockWords(String text) {
        if (text == null || text.trim().isEmpty()) {
            return Collections.emptyList();
        }
        List<String> hits = new ArrayList<>();
        String lower = text.toLowerCase();
        for (String w : BLOCK_WORDS) {
            if (lower.contains(w)) {
                hits.add(w);
            }
        }
        return hits;
    }
}
