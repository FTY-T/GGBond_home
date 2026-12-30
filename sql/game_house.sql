-- ============================================================
-- 游戏屋 · 完整数据库脚本
-- MySQL 8 / utf8mb4 / 库名 game_house
-- 执行方式：在 Navicat 里打开本文件直接运行
-- ============================================================
CREATE DATABASE IF NOT EXISTS `game_house` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `game_house`;

-- 旧结构先清掉（如果之前跑过 Bomb 的论坛表）
DROP TABLE IF EXISTS `forum_post_like`;
DROP TABLE IF EXISTS `forum_comment`;
DROP TABLE IF EXISTS `forum_post`;
DROP TABLE IF EXISTS `user_badge`;
DROP TABLE IF EXISTS `badge`;
DROP TABLE IF EXISTS `favorite`;
DROP TABLE IF EXISTS `comment`;
DROP TABLE IF EXISTS `guide`;
DROP TABLE IF EXISTS `record`;
DROP TABLE IF EXISTS `news`;
DROP TABLE IF EXISTS `user`;

-- ------------------------------------------------------------
-- 1. 用户
-- ------------------------------------------------------------
CREATE TABLE `user` (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  username   VARCHAR(32)  NOT NULL COMMENT '登录名',
  password   VARCHAR(100) NOT NULL COMMENT 'BCrypt',
  nickname   VARCHAR(32)  NOT NULL DEFAULT '',
  avatar     VARCHAR(255) NOT NULL DEFAULT '',
  email      VARCHAR(64)  NOT NULL DEFAULT '',
  role       TINYINT      NOT NULL DEFAULT 0 COMMENT '0玩家 1管理员',
  status     TINYINT      NOT NULL DEFAULT 1 COMMENT '0禁用 1正常',
  version    INT          NOT NULL DEFAULT 0 COMMENT '乐观锁',
  create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username)
) ENGINE=InnoDB COMMENT='用户表';

-- ------------------------------------------------------------
-- 2. 游戏资讯
-- ------------------------------------------------------------
CREATE TABLE `news` (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  title      VARCHAR(120) NOT NULL COMMENT '游戏名称',
  category   VARCHAR(32)  NOT NULL DEFAULT '' COMMENT '分类',
  cover      VARCHAR(255) NOT NULL DEFAULT '' COMMENT '封面',
  summary    VARCHAR(500) NOT NULL DEFAULT '' COMMENT '简介',
  store_url  VARCHAR(255) NOT NULL DEFAULT '' COMMENT '正版商店链接',
  status     TINYINT      NOT NULL DEFAULT 1 COMMENT '0下架 1上架',
  version    INT          NOT NULL DEFAULT 0,
  create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_category (category),
  KEY idx_title (title)
) ENGINE=InnoDB COMMENT='游戏资讯表';

-- ------------------------------------------------------------
-- 3. 打卡记录
-- ------------------------------------------------------------
CREATE TABLE `record` (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  user_id    BIGINT       NOT NULL,
  news_id    BIGINT       NOT NULL,
  content    VARCHAR(500) NOT NULL DEFAULT '' COMMENT '进度描述',
  shot       VARCHAR(255) NOT NULL DEFAULT '' COMMENT '截图',
  create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_user_news (user_id, news_id, create_time)
) ENGINE=InnoDB COMMENT='打卡记录';

-- ------------------------------------------------------------
-- 4. 攻略（草稿 + 待审 + 通过 + 驳回）
-- ------------------------------------------------------------
CREATE TABLE `guide` (
  id           BIGINT       NOT NULL AUTO_INCREMENT,
  user_id      BIGINT       NOT NULL,
  news_id      BIGINT       NOT NULL,
  title        VARCHAR(120) NOT NULL DEFAULT '',
  body         MEDIUMTEXT,
  audit_status TINYINT      NOT NULL DEFAULT 0 COMMENT '0草稿 1待审 2通过 3驳回',
  audit_remark VARCHAR(255) NOT NULL DEFAULT '',
  from_record  TINYINT      NOT NULL DEFAULT 0 COMMENT '1由打卡生成',
  version      INT          NOT NULL DEFAULT 0,
  create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_user (user_id),
  KEY idx_news (news_id),
  KEY idx_status (audit_status)
) ENGINE=InnoDB COMMENT='攻略表';

-- ------------------------------------------------------------
-- 5. 评论（带风险等级 + 审核状态）
-- ------------------------------------------------------------
CREATE TABLE `comment` (
  id           BIGINT        NOT NULL AUTO_INCREMENT,
  user_id      BIGINT        NOT NULL,
  target_type  TINYINT       NOT NULL COMMENT '1资讯 2攻略',
  target_id    BIGINT        NOT NULL,
  content      VARCHAR(1000) NOT NULL,
  risk_level   TINYINT       NOT NULL DEFAULT 0 COMMENT '0正常 1灰区 2违规',
  audit_status TINYINT       NOT NULL DEFAULT 1 COMMENT '1待审 2通过 3拦截',
  version      INT           NOT NULL DEFAULT 0,
  create_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_target (target_type, target_id),
  KEY idx_status (audit_status)
) ENGINE=InnoDB COMMENT='评论表';

-- ------------------------------------------------------------
-- 6. 收藏（多对多）
-- ------------------------------------------------------------
CREATE TABLE `favorite` (
  id          BIGINT   NOT NULL AUTO_INCREMENT,
  user_id     BIGINT   NOT NULL,
  guide_id    BIGINT   NOT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_guide (user_id, guide_id)
) ENGINE=InnoDB COMMENT='收藏表';

-- ------------------------------------------------------------
-- 7. 徽章规则 + 发放记录
-- ------------------------------------------------------------
CREATE TABLE `badge` (
  id           BIGINT      NOT NULL AUTO_INCREMENT,
  name         VARCHAR(32) NOT NULL,
  icon         VARCHAR(255) NOT NULL DEFAULT '',
  trigger_type TINYINT     NOT NULL COMMENT '1打卡 2投稿 3评论',
  threshold    INT         NOT NULL DEFAULT 1,
  enabled      TINYINT     NOT NULL DEFAULT 1,
  version      INT         NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
) ENGINE=InnoDB COMMENT='徽章规则';

CREATE TABLE `user_badge` (
  id          BIGINT   NOT NULL AUTO_INCREMENT,
  user_id     BIGINT   NOT NULL,
  badge_id    BIGINT   NOT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_badge (user_id, badge_id)
) ENGINE=InnoDB COMMENT='用户获得的徽章';

-- ------------------------------------------------------------
-- 初始数据：管理员由程序启动时自动创建，这里只放徽章规则和示例资讯
-- ------------------------------------------------------------
INSERT INTO `badge` (name, icon, trigger_type, threshold) VALUES
('初出茅庐', '', 1, 1),
('打卡达人', '', 1, 10),
('攻略新星', '', 2, 1),
('攻略老手', '', 2, 5),
('热评玩家', '', 3, 10);

INSERT INTO `news` (title, category, summary, store_url, status) VALUES
('原神', 'RPG', '开放世界冒险游戏，七国元素体系。', 'https://ys.mihoyo.com', 1),
('黑神话：悟空', 'ACT', '国产动作角色扮演，西游题材。', 'https://www.heishenhua.com', 1),
('星露谷物语', 'SIM', '像素风农场经营，节奏舒缓。', 'https://www.stardewvalley.net', 1);
