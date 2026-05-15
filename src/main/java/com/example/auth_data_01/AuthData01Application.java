package com.example.auth_data_01;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@MapperScan("com.example.auth_data_01.generator.mapper")
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class AuthData01Application {

    public static void main(String[] args) {
        SpringApplication.run(AuthData01Application.class, args);
    }

}
