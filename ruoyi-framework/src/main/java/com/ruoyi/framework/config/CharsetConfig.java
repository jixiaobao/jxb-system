package com.ruoyi.framework.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 字符集配置类
 * 用于统一管理应用中的字符编码设置，解决中文乱码问题
 * 
 * @author system
 */
@Configuration
public class CharsetConfig implements WebMvcConfigurer {
    
    /**
     * 配置StringHttpMessageConverter使用UTF-8
     * 确保字符串响应正确编码
     */
    @Bean
    public StringHttpMessageConverter stringHttpMessageConverter() {
        return new StringHttpMessageConverter(StandardCharsets.UTF_8);
    }
    
    /**
     * 配置Jackson使用UTF-8
     * 确保JSON响应正确编码
     */
    @Bean
    public MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter(ObjectMapper objectMapper) {
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter(objectMapper);
        converter.setDefaultCharset(StandardCharsets.UTF_8);
        
        // 确保支持正确的媒体类型和编码
        List<MediaType> mediaTypes = new ArrayList<>();
        mediaTypes.add(new MediaType("application", "json", StandardCharsets.UTF_8));
        mediaTypes.add(new MediaType("application", "*+json", StandardCharsets.UTF_8));
        converter.setSupportedMediaTypes(mediaTypes);
        
        return converter;
    }
    
    /**
     * 配置消息转换器
     * 确保所有响应使用UTF-8编码
     */
    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        // 移除默认的StringHttpMessageConverter，避免编码冲突
        converters.removeIf(converter -> converter instanceof StringHttpMessageConverter);
        
        // 添加UTF-8编码的StringHttpMessageConverter
        StringHttpMessageConverter stringConverter = new StringHttpMessageConverter(StandardCharsets.UTF_8);
        stringConverter.setWriteAcceptCharset(false); // 重要：避免在Accept-Charset中添加ISO-8859-1
        
        // 将自定义的转换器添加到列表开头，确保优先级最高
        converters.add(0, stringConverter);
    }
}