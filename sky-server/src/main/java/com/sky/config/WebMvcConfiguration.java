package com.sky.config;

import com.sky.interceptor.JwtTokenInterceptor;
import com.sky.interceptor.UserContextInterceptor;
import com.sky.json.JacksonObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.*;

import java.util.List;

@Configuration
@Slf4j
@RequiredArgsConstructor
public class WebMvcConfiguration implements WebMvcConfigurer {

    private final JwtTokenInterceptor jwtTokenInterceptor;
    private final UserContextInterceptor userContextInterceptor;



    /**
     * 注册拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        log.info("开始注册拦截器...");

        // 1. 注册JWT token验证拦截器
        registry.addInterceptor(jwtTokenInterceptor)
                .addPathPatterns("/admin/**")
                .addPathPatterns("/user/**")
                .excludePathPatterns(
                        "/admin/employee/login",
                        "/admin/employee/register",
                        "/user/user/login",
                        "/user/shop/status",
                        "/doc.html",
                        "/webjars/**",
                        "/swagger-resources/**",
                        "/v2/api-docs",
                        "/v3/api-docs",
                        "/swagger-ui.html",
                        "/swagger-ui/**"
                )
                .order(1);

        // 2. 注册用户上下文清理拦截器
        registry.addInterceptor(userContextInterceptor)
                .addPathPatterns("/**")
                .order(2);

        log.info("拦截器注册完成");
    }

    /**
     * 静态资源映射 - 主要是为Swagger UI提供资源访问
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        log.info("开始配置静态资源映射...");

        // Knife4j增强UI
        registry.addResourceHandler("doc.html")
                .addResourceLocations("classpath:/META-INF/resources/");

        // Swagger UI静态资源
        registry.addResourceHandler("/webjars/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/");

        // Swagger资源
        registry.addResourceHandler("/swagger-resources/**")
                .addResourceLocations("classpath:/META-INF/resources/");

        log.info("静态资源映射配置完成");
    }

    /**
     * 跨域配置
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        log.info("开始配置跨域...");

        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);

        log.info("跨域配置完成");
    }
    /**
     * 默认的消息转换器不好控制时间精度，所以使用自定义的转换器
     * 扩展消息转换器，将 Java 对象转换为 JSON（以及 JSON 转 Java 对象）
     * @param converters
     */
    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        log.info("扩展消息转换器...");
        //创建消息转换器对象
        MappingJackson2HttpMessageConverter messageConverter = new MappingJackson2HttpMessageConverter();
        //设置对象转换器，底层使用Jackson将Java对象转为json
        messageConverter.setObjectMapper(new JacksonObjectMapper());
        //将上面的消息转换器对象追加到mvc框架的转换器集合中
        converters.add(0, messageConverter);
    }
}
