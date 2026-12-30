-- ============================================================
-- 游戏屋 · 演示内容种子数据
-- 说明：清空 business 表并写入 8 款游戏、3 位演示作者、攻略与评论
-- 执行：在 Navicat 里运行，或 mysql -uroot -p < seed_demo.sql
-- 账号：admin/admin123，laozhang、aji、xiaolin 密码均为 123456
-- ============================================================
USE game_house;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE `user_badge`;
TRUNCATE TABLE `favorite`;
TRUNCATE TABLE `comment`;
TRUNCATE TABLE `guide`;
TRUNCATE TABLE `record`;
TRUNCATE TABLE `news`;
SET FOREIGN_KEY_CHECKS = 1;

-- ------------------------------------------------------------
-- 演示作者（id 101-103，密码统一 123456）
-- ------------------------------------------------------------
INSERT INTO `user` (id, username, password, nickname, avatar, email, role, status, version) VALUES
(101, 'laozhang', '$2a$10$yjn4r2u1Eo8VXwG0g342U.8Gn9XsHHl79W7fwSi7Glxc18Fv7TWaK', '老张',  '', 'laozhang@example.com', 0, 1, 0),
(102, 'aji',      '$2a$10$yjn4r2u1Eo8VXwG0g342U.8Gn9XsHHl79W7fwSi7Glxc18Fv7TWaK', '阿吉',  '', 'aji@example.com',      0, 1, 0),
(103, 'xiaolin',  '$2a$10$yjn4r2u1Eo8VXwG0g342U.8Gn9XsHHl79W7fwSi7Glxc18Fv7TWaK', '小林',  '', 'xiaolin@example.com',  0, 1, 0)
ON DUPLICATE KEY UPDATE nickname = VALUES(nickname);

-- ------------------------------------------------------------
-- 8 款游戏（cover 指向前端 public/covers 下的真实封面）
-- ------------------------------------------------------------
INSERT INTO `news` (title, category, cover, summary, store_url, status, version) VALUES
('巫师3：狂猎',      'RPG',  '/covers/witcher3.jpg',  '开放世界角色扮演，猎魔人杰洛特穿越南北，只为找回养女希里。', 'https://store.steampowered.com/app/292030',  1, 0),
('黑神话：悟空',      'ACT',  '/covers/wukong.jpg',    '国产动作角色扮演，西游题材。棍法、变化与妖王的正面交锋。',     'https://store.steampowered.com/app/2358720', 1, 0),
('艾尔登法环',        'ARPG', '/covers/eldenring.jpg', '宫崎英高的开放世界魂系作品，在交界地一路走到黄金树下。',       'https://store.steampowered.com/app/1245620', 1, 0),
('星露谷物语',        'SIM',  '/covers/stardew.jpg',  '像素风农场经营，种田、钓鱼、下矿、结婚，节奏舒缓。',           'https://store.steampowered.com/app/413150',  1, 0),
('空洞骑士',          'ACT',  '/covers/hollow.jpg',   '手绘风银河城，探索圣巢的昆虫王国，难度硬核。',                 'https://store.steampowered.com/app/367520',  1, 0),
('赛博朋克2077',      'RPG',  '/covers/cyberpunk.jpg','夜之城的未来都市，义体改造、帮派火并与大公司的阴谋。',         'https://store.steampowered.com/app/1091500', 1, 0),
('双人成行',          'AVG',  '/covers/itTakesTwo.jpg','必须两个人才能通关的平台跳跃，关卡设计堪称教科书。',         'https://store.steampowered.com/app/1426210', 1, 0),
('只狼：影逝二度',    'ACT',  '/covers/sekiro.jpg',   '忍者动作游戏，弹刀与忍杀的节奏对决，容错率极低。',             'https://store.steampowered.com/app/814380',  1, 0);

