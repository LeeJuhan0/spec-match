package com.specmatch.posting.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** 공고 수집 범위와 한 번에 적재할 상한, 추출 모델 */
@ConfigurationProperties("specmatch.posting")
public record PostingProperties(
        List<String> organizationTypes, String excludeTitlePattern, int maxPerRun, String extractModel) {}
