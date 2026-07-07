package com.recommend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

/**
 * 跨域配置
 * 通俗理解：前端(Vue)和后端(Spring Boot)跑在不同的端口上，
 * 浏览器默认禁止这种跨端口请求，这个配置就是告诉浏览器"允许"
 */
@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.addAllowedOriginPattern("*");  // 允许任何来源
        config.addAllowedHeader("*");          // 允许任何请求头
        config.addAllowedMethod("*");          // 允许任何请求方法(GET/POST等)
        config.setMaxAge(3600L);               // 预检请求缓存1小时

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return new CorsFilter(source);
    }
}