-- ------------------------------------------------------------
-- 打卡记录（老张刷悟空与法环，阿吉种田，小林死磕空洞骑士）
-- ------------------------------------------------------------
INSERT INTO `record` (user_id, news_id, content, shot, create_time) VALUES
(101, 2, '开局被第一个头目教育了三次，主要是没看懂它的抬手动作。', '', NOW() - INTERVAL 9 DAY),
(101, 2, '摸清出招规律之后一把过，关键是要留一点体力翻滚。',       '', NOW() - INTERVAL 8 DAY),
(101, 2, '第二章的狼妖卡了两小时，最后靠变身在硬直里打输出。',     '', NOW() - INTERVAL 6 DAY),
(101, 3, '出门先被巡逻骑士追着砍，建议新手直接绕。',               '', NOW() - INTERVAL 20 DAY),
(101, 3, '拿到马之后地图一下子打开了，跑图效率翻倍。',             '', NOW() - INTERVAL 18 DAY),
(101, 3, '打了三天终于过了碎星，说到底是别贪刀。',                 '', NOW() - INTERVAL 15 DAY),
(102, 4, '春天第一周种了防风草和土豆，钱不够买草莓种子。',         '', NOW() - INTERVAL 7 DAY),
(102, 4, '第二天挖矿挖到铜矿，终于把锄头升级了。',                 '', NOW() - INTERVAL 6 DAY),
(102, 4, '夏天开始养猪，每天摸一遍猪能捡松露，比种地赚。',         '', NOW() - INTERVAL 3 DAY),
(103, 5, '十字路口那个小怪就能教育新人，先练翻滚。',               '', NOW() - INTERVAL 5 DAY),
(103, 5, '拿到螳螂爪之后回头才能进的地方一下子变多了。',           '', NOW() - INTERVAL 4 DAY),
(103, 8, '第一次打蝴蝶夫人被弹刀弹到怀疑人生。',                   '', NOW() - INTERVAL 2 DAY);

-- ------------------------------------------------------------
-- 攻略（1-3 已发布，4 待审，5 草稿，6 已驳回）
-- ------------------------------------------------------------
INSERT INTO `guide` (user_id, news_id, title, body, audit_status, audit_remark, from_record, version) VALUES
(101, 2, '黑神话：悟空 前期三条实用心得', '【2026.10.20】\n开局被第一个头目教育了三次，主要是没看懂它的抬手动作。\n摸清出招规律之后一把过，关键是要留一点体力翻滚。\n（共 1 张截图）\n\n【2026.10.22】\n第二章的狼妖卡了两小时，最后靠变身在硬直里打输出。\n\n—\n总结与心得：贪刀必死。这个游戏里体力条就是命，输出窗口只在你确认对方硬直之后。另外三连棍的后两段可以用闪避取消，别硬吃。', 2, '', 1, 2),
(101, 3, '艾尔登法环 新手跑图顺序建议', '【2026.10.10】\n出门先被巡逻骑士追着砍，建议新手直接绕。\n拿到马之后地图一下子打开了，跑图效率翻倍。\n\n【2026.10.15】\n打了三天终于过了碎星，说到底是别贪刀。\n\n—\n总结与心得：先去拿灵马，再沿路捡赐福，别一上来就打骑士。等级不够的情况下，绕路是技术的一部分。', 2, '', 1, 2),
(102, 4, '星露谷物语 第一年种田小结', '【2026.10.14】\n春天第一周种了防风草和土豆，钱不够买草莓种子。\n第二天挖矿挖到铜矿，终于把锄头升级了。\n\n【2026.10.18】\n夏天开始养猪，每天摸一遍猪能捡松露，比种地赚。\n\n—\n总结与心得：第一年别急着买动物，先把工具升满、把矿下到 40 层。蜂蜜和松露的收益比种地稳。', 2, '', 1, 2),
(103, 5, '空洞骑士 苦痛之路前的准备', '目前打到螳螂领主，先把这几条记下来：\n一、二段跳之前别急着进深渊，回头能拿的东西不少；\n二、护符槽优先堆生命和灵魂；\n三、卡关就去打一打小怪攒吉欧，别死磕。', 1, '', 0, 1),
(103, 8, '只狼 弹刀手感的练习方法', '草稿：\n还在练，先记一句——不要听声音，看武器抬到最高的那一帧就开始按。', 0, '', 0, 0),
(102, 7, '双人成行 情侣通关避坑指南', '这游戏真的一点都不适合情侣玩，建议分手。', 3, '内容存在不当引导，请修改后重新提交', 0, 1);

