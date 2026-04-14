package com.hitel.board;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.hitel.board.mapper")
public class HitelBoardApplication {
    public static void main(String[] args) {
        SpringApplication.run(HitelBoardApplication.class, args);
    }
}
