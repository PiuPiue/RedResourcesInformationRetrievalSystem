package edu.hrbeu.redresources;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
@MapperScan("edu.hrbeu.redresources.mapper")
public class RedResourcesApplication {

    public static void main(String[] args) {
        SpringApplication.run(RedResourcesApplication.class, args);
    }
}
