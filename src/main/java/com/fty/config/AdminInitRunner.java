package com.fty.config;

import com.fty.entity.User;
import com.fty.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 启动时确保存在管理员账号，避免只能在数据库里手改 role。
 * 初始密码见下方常量，首次登录后请立即在「个人中心」修改。
 */
@Component
public class AdminInitRunner implements ApplicationRunner {

    /** 首次创建管理员时使用的初始密码（部署前请改掉） */
    private static final String DEFAULT_ADMIN_PASSWORD = "admin123";

    private static final Logger log = LoggerFactory.getLogger(AdminInitRunner.class);

    @Resource
    private UserService userService;

    @Override
    public void run(ApplicationArguments args) {
        User admin = userService.getByUsername("admin");
        if (admin != null) {
            if (admin.getRole() == null || admin.getRole() != 1) {
                userService.lambdaUpdate()
                        .eq(User::getId, admin.getId())
                        .set(User::getRole, 1)
                        .setSql("version = version + 1")
                        .update();
                log.info("已把 admin 提升为管理员");
            }
            return;
        }
        User u = new User();
        u.setUsername("admin");
        u.setNickname("管理员");
        u.setAvatar("");
        u.setEmail("");
        u.setRole(1);
        u.setStatus(1);
        u.setVersion(0);
        u.setPassword(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode(DEFAULT_ADMIN_PASSWORD));
        userService.save(u);
        log.info("已创建默认管理员：admin（初始密码见 AdminInitRunner，登录后请立即修改）");
    }
}
