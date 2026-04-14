package com.hitel.board;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.hitel.board.mapper")
@EnableScheduling
public class HitelBoardApplication {
    public static void main(String[] args) {
        SpringApplication.run(HitelBoardApplication.class, args);
    }
}
