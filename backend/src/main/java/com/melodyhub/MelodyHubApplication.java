package com.melodyhub;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.melodyhub.mapper")
public class MelodyHubApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(MelodyHubApplication.class, args);
        System.out.println("🎵 MelodyHub Backend Started Successfully!");
    }
}
