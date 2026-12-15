package com.specmatch.support;

import com.specmatch.posting.repository.CertificateRepository;
import com.specmatch.posting.repository.PostingCatalog;
import com.specmatch.posting.repository.PostingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** 컨텍스트와 PostgreSQL 컨테이너를 공유하는 통합 테스트 기반, 수집과 수신은 끈다 */
@SpringBootTest(
        properties = {
            "specmatch.worker.enabled=false",
            "specmatch.collect.enabled=false",
            "spring.rabbitmq.host=localhost",
            "spring.rabbitmq.username=guest",
            "spring.rabbitmq.password=guest"
        })
@AutoConfigureMockMvc
public abstract class IntegrationTestSupport {

    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17");

    static {
        POSTGRES.start();
    }

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected PostingRepository postingRepository;

    @Autowired
    protected CertificateRepository certificateRepository;

    @Autowired
    protected PostingCatalog postingCatalog;

    /** 테스트마다 공고를 비움 */
    @BeforeEach
    void resetData() {
        postingRepository.deleteAll();
        certificateRepository.deleteAll();
        postingCatalog.evict();
    }
}