-- ------------------------------------------------------------
-- 评论（正常 / 灰区 / 已拦截 三种状态都要有）
-- ------------------------------------------------------------
INSERT INTO `comment` (user_id, target_type, target_id, content, risk_level, audit_status, version, create_time) VALUES
(102, 2, 1, '体力条就是命这句太对了，我一开始也是贪刀死的。',   0, 2, 0, NOW() - INTERVAL 8 DAY),
(103, 2, 1, '狼妖那关我卡了更久，最后还是靠拉扯过的。',         0, 2, 0, NOW() - INTERVAL 7 DAY),
(102, 2, 1, '请问变身在哪个键位，一直没试过。',                   0, 2, 0, NOW() - INTERVAL 6 DAY),
(101, 2, 2, '灵马位置说得很清楚，已收藏。',                       0, 2, 0, NOW() - INTERVAL 9 DAY),
(103, 2, 2, '绕路是技术的一部分，这句话建议加粗。',               0, 2, 0, NOW() - INTERVAL 8 DAY),
(103, 2, 3, '第一年确实不该买动物，饲料钱都回不来。',             0, 2, 0, NOW() - INTERVAL 5 DAY),
(101, 2, 3, '松露流我试过，秋天收益确实高。',                     0, 2, 0, NOW() - INTERVAL 4 DAY),
(102, 2, 3, '这游戏后期太肝了，天天被时间追着跑。',               0, 2, 0, NOW() - INTERVAL 3 DAY),
(101, 2, 1, '这关卡设计得挺坑人，纯粹为难受玩家。',               1, 1, 0, NOW() - INTERVAL 2 DAY),
(103, 2, 2, '说实话这个平衡性有点垃圾，后期全靠堆怪。',           1, 1, 0, NOW() - INTERVAL 1 DAY),
(102, 2, 6, '这种攻略就是骗小白的吧，一点干货没有。',             1, 1, 0, NOW() - INTERVAL 1 DAY),
(999, 2, 1, '加微信代练，价格便宜，傻逼才自己打。',               2, 3, 0, NOW() - INTERVAL 12 HOUR);

-- ------------------------------------------------------------
-- 收藏
-- ------------------------------------------------------------
INSERT INTO `favorite` (user_id, guide_id, create_time) VALUES
(102, 1, NOW() - INTERVAL 8 DAY),
(103, 1, NOW() - INTERVAL 7 DAY),
(101, 2, NOW() - INTERVAL 9 DAY),
(103, 3, NOW() - INTERVAL 5 DAY),
(101, 3, NOW() - INTERVAL 4 DAY);

-- ------------------------------------------------------------
-- 徽章发放
-- ------------------------------------------------------------
INSERT INTO `user_badge` (user_id, badge_id, create_time) VALUES
(101, 1, NOW() - INTERVAL 9 DAY),
(101, 3, NOW() - INTERVAL 8 DAY),
(102, 1, NOW() - INTERVAL 7 DAY),
(102, 3, NOW() - INTERVAL 6 DAY),
(103, 1, NOW() - INTERVAL 5 DAY),
(103, 3, NOW() - INTERVAL 4 DAY);

-- ------------------------------------------------------------
-- 校验
-- ------------------------------------------------------------
SELECT 'news' AS t, COUNT(*) AS n FROM news
UNION ALL SELECT 'guide', COUNT(*) FROM guide
UNION ALL SELECT 'comment', COUNT(*) FROM comment
UNION ALL SELECT 'record', COUNT(*) FROM record
UNION ALL SELECT 'favorite', COUNT(*) FROM favorite
UNION ALL SELECT 'user_badge', COUNT(*) FROM user_badge;
