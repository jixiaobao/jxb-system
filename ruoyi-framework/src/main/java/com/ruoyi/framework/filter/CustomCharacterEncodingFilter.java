package com.ruoyi.framework.filter;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import org.springframework.stereotype.Component;

/**
 * 自定义字符集过滤器
 * 确保所有请求和响应都使用 UTF-8 编码
 * 
 * @author ruoyi
 */
@Component("customCharacterEncodingFilter") // 指定不同的bean名称
public class CustomCharacterEncodingFilter implements Filter {
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        // 设置请求编码为 UTF-8
        request.setCharacterEncoding("UTF-8");
        
        // 设置响应编码为 UTF-8
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        
        // 继续过滤链
        chain.doFilter(request, response);
    }
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 初始化方法，可以空实现
    }
    
    @Override
    public void destroy() {
        // 销毁方法，可以空实现
    }
}