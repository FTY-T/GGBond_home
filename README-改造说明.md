# Bomb 后端

游戏屋的后端服务。完整项目说明（功能、架构、接口约定、运行方式、后续计划）见根目录的 [README.md](../README.md)。

## 技术栈

- Java 8
- Spring Boot 2.7.16
- MyBatis-Plus 3.5.7
- MySQL 8
- JWT（jjwt）
- BCrypt 密码加密
- Lombok、Maven

## 本地运行

1. 初始化数据库：

   ```bash
   mysql -uroot -p < sql/game_house.sql
   ```

   可选：执行 `sql/seed_demo.sql` 写入演示数据（会清空资讯、打卡、攻略、评论、收藏和徽章发放记录）。

2. 修改 `src/main/resources/application.yml` 中的数据库账号密码。

3. 启动：

   ```bash
   mvn spring-boot:run
   ```

   或者在 IDEA 中运行 `com.fty.BombApplication`。默认端口 `8088`，首次启动会自动创建管理员 `admin / admin123`。

4. 运行接口验收：

   ```bash
   pwsh -File test/acceptance.ps1
   ```

   脚本包含 12 组共 56 个检查点，需要后端已启动、数据库已初始化。

## 后端结构

- `controller/`：REST 接口
- `service/`：业务逻辑、事务、状态流转、审核、徽章发放
- `mapper/`：MyBatis-Plus Mapper
- `entity/`：8 张数据库表对应的实体
- `dto/`：入参对象、统一返回 `Result`
- `interceptor/`：登录校验和管理员校验
- `config/`：Web、分页插件、管理员初始化、CORS
- `util/`：JWT、鉴权、敏感词
- `common/`：业务异常、全局异常处理
- `sql/`：建库脚本和演示数据
- `test/acceptance.ps1`：接口验收脚本

## 说明

- 徽章规则：后端接口在 `controller/AdminBadgeController.java`，前端管理页在 `GGBond/src/views/admin/BadgeManage.vue`。
- 当前评论审核使用 `util/SensitiveWordUtil.java` 中的词表规则，按强违规/灰区/正常分流，灰区进入人工审核。
- `application.yml` 中的数据库密码、`JwtTokenUtil` 中的密钥和 `AdminInitRunner` 中的默认管理员密码都是本地演示配置，公开部署前需要修改。
