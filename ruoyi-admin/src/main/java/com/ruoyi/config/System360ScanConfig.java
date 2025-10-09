package com.ruoyi.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * 360度考评系统模块扫描配置
 * 用于确保system360模块的Controller被正确扫描和注册
 */
@Configuration
@ComponentScan(basePackages = "com.ruoyi.system360")
public class System360ScanConfig {
}