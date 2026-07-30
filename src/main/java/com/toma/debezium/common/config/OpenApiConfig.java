package com.toma.debezium.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openApi() {
        Server localServer = new Server()
                .url("http://localhost:8081")
                .description("로컬 Spring Boot API 서버");

        Info info = new Info()
                .title("Kafka Debezium 테스트 API")
                .description("MySQL customers 테이블 변경과 Debezium CDC 이벤트 검증을 위한 API 문서입니다.")
                .version("v1");

        return new OpenAPI()
                .servers(List.of(localServer))
                .info(info);
    }
}