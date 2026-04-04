package com.bidding.user;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 用户中心服务启动类
 */
@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.bidding.user.mapper")
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
        System.out.println("========================================");
        System.out.println("   用户中心服务启动成功！");
        System.out.println("   Swagger UI: http://localhost:8081/swagger-ui.html");
        System.out.println("========================================");
    }
}
