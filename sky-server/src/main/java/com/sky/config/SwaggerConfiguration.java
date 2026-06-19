package com.sky.config;

import com.github.xiaoymin.knife4j.spring.annotations.EnableKnife4j;
import com.sky.properties.JwtProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.ParameterBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.schema.ModelRef;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.service.Parameter;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import java.util.ArrayList;
import java.util.List;

@Configuration
@EnableSwagger2
@EnableKnife4j
@RequiredArgsConstructor
@ConditionalOnProperty(name = "knife4j.enable", havingValue = "true", matchIfMissing = true)
public class SwaggerConfiguration {

    private final JwtProperties jwtProperties;

    @Bean
    public Docket adminApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(adminApiInfo())
                .groupName("管理端接口")
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.sky.controller.admin"))
                .paths(PathSelectors.any())
                .build()
                .globalOperationParameters(getAdminGlobalParameters());
    }

    @Bean
    public Docket userApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(userApiInfo())
                .groupName("用户端接口")
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.sky.controller.user"))
                .paths(PathSelectors.any())
                .build()
                .globalOperationParameters(getUserGlobalParameters());
    }

    private ApiInfo adminApiInfo() {
        return new ApiInfoBuilder()
                .title("苍穹外卖项目接口文档")
                .description("苍穹外卖项目管理端接口文档")
                .version("1.0")
                .contact(new Contact("Sky Team", "", ""))
                .build();
    }

    private ApiInfo userApiInfo() {
        return new ApiInfoBuilder()
                .title("苍穹外卖项目接口文档")
                .description("苍穹外卖项目用户端接口文档")
                .version("1.0")
                .contact(new Contact("Sky Team", "", ""))
                .build();
    }

    private List<Parameter> getAdminGlobalParameters() {
        List<Parameter> parameters = new ArrayList<>();
        
        Parameter tokenParameter = new ParameterBuilder()
                .name(jwtProperties.getAdminTokenName())
                .description("管理员认证令牌")
                .modelRef(new ModelRef("string"))
                .parameterType("header")
                .required(false)
                .defaultValue("")
                .build();
        
        parameters.add(tokenParameter);
        return parameters;
    }

    private List<Parameter> getUserGlobalParameters() {
        List<Parameter> parameters = new ArrayList<>();
        
        Parameter tokenParameter = new ParameterBuilder()
                .name(jwtProperties.getUserTokenName())
                .description("用户认证令牌")
                .modelRef(new ModelRef("string"))
                .parameterType("header")
                .required(false)
                .defaultValue("")
                .build();
        
        parameters.add(tokenParameter);
        return parameters;
    }
}
