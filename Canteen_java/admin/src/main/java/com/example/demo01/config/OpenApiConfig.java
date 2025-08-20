package com.example.demo01.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI 3 (Swagger 3) 配置类
 * 用于配置API文档的基本信息和安全认证
 * 
 * @author Admin
 * @since 2024-12-19
 */
@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "校园食堂管理系统 - 管理端API",
        description = "校园食堂管理系统管理端接口文档，包含员工管理、餐厅管理、窗口管理等功能",
        version = "1.0.0",
        contact = @Contact(
            name = "开发团队",
            email = "admin@canteen.com",
            url = "https://canteen.com"
        ),
        license = @License(
            name = "MIT License",
            url = "https://opensource.org/licenses/MIT"
        )
    ),
    servers = {
        @Server(url = "http://localhost:8080", description = "本地开发环境"),
        @Server(url = "https://api.canteen.com", description = "生产环境")
    }
)
public class OpenApiConfig {

    /**
     * 配置OpenAPI对象
     * 
     * @return OpenAPI对象
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
                .components(new Components()
                        .addSecuritySchemes("Bearer Authentication", createAPIKeyScheme()));
    }

    /**
     * 创建API Key安全认证方案
     * 
     * @return SecurityScheme对象
     */
    private SecurityScheme createAPIKeyScheme() {
        return new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .bearerFormat("JWT")
                .scheme("bearer")
                .description("请在请求头中添加JWT Token进行身份认证");
    }
} 