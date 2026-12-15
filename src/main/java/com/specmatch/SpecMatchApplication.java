package com.specmatch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/** 공기업 채용 공고 정량 스펙 매칭 서버 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class SpecMatchApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpecMatchApplication.class, args);
    }
}
