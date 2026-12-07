package com.cmdadmin.common.config;

import com.alibaba.fastjson2.support.config.FastJsonConfig;
import com.alibaba.fastjson2.support.spring6.http.converter.FastJsonHttpMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;

import java.util.ArrayList;
import java.util.List;

/**
 * Fastjson2配置类
 * 用于配置Fastjson2作为Spring Boot的默认JSON处理器
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Configuration
public class Fastjson2Config {

    /**
     * 配置Fastjson2作为默认的JSON处理器
     *
     * @return FastJsonHttpMessageConverter实例
     */
    @Bean
    public FastJsonHttpMessageConverter fastJsonHttpMessageConverter() {
        // 创建Fastjson2消息转换器
        FastJsonHttpMessageConverter converter = new FastJsonHttpMessageConverter();
        
        // 配置Fastjson2的序列化规则
        FastJsonConfig fastJsonConfig = new FastJsonConfig();
        // 这里可以添加自定义的序列化配置，比如日期格式化、空值处理等
        
        converter.setFastJsonConfig(fastJsonConfig);
        
        // 配置支持的媒体类型
        List<MediaType> mediaTypes = new ArrayList<>();
        mediaTypes.add(MediaType.APPLICATION_JSON);
        mediaTypes.add(MediaType.APPLICATION_OCTET_STREAM);
        converter.setSupportedMediaTypes(mediaTypes);
        
        return converter;
    }
}
