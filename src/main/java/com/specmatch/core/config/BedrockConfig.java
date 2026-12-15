package com.specmatch.core.config;

import com.anthropic.bedrock.backends.BedrockBackend;
import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

/** Bedrock 으로 호출하는 Claude 클라이언트 등록 */
@Configuration
public class BedrockConfig {

    /** AWS 기본 자격 증명과 AWS_REGION 사용, 처음 쓸 때 생성 */
    @Lazy
    @Bean
    public AnthropicClient anthropicClient() {
        return AnthropicOkHttpClient.builder().backend(BedrockBackend.fromEnv()).build();
    }
}
