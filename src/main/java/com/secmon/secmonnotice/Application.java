package com.secmon.secmonnotice;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableTransactionManagement // 启用事务管理
@MapperScan({"com.secmon.secmonnotice.user.mapper",
        "com.secmon.secmonnotice.IpBlacklist.mapper",
        "com.secmon.secmonnotice.log.mapper",
        "com.secmon.secmonnotice.contact.mapper",
        "com.secmon.secmonnotice.notice.mapper",
        "com.secmon.secmonnotice.houseAddress.mapper",
        "com.secmon.secmonnotice.community.mapper"
})
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
        System.out.println("启动成功");
    }

}
